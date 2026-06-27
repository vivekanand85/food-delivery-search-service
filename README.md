# Food Delivery Search Service
 
A restaurant search microservice for a Swiggy/Zomato-style food delivery platform, built to explore **Elasticsearch internals, geo-search, and event-driven indexing** at an SDE-2/SDE-3 depth — not just a CRUD wrapper around ES.
 
## Why this project exists
 
 probed at product companies (Swiggy, Razorpay, CRED): **full-text relevance scoring, nested document modeling, geo-distance queries, and keeping a search index in sync with a source-of-truth database.**
 
## Tech Stack
 
- **Java 21**, **Spring Boot 3.4.1**, Maven
- **Elasticsearch 8.15.3** — search index
- **Apache Kafka 3.8.0** (KRaft mode, no Zookeeper) — event-driven indexing
- **Redis 7.4** — autocomplete caching (planned)
- **Docker Compose** — full local infra (ES + Kibana + Kafka + Redis)
## Architecture
 
```
                    WRITE PATH (current: manual seed; target: event-driven)
┌──────────┐   POST /api/v1/restaurants   ┌─────────────────────┐
│  Client   │ ────────────────────────────▶│ RestaurantSeedController │
└──────────┘                               └─────────────────────┘
                                                       │
                                          RestaurantIndexingService
                                          (DTO → ES Document mapping)
                                                       │
                                                       ▼
                                          RestaurantRepository.save()
                                                       │
                                                       ▼
                                          ┌─────────────────────┐
                                          │    Elasticsearch      │
                                          │  index: "restaurants" │
                                          └─────────────────────┘
                                                       ▲
                    READ PATH                          │
┌──────────┐  GET /api/v1/search?q=...&lat=...&lon=... │
│  Client   │ ─────────────────────────────────────────┘
└──────────┘                │
                  RestaurantSearchService
            bool query: should(name match, nested menuItems match)
                       + filter(geo_distance)
```
 
## Key Design Decisions (and why)
 
### 1. Restaurant + MenuItems = ONE document, not two indices
 
Elasticsearch has **no JOIN support** across indices. If `Restaurant` and `MenuItem` were separate indices, finding "biryani" would require a second round-trip to fetch restaurant details for each matching item. Denormalizing into a single document is the standard ES pattern for search use cases — this is a deliberate trade-off (data duplication) in exchange for single-query reads.
 
### 2. `menuItems` uses `FieldType.Nested`, not the default `Object`
 
With `Object` type, ES **flattens** arrays internally — `menuItems.name: ["Biryani", "Dosa"]` and `menuItems.price: [500, 50]` become independent flat arrays, losing the pairing between which name belongs to which price. A query for `name="Biryani" AND price<100` would **false-positive** match a restaurant with a ₹500 Biryani and an unrelated ₹50 Dosa.
 
`Nested` type indexes each menu item as a separate hidden Lucene document internally, preserving field correlation. Querying into a nested field requires wrapping the query in a `nested` query with an explicit `path`.
 
### 3. `bool` query: `should` (scored) vs `filter` (unscored)
 
The search query combines:
- **`should`** — text match on restaurant name OR nested match on menu item name → **contributes to relevance score** (BM25)
- **`filter`** — `geo_distance` radius check → **no scoring impact**, just include/exclude, and benefits from ES's filter-context caching
Putting geo_distance in `must`/`should` instead of `filter` would waste scoring computation on a binary yes/no check and lose caching benefits.
 
### 4. `minimumShouldMatch("1")` is mandatory here
 
Without it, `should` clauses are optional scoring hints, not filters — omitting this would return **every document in the index**, just ranked differently, instead of excluding non-matches.
 
### 5. `ChildScoreMode.Max` for nested menu item scoring
 
When multiple menu items in one restaurant match the search term, the parent restaurant's relevance score takes the **max** of the matching items' scores, not an average — so one highly relevant dish isn't diluted by less relevant ones in the same restaurant.
 
### 6. DTO ≠ ES Document
 
`RestaurantRequest` (API contract) is a separate class from `Restaurant` (ES persistence model). If the ES mapping changes for indexing reasons, the public API contract doesn't have to change with it — same Single Responsibility reasoning as separating a JPA entity from a REST DTO.
 
## Current Status
 
**Done:**
- [x] `Restaurant` / `MenuItem` document modeling with `Nested` mapping
- [x] Write path: seed endpoint → `RestaurantIndexingService` → ES
- [x] Read path: combined full-text + nested + geo_distance search query
- [x] Local infra via Docker Compose (ES, Kibana, Kafka, Redis)
**In progress / planned:**
- [ ] Autocomplete (Redis-cached, exploiting Zipfian distribution of search prefixes)
- [ ] Kafka consumer for event-driven indexing (replacing the manual seed endpoint as the production write path)
- [ ] Postgres as source of truth + Transactional Outbox pattern (same pattern used in the companion Payment Service project)
- [ ] Observability: Micrometer → Prometheus → Grafana
> **Note on current write path:** the seed endpoint writes directly to ES for local testing convenience. In the target production architecture, ES is a denormalized, eventually-consistent **read model** — Postgres remains the source of truth, with changes propagated via Transactional Outbox → Kafka → a dedicated Search Indexer Consumer. This decouples the write-availability of the core Restaurant Service from Elasticsearch's availability.
 
## Running Locally
 
```bash
docker-compose up -d        # starts ES (9200), Kibana (5601), Kafka (9094), Redis (6379)
./mvnw spring-boot:run       # starts the app on 8080
```
 
### Seed a restaurant
 
```http
POST http://localhost:8080/api/v1/restaurants
Content-Type: application/json
 
{
  "name": "Biryani Blues",
  "cuisine": "North Indian",
  "avgRating": 4.5,
  "priceRange": 2,
  "isOpen": true,
  "latitude": 12.9716,
  "longitude": 77.5946,
  "menuItems": [
    { "name": "Chicken Biryani", "price": 250, "veg": false },
    { "name": "Veg Biryani", "price": 200, "veg": true }
  ]
}
```
 
### Search
 
```http
GET http://localhost:8080/api/v1/search?q=biryani&lat=12.9716&lon=77.5946&radiusKm=10
```
 
## Author
 
Vivekanand SK — [GitHub](https://github.com/vivekanand85) · [LinkedIn](https://linkedin.com/in/vivekanand18)
