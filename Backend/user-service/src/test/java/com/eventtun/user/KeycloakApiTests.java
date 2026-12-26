package com.eventtun.user;

import com.eventtun.user.repository.ClubRepository;
import com.eventtun.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class KeycloakApiTests {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired ClubRepository clubs;
    @Autowired ObjectMapper mapper;
    @MockitoBean JwtDecoder decoder;

    @BeforeEach void reset() {
        clubs.deleteAll();
        users.deleteAll();
        token("admin", "apiGateway", "ADMIN");
    }

    private void token(String name, String client, String... roles) {
        when(decoder.decode(name)).thenReturn(Jwt.withTokenValue(name)
            .header("alg", "RS256").subject(name).expiresAt(Instant.now().plusSeconds(60))
            .claim("azp", client)
            .claim("resource_access", Map.of(client, Map.of("roles", List.of(roles)))).build());
    }

    private String profile(String name) {
        return """
            {"firstName":"Test","lastName":"Member","email":"%s@example.com"}
            """.formatted(name).trim();
    }

    private long register(String name, String role) throws Exception {
        token(name, "apiGateway", role);
        String body = mvc.perform(post("/api/users").header("Authorization", "Bearer " + name)
            .contentType("application/json").content(profile(name))).andExpect(status().isCreated())
            .andExpect(jsonPath("$.role").value(role)).andExpect(jsonPath("$.keycloakSubject").value(name))
            .andReturn().getResponse().getContentAsString();
        return mapper.readTree(body).get("id").asLong();
    }

    @Test void missingOrInvalidTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
        when(decoder.decode("invalid")).thenThrow(new BadJwtException("Invalid token"));
        mvc.perform(get("/api/clubs").header("Authorization", "Bearer invalid"))
            .andExpect(status().isUnauthorized());
    }

    @Test void studentCanOnlyEditOwnProfileAndCannotEscalate() throws Exception {
        long id = register("student", "STUDENT");
        long other = register("controller", "CONTROLLER");
        mvc.perform(get("/api/users/" + other).header("Authorization", "Bearer student"))
            .andExpect(status().isForbidden());
        mvc.perform(put("/api/users/" + other).header("Authorization", "Bearer student")
            .contentType("application/json").content(profile("new"))).andExpect(status().isForbidden());
        mvc.perform(put("/api/users/" + id).header("Authorization", "Bearer student")
            .contentType("application/json").content(profile("updated"))).andExpect(status().isOk())
            .andExpect(jsonPath("$.keycloakSubject").value("student"));
        for (String change : List.of("\"role\":\"ADMIN\"", "\"keycloakSubject\":\"other\"")) {
            mvc.perform(put("/api/users/" + id).header("Authorization", "Bearer student")
                .contentType("application/json").content(profile("new").replace("}", "," + change + "}")))
                .andExpect(status().isForbidden());
        }
        mvc.perform(post("/api/users").header("Authorization", "Bearer student")
            .contentType("application/json").content(profile("another"))).andExpect(status().isConflict());
        mvc.perform(get("/api/users").header("Authorization", "Bearer controller")).andExpect(status().isForbidden());
        mvc.perform(get("/api/clubs").header("Authorization", "Bearer controller")).andExpect(status().isOk());
        mvc.perform(delete("/api/clubs/1").header("Authorization", "Bearer controller")).andExpect(status().isForbidden());
    }

    @Test void organizerCannotTakeOverOrTransferClubs() throws Exception {
        long a = register("owner", "ORGANIZER");
        long b = register("other", "ORGANIZER");
        String body = "{\"name\":\"Robotics\",\"ownerId\":" + a + "}";
        String transfer = "{\"name\":\"Robotics\",\"ownerId\":" + b + "}";
        String result = mvc.perform(post("/api/clubs").header("Authorization", "Bearer owner")
            .contentType("application/json").content(body)).andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        String path = "/api/clubs/" + mapper.readTree(result).get("id").asLong();
        for (String who : List.of("owner", "other")) {
            mvc.perform(put(path).header("Authorization", "Bearer " + who)
                .contentType("application/json").content(transfer)).andExpect(status().isForbidden());
        }
        mvc.perform(delete(path).header("Authorization", "Bearer other")).andExpect(status().isForbidden());
        mvc.perform(put(path).header("Authorization", "Bearer admin")
            .contentType("application/json").content(transfer)).andExpect(status().isOk());
        mvc.perform(delete(path).header("Authorization", "Bearer other")).andExpect(status().isNoContent());
    }

    @Test void blockingAffectsExistingTokensButOrderCanStillCheckStatus() throws Exception {
        long id = register("student", "STUDENT");
        String path = "/api/users/" + id;
        mvc.perform(patch(path + "/status").header("Authorization", "Bearer student"))
            .andExpect(status().isForbidden());
        mvc.perform(patch(path + "/status").header("Authorization", "Bearer admin")
            .contentType("application/json").content("{\"status\":\"BLOCKED\"}")).andExpect(status().isOk());
        mvc.perform(get(path).header("Authorization", "Bearer student")).andExpect(status().isForbidden());
        token("order", "order-service");
        mvc.perform(get(path).header("Authorization", "Bearer order")).andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("BLOCKED"));
        mvc.perform(get("/api/users").header("Authorization", "Bearer order")).andExpect(status().isForbidden());
        mvc.perform(patch(path + "/status").header("Authorization", "Bearer order")).andExpect(status().isForbidden());
        mvc.perform(patch(path + "/status").header("Authorization", "Bearer admin")
            .contentType("application/json").content("{\"status\":\"ACTIVE\"}")).andExpect(status().isOk());
        mvc.perform(get(path).header("Authorization", "Bearer student")).andExpect(status().isOk());
    }

    @Test void unknownOrAmbiguousRolesAreDenied() throws Exception {
        token("other", "anotherClient", "ADMIN");
        token("multiple", "apiGateway", "STUDENT", "ADMIN");
        token("legacy", "apiGateway", "user");
        for (String who : List.of("other", "multiple", "legacy")) {
            mvc.perform(get("/api/clubs").header("Authorization", "Bearer " + who))
                .andExpect(status().isForbidden());
        }
    }
}
