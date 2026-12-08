package com.sergiocuervo.restaurant.domain.port;

import com.sergiocuervo.restaurant.domain.model.RestaurantTable;

import java.util.List;
import java.util.Optional;

public interface TableRepository {

    RestaurantTable save(RestaurantTable table);

    Optional<RestaurantTable> findById(Long id);

    Optional<RestaurantTable> findByNumber(int number);

    List<RestaurantTable> findAll();

    boolean existsByNumber(int number);
}
