package com.sergiocuervo.restaurant.application.port.in;

import com.sergiocuervo.restaurant.domain.model.RestaurantTable;

import java.util.List;

public interface TableUseCase {

    RestaurantTable create(int number, int capacity);

    List<RestaurantTable> list();
}
