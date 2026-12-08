package com.sergiocuervo.restaurant.application.service;

import com.sergiocuervo.restaurant.application.port.in.TableUseCase;
import com.sergiocuervo.restaurant.domain.exception.BusinessRuleException;
import com.sergiocuervo.restaurant.domain.model.RestaurantTable;
import com.sergiocuervo.restaurant.domain.port.TableRepository;

import java.util.List;

public class TableService implements TableUseCase {

    private final TableRepository tableRepository;

    public TableService(TableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    @Override
    public RestaurantTable create(int number, int capacity) {
        if (tableRepository.existsByNumber(number)) {
            throw new BusinessRuleException("Ya existe la mesa " + number);
        }
        return tableRepository.save(RestaurantTable.create(number, capacity));
    }

    @Override
    public List<RestaurantTable> list() {
        return tableRepository.findAll();
    }
}
