// src/main/java/com/example/restaurantservice/domain/Restaurant.java
package com.example.restaurantservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restaurants")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(length = 2000)
    private String description;

    private String address;

    private String cuisine;

    private int avgDeliveryMinutes;

    /**
     * Average rating (e.g. 4.5). Nullable until reviews exist.
     */
    private Double rating;

    /**
     * Number of ratings that contributed to {@link #rating}.
     */
    private Integer ratingCount;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Dish> dishes = new ArrayList<>();

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Review> reviews = new ArrayList<>();
}
