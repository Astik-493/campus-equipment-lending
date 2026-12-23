# Campus Equipment Lending

**Lab 03** extends the Lab 02 REST directory of campus lending desks and individual equipment units. It keeps all 13 routes and adds stricter request validation, database pagination and a shared JSON error format. The `lab-02` tag preserves the earlier API.

## Run locally

Use a JDK 17 or newer, Maven 3.9+ and a running MySQL 8+ server. The application uses Spring Boot 4.1.2, Spring Web MVC, Validation, Spring Data JPA, Hibernate and MySQL Connector/J.

Create an empty schema once using a MySQL account with permission to create databases.

```sh
mysql -u root -p -e 'CREATE DATABASE campus_equipment_lending CHARACTER SET utf8mb4'
```

Use a MySQL account with table creation, alteration, references and read/write privileges on this schema. In Bash or zsh, run the following from the project root. Replace the username with your local account.

```sh
export DB_USER=your_mysql_user
printf 'MySQL password: '
read -rs DB_PASSWORD
echo
export DB_PASSWORD
export DB_URL=jdbc:mysql://localhost:3306/campus_equipment_lending
mvn clean package
java -jar target/campus-equipment-lending-0.0.1-SNAPSHOT.jar
```

The URL shown is the default. You can also run `mvn spring-boot:run`. Keep credentials out of Git. Hibernate uses `ddl-auto=update`, so tables and rows remain in MySQL when the application stops. Startup inserts no sample records. On a Lab 02 database, Hibernate widens the summary and description columns to 1,000 characters. Use an account with ALTER permission for this upgrade.

## Design

Under `edu.sst.campusequipmentlending`, `controller` binds HTTP requests, `service` applies rules and maps DTOs in transactions, and `repository` contains JPA queries. The `entity` package holds two models.

- **LendingDeskProfile** stores a generated ID, desk name, unique contact email, equipment summary and supported tags. The service lowercases emails and checks for conflicts. A unique index protects concurrent writes.
- **EquipmentItem** stores a generated ID, asset name, description, tags and one mandatory `@ManyToOne` owner. A desk can own many units. MySQL enforces the owner foreign key. Each model uses an `@ElementCollection` set for tags.

The `dto` package separates create, replace, patch and response classes for each model. Only responses include generated IDs for the resource being edited. Equipment uses `ownerId` so clients never send or receive a nested JPA object.

## API

Use `http://localhost:8080` and send JSON with `Content-Type: application/json`.

| Method | Path | Action |
|---|---|---|
| POST | /api/profiles | Create desk |
| GET | /api/profiles | List desks |
| GET | /api/profiles/{id} | Read desk |
| PUT | /api/profiles/{id} | Replace desk |
| PATCH | /api/profiles/{id} | Update desk fields |
| GET | /api/profiles/search?tag=media | Find desks by tag |
| POST | /api/listings | Create unit |
| GET | /api/listings | List units |
| GET | /api/listings/{id} | Read unit |
| PUT | /api/listings/{id} | Replace unit |
| PATCH | /api/listings/{id} | Update unit fields |
| GET | /api/listings/search?tag=camera | Find units by tag |
| GET | /api/listings/by-owner/{ownerId} | List units for an existing desk |

## Request rules

POST creates a record (201). PUT replaces every editable field of an existing record (200). Both require all fields in the corresponding example below. Reads and PATCH also return 200. Send positive integer IDs and use JSON numbers for `ownerId`.

| Data | Rules |
|---|---|
| `deskName`, `assetName` | Nonblank, 2–100 characters after trimming |
| `equipmentSummary`, `description` | Nonblank, 5–1,000 characters after trimming |
| `email` | Valid email, at most 254 characters, unique ignoring case |
| `tags` | Array of 0–10 entries, each nonblank and 1–40 characters after trimming |
| `ownerId` | Must reference an existing desk |

**PATCH changes from Lab 02.** Omitted fields stay unchanged and `{}` is a valid no-op. Explicit `null` now returns 400 for any editable field. A supplied `tags` array replaces the entire set. Send `{"tags":[]}` to clear it. Requests use a list so all entries count toward the limit before the entity set removes exact duplicates.

## Pagination

All five collection routes (both lists, both searches and the owner lookup) accept zero-based `page` (default 0, minimum 0) and `size` (default 10, range 1–100). Search requires a nonblank `tag` of 1–40 characters after trimming. Filtering happens in MySQL before pagination. Results are ordered by generated ID ascending. Distinct counts include each record once, even when several tags match.

For example, after creating the sample below, GET `/api/listings/search?tag=Camera&page=0&size=1` returns a page object.

```json
{
  "content": [
    {"id":1,"assetName":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tags":["camera"],"ownerId":1}
  ],
  "page":0,
  "size":1,
  "totalElements":1,
  "totalPages":1,
  "first":true,
  "last":true
}
```

A page beyond the last returns 200 with empty `content` and the original matching totals. With no matches, both totals are zero and both flags are true. The same applies to a desk with no units. An unknown owner returns 404.

## Errors

Invalid input, missing parameters and unreadable JSON return 400. Missing desks or listings return 404. A conflicting email returns 409. Failed writes leave stored records unchanged. The global handler preserves HTTP errors such as 405 and 415 and logs unexpected exceptions on the server. Clients receive 500 with the message `Internal server error` and no private diagnostic details.

For example, GET `/api/listings?size=0` returns a field error. The `errors` object is empty for non-field failures.

```json
{"status":400,"message":"Validation failed","path":"/api/listings","errors":{"size":"must be greater than or equal to 1"}}
```

## Media Lab walkthrough

POST `/api/profiles` with this request.

```json
{"deskName":"Media Lab Lending Desk","email":"media-desk@example.test","equipmentSummary":"Camera and audio equipment","tags":["media"]}
```

Example response on a fresh database

```json
{"id":1,"deskName":"Media Lab Lending Desk","email":"media-desk@example.test","equipmentSummary":"Camera and audio equipment","tags":["media"]}
```

POST `/api/listings` using the returned desk ID.

```json
{"assetName":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tags":["camera"],"ownerId":1}
```

Example response

```json
{"id":1,"assetName":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tags":["camera"],"ownerId":1}
```

GET `/api/profiles/search?tag=MeDiA`, `/api/listings/search?tag=CaMeRa` and `/api/listings/by-owner/1` to find the records. Searches match complete tags ignoring case and return each record once. Searching for `cam` will miss `camera`.

PATCH `/api/listings/1` with `{"description":"Kit with spare battery"}`. Only the description changes.

```json
{"id":1,"assetName":"Camera CAM-014","description":"Kit with spare battery","tags":["camera"],"ownerId":1}
```

## Verification

1. Run `mvn clean test`. The MockMvc test triggers an unexpected exception in a test-only controller. The logged stack trace containing `Simulated private diagnostic` is intentional. The test checks the exact safe 500 response. It needs no database.
2. Start the application against an **empty test schema**. Import [the Lab 03 Postman collection](Campus-Equipment-Lending.postman_collection.json), set `baseUrl` to the server URL without a trailing slash, and run all requests in order. The POST scripts capture `profileId` and `listingId`. The collection creates a desk and two cameras. Use a fresh schema for another run to avoid email conflicts.
3. Restart the app with the same database. Repeat the single-record GETs and the owner lookup. Check that IDs, tags and ownership survived. Try `/api/listings/search?tag=camera&page=1&size=1` to see the second camera.

Verified locally with JDK 25 targeting Java 17, Maven 3.10.0 and isolated MySQL 26.7.0 schemas.

- Maven clean test and package passed, including the simulated 500 check. Both text columns widened successfully on a Lab 02 schema.
- 311 live HTTP checks passed, including four after restart. They covered all 13 routes, paging and distinct counts, validation boundaries, rollback, malformed input, missing records, duplicate emails and concurrent creation.
- All 62 collection requests and assertions passed in a separate Node replay against a fresh schema. Postman desktop import was not tested.
