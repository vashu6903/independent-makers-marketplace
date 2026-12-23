# Independent Makers Marketplace

Spring Boot Lab 02 project implementing a directory of independent makers (`SellerProfile`) and a catalog of their products (`Product`) backed by a persistent MySQL relational database.

## Tech Stack

- Java 17
- Spring Boot 4.2.1 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- MySQL 8.0 (`mysql-connector-j`)
- Maven

## Project Structure

- `edu.sst.independentmakersmarketplace.IndependentMakersMarketplaceApplication` — Spring Boot entry point
- `edu.sst.independentmakersmarketplace.entity` — `SellerProfile`, `Product`
- `edu.sst.independentmakersmarketplace.repository` — `SellerProfileRepository`, `ProductRepository`
- `edu.sst.independentmakersmarketplace.dto` — `*CreateRequest`, `*ReplaceRequest`, `*PatchRequest`, `*Response`
- `edu.sst.independentmakersmarketplace.service` — `SellerProfileService`, `ProductService`
- `edu.sst.independentmakersmarketplace.controller` — `SellerProfileController`, `ProductController`

## Database Setup & Configuration

Ensure MySQL 8.0 is running locally on port `3306`. The application uses `createDatabaseIfNotExist=true` to automatically create the `independent_makers_marketplace` schema on startup.

Default settings in `src/main/resources/application.properties` can be overridden with environment variables:

```properties
spring.application.name=Independent Makers Marketplace

spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/independent_makers_marketplace?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.open-in-view=false
```

### Run the Application

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
.\mvnw.cmd spring-boot:run
```

Data is persisted in MySQL tables (`seller_profiles`, `seller_profile_tags`, `products`, `product_tags`) and survives application restarts.

## DTO & PATCH Null-Handling Decisions

- **Separate DTOs per operation**: Every resource has dedicated `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` DTOs. JPA entities never cross into the controller layer.
- **Manual Mapping**: Services manually map between DTOs and JPA entities, preserving generated IDs and enforcing business rules (unique email check, owner existence check).
- **`PUT` (Full Replace)**: `ReplaceRequest` requires all editable fields (`@NotBlank` / `@NotEmpty` / `@NotNull`) and overwrites the entire editable state of the record.
- **`PATCH` (Partial Update & Explicit `null` Handling)**:
  - All fields on `PatchRequest` are optional.
  - Both **omitted fields** and **explicit `null` values** deserialize to `null` in Java and **preserve the existing stored value** (they do not clear or erase existing fields).
  - Any **non-null** field supplied in `PATCH` is validated and applied: blank strings (`""` or `"   "`), invalid email formats, empty `tags` arrays, or blank tags inside `tags` are rejected with `400 Bad Request`.
- **Error Handling**: Standard Spring `ResponseStatusException` is used directly in the service layer (no `@RestControllerAdvice`), returning:
  - `201 Created` on `POST`
  - `200 OK` on `GET`, `PUT`, `PATCH` (empty `[]` when list/search has no matches)
  - `400 Bad Request` on invalid input or blank search query
  - `404 Not Found` on missing profile, missing listing, or unknown `ownerId`
  - `409 Conflict` on duplicate contact email (case-insensitive)

## API Endpoint Examples

### Seller Profiles (`/api/profiles`)

**Create Seller Profile (`POST /api/profiles`) — `201 Created`**
```json
{
  "shopName": "Clay Studio",
  "email": "clay@example.test",
  "description": "Makes ceramic kitchenware",
  "tags": ["ceramics"]
}
```

**List All Profiles (`GET /api/profiles`) — `200 OK`**
```bash
curl http://localhost:8080/api/profiles
```

**Get Profile by ID (`GET /api/profiles/{id}`) — `200 OK`**
```bash
curl http://localhost:8080/api/profiles/1
```

**Replace Profile (`PUT /api/profiles/{id}`) — `200 OK`**
```json
{
  "shopName": "Clay Studio Collective",
  "email": "clay@example.test",
  "description": "Makes handmade ceramic kitchenware and tableware",
  "tags": ["ceramics", "pottery"]
}
```

**Patch Profile (`PATCH /api/profiles/{id}`) — `200 OK`**
```json
{
  "description": "Small-batch ceramic kitchenware"
}
```

**Search Profiles by Tag (`GET /api/profiles/search?tag=CERAMICS`) — `200 OK`**
Case-insensitive full-tag match via custom JPQL `findDistinctByTag`.

---

### Products (`/api/listings`)

**Create Product Listing (`POST /api/listings`) — `201 Created`**
```json
{
  "name": "Glazed tea mug",
  "description": "Handmade blue stoneware mug",
  "tags": ["drinkware"],
  "ownerId": 1
}
```

**List All Listings (`GET /api/listings`) — `200 OK`**
```bash
curl http://localhost:8080/api/listings
```

**Get Listing by ID (`GET /api/listings/{id}`) — `200 OK`**
```bash
curl http://localhost:8080/api/listings/1
```

**Replace Listing (`PUT /api/listings/{id}`) — `200 OK`**
```json
{
  "name": "Glazed stoneware tea mug",
  "description": "Handmade cobalt blue stoneware mug",
  "tags": ["drinkware", "ceramics"],
  "ownerId": 1
}
```

**Patch Listing (`PATCH /api/listings/{id}`) — `200 OK`**
```json
{
  "name": "Cobalt glazed tea mug"
}
```

**Search Listings by Tag (`GET /api/listings/search?tag=Drinkware`) — `200 OK`**
Case-insensitive full-tag match via custom JPQL `findDistinctByTag`.

**Find Listings by Owner (`GET /api/listings/by-owner/{ownerId}`) — `200 OK`**
Checks that the `SellerProfile` exists first (`404 Not Found` if unknown), then returns all listings belonging to that owner.
