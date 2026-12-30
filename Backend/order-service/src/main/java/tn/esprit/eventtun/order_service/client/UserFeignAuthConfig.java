package tn.esprit.eventtun.order_service.client;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class UserFeignAuthConfig {

    @Bean
    public RequestInterceptor userServiceAuth(
        @Value("${services.user.token-url:}") String tokenUrl,
        @Value("${services.user.client-secret:}") String clientSecret) {

        var factory = new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(5));

        RestClient client = RestClient.builder()
            .requestFactory(factory)
            .build();

        return new RequestInterceptor() {

            private String accessToken;
            private long refreshAtNanos;

            private synchronized String getAccessToken() {

                long now = System.nanoTime();

                if (accessToken != null && now - refreshAtNanos < 0) {
                    return accessToken;
                }

                if (tokenUrl.isBlank() || clientSecret.isBlank()) {
                    throw new IllegalStateException(
                        "Order Service OAuth2 credentials are not configured"
                    );
                }

                var form = new LinkedMultiValueMap<String, String>();

                form.add("grant_type", "client_credentials");
                form.add("client_id", "order-service");
                form.add("client_secret", clientSecret);

                Map<?, ?> response = client.post()
                    .uri(tokenUrl)
                    .contentType(
                        MediaType.APPLICATION_FORM_URLENCODED
                    )
                    .body(form)
                    .retrieve()
                    .body(Map.class);

                if (response == null
                    || !(response.get("access_token") instanceof String token)
                    || token.isBlank()
                    || !(response.get("expires_in") instanceof Number expires)
                    || expires.longValue() <= 0) {

                    throw new IllegalStateException(
                        "Invalid Keycloak token response"
                    );
                }

                long seconds = expires.longValue();

                long margin = Math.min(
                    20L, Math.max(1L, seconds / 10L)
                );

                long validSeconds = Math.max(0L, seconds - margin);

                accessToken = token;

                refreshAtNanos = now
                    + TimeUnit.SECONDS.toNanos(validSeconds);

                return accessToken;
            }

            @Override
            public void apply(RequestTemplate template) {

                template.removeHeader(HttpHeaders.AUTHORIZATION);

                template.header(
                    HttpHeaders.AUTHORIZATION,
                    "Bearer " + getAccessToken()
                );
            }
        };
    }
}
