package com.example.restaurantservice.spec;

import com.example.restaurantservice.domain.Restaurant;
import org.springframework.data.jpa.domain.Specification;

public class RestaurantSpecs {

    public static Specification<Restaurant> hasCuisine(String cuisine) {
        return (root, query, cb) -> (cuisine == null || cuisine.isBlank()) ? null : cb.equal(root.get("cuisine"), cuisine);
    }

    public static Specification<Restaurant> inNeighborhood(String neighborhood) {
        return (root, query, cb) -> (neighborhood == null || neighborhood.isBlank()) ? null : cb.equal(root.get("neighborhood"), neighborhood);
    }

    public static Specification<Restaurant> minRating(Double minRating) {
        return (root, query, cb) -> (minRating == null) ? null : cb.ge(root.get("rating"), minRating);
    }
}
