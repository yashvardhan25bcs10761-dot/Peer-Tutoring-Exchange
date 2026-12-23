# Peer Tutoring Exchange

A Spring Boot REST API for tutor profiles and tutoring offers. This starter implements the complete **Lab 02 foundation** described in the supplied brief. The later final-project features (accounts, JWT, slots, bookings, notifications, history, concurrency rules, Docker and CI) are intentionally not included yet.

## Requirements

- Java 17+
- Maven 3.9+
- PostgreSQL 14+

## 1. Create the database

Using `psql` or pgAdmin, create a database:

```sql
CREATE DATABASE peer_tutoring_exchange;
```

The default local connection is:

- URL: `jdbc:postgresql://localhost:5432/peer_tutoring_exchange`
- Username: `postgres`
- Password: `postgres`

Change the username/password in `src/main/resources/application.properties`, or set environment variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Hibernate is configured with `ddl-auto=update` for local development. For production, use database migrations (for example, Flyway) rather than automatic schema updates.

## 2. Run the application

From the project root:

```bash
mvn spring-boot:run
```

The API starts at `http://localhost:8080`.

To package:

```bash
mvn clean package
java -jar target/peer-tutoring-exchange-0.0.1-SNAPSHOT.jar
```

## API endpoints

### Tutor profiles

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/profiles` | Create a profile |
| GET | `/api/profiles` | List profiles |
| GET | `/api/profiles/{id}` | Get a profile |
| PUT | `/api/profiles/{id}` | Replace editable profile fields |
| PATCH | `/api/profiles/{id}` | Partially update a profile |
| GET | `/api/profiles/search?tag=java` | Search profiles by exact tag, case-insensitive |

Create profile example:

```json
{
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "Teaches Java to beginners",
  "tags": ["java"]
}
```

### Tutoring offers

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/listings` | Create an offer |
| GET | `/api/listings` | List offers |
| GET | `/api/listings/{id}` | Get an offer |
| PUT | `/api/listings/{id}` | Replace editable offer fields |
| PATCH | `/api/listings/{id}` | Partially update an offer |
| GET | `/api/listings/search?tag=collections` | Search offers by exact tag, case-insensitive |
| GET | `/api/listings/by-owner/{ownerId}` | List offers for an existing tutor profile |

Create offer example (assuming Asha's profile ID is `1`):

```json
{
  "title": "Java collections practice",
  "description": "Beginner exercises on lists and maps",
  "tags": ["collections"],
  "ownerId": 1
}
```

## Update semantics

- `PUT` requires the complete editable state.
- `PATCH` updates only fields supplied with non-null values.
- For PATCH, an omitted field and an explicitly supplied `null` are both treated as **unchanged**. To clear `bio`, a future enhancement can use an explicit field-presence wrapper or JSON Merge Patch.
- To clear a tags collection, send `"tags": []`.
- Generated IDs are never accepted from request DTOs and are preserved on updates.

## Status codes

- `201 Created`: successful create.
- `200 OK`: successful read or update.
- `400 Bad Request`: validation failure or blank search tag.
- `404 Not Found`: missing profile, offer, or owner.
- `409 Conflict`: duplicate contact email or database uniqueness conflict.

Error responses use a consistent JSON shape:

```json
{
  "timestamp": "2026-12-16T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Tutor profile not found: 99",
  "validationErrors": {}
}
```

## Data model

- `TutorProfile` has a generated ID, unique email, name, bio and a collection of subject tags.
- `TutoringOffer` has a generated ID, title, description, topic tags and a mandatory many-to-one relationship to an existing `TutorProfile`.
- Tag lookup matches the complete tag without regard to case and returns distinct records.
- Offer owner lookup checks that the profile exists before querying offers.

## Suggested verification sequence

1. Create Asha Rao using the profile request above.
2. Search profiles with `/api/profiles/search?tag=JAVA`.
3. Create the Java collections offer using Asha's returned ID.
4. Search listings with `/api/listings/search?tag=COLLECTIONS`.
5. Retrieve Asha's offers using `/api/listings/by-owner/1`.
6. Try a duplicate email and confirm `409`.
7. Try an unknown profile or offer ID and confirm `404`.
8. PATCH only the bio and verify the other fields remain unchanged.
9. Restart the application and verify records remain in PostgreSQL.

## Project structure

```text
src/main/java/edu/sst/peertutoringexchange/
├── PeerTutoringExchangeApplication.java
├── controller/
├── dto/
├── entity/
├── exception/
├── repository/
└── service/
```

## Current scope

This ZIP is the Lab 02 implementation baseline. It does not yet include authentication, authorization, booking slots, session requests, notifications, session history, concurrency locking, Docker or CI. Those belong to the final-project phase.
