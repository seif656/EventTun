// Executed only on first initialization of the integration MongoDB volume.
const password = process.env.MONGO_TICKET_PASSWORD;
if (!password) {
  throw new Error("MONGO_TICKET_PASSWORD is required");
}
const ticketDb = db.getSiblingDB("tickets_db");
ticketDb.createUser({
  user: "ticketapp",
  pwd: password,
  roles: [{ role: "readWrite", db: "tickets_db" }]
});
