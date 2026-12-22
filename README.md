# Campus Equipment Lending

Lab 02 builds a REST directory of campus lending desks and individual physical equipment units. Future labs will extend this repository.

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

The URL shown is the default. You can also run `mvn spring-boot:run`. Keep credentials out of Git. Hibernate uses `ddl-auto=update`, so tables and rows remain in MySQL when the application stops. Startup inserts no sample records.

## Design

Under `edu.sst.campusequipmentlending`, `controller` binds HTTP requests, `service` applies rules and maps DTOs in transactions, and `repository` contains JPA queries. The `entity` package holds two models.

- **LendingDeskProfile** stores a generated ID, desk name, unique contact email, equipment summary and supported tags. The service lowercases emails and checks for conflicts. A unique index protects concurrent writes.
- **EquipmentItem** stores a generated ID, asset name, description, tags and one mandatory `@ManyToOne` owner. A desk can own many units. MySQL enforces the owner foreign key. Each model uses an `@ElementCollection` set for tags.

The `dto` package separates create, replace, patch and response classes for each model. Only responses include generated IDs. Equipment uses `ownerId` so clients never send or receive a nested JPA object.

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

POST and PUT require all editable fields. Text and individual tags must be nonblank and at most 255 characters. Use a valid email and positive integer IDs. PUT replaces an existing record and preserves its ID. PATCH preserves omitted fields and treats explicit null as unchanged. A supplied tag array replaces the set, including `[]` to clear it.

POST returns **201**. Reads and updates return **200**. Lists and searches return arrays, including `[]` for no results or an existing desk with no units. Invalid input returns **400**, missing records or owners **404**, and conflicting emails **409**, including case variants.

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

Import [the Postman collection](Campus-Equipment-Lending.postman_collection.json) and run it in order against an **empty test schema** instead of manually creating the sample first. Adjust `baseUrl` if needed. The POST scripts capture `profileId` and `listingId`. The run leaves the sample in MySQL, so repeating creation will conflict with the existing email.

Stop the app with Ctrl+C and restart using the same database. Repeat both GET-by-ID requests and the owner lookup. Compare IDs, tags, fields and ownership with the saved responses.

Verified locally with JDK 25 targeting Java 17, Maven 3.10.0 and isolated MySQL 26.7.0 databases.

- `mvn clean test` and `mvn clean package` succeeded. There are no JUnit tests. The executable API checks are in the collection.
- 101 HTTP checks passed across two application starts, covering all 13 routes, the sample, restart persistence, updates, owner changes, empty results, exact tag matching, duplicate emails and all five expected statuses.
- All 37 collection requests and assertions passed in a separate Node replay. Postman desktop import was not tested.
