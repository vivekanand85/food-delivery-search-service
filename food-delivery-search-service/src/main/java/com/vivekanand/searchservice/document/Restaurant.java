package com.vivekanand.searchservice.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.GeoPointField;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.util.List;

/**
 * The single ES document representing a restaurant + its full menu.
 *
 * Design decision (locked in): Restaurant + MenuItems live in ONE
 * document, not two indices, because:
 *   1. ES has no cross-index JOIN support (unlike Postgres).
 *   2. A search like "biryani" needs to return restaurant-level
 *      info (name, rating, location) in the SAME response as the
 *      matching dish — splitting them would need a second round-trip.
 *
 * Source of truth is still Postgres (Restaurant Service). This
 * document is a denormalized, eventually-consistent READ MODEL
 * kept in sync via Kafka (Transactional Outbox -> Search Indexer
 * Consumer), same pattern used in the Payment Service project.
 */
@Document(indexName = "restaurants")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Restaurant {

    @org.springframework.data.annotation.Id
    private String id; // mirrors the Postgres restaurant_id (as String)

    @Field(type = FieldType.Text)
    private String name;

    // Keyword = NOT analyzed/tokenized. Used for exact-match filters
    // and aggregations (e.g. filter by cuisine = "North Indian"),
    // not for full-text search.
    @Field(type = FieldType.Keyword)
    private String cuisine;

    @Field(type = FieldType.Double)
    private Double avgRating;

    // e.g. 1 = budget, 2 = mid-range, 3 = premium
    @Field(type = FieldType.Integer)
    private Integer priceRange;

    @Field(type = FieldType.Boolean)
    private boolean isOpen;

    // geo_point field type -> backed by a BKD tree internally,
    // enables geo_distance queries and sort-by-distance.
    @GeoPointField
    private GeoPoint location;

    // Nested type (NOT "object" type) is critical here — explained
    // in the next code comment block / next question.
    @Field(type = FieldType.Nested, includeInParent = true)
    private List<MenuItem> menuItems;
}
