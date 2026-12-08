package com.sergiocuervo.restaurant.infrastructure.persistence.adapter;

import com.sergiocuervo.restaurant.domain.model.RestaurantTable;
import com.sergiocuervo.restaurant.domain.port.TableRepository;
import com.sergiocuervo.restaurant.infrastructure.persistence.entity.TableEntity;
import com.sergiocuervo.restaurant.infrastructure.persistence.repository.TableJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class TablePersistenceAdapter implements TableRepository {

    private final TableJpaRepository jpaRepository;

    public TablePersistenceAdapter(TableJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public RestaurantTable save(RestaurantTable table) {
        TableEntity entity = new TableEntity();
        entity.setId(table.getId());
        entity.setNumber(table.getNumber());
        entity.setCapacity(table.getCapacity());
        entity.setStatus(table.getStatus());
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<RestaurantTable> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<RestaurantTable> findByNumber(int number) {
        return jpaRepository.findByNumber(number).map(this::toDomain);
    }

    @Override
    public List<RestaurantTable> findAll() {
        return jpaRepository.findAllByOrderByNumberAsc().stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsByNumber(int number) {
        return jpaRepository.existsByNumber(number);
    }

    private RestaurantTable toDomain(TableEntity entity) {
        return new RestaurantTable(entity.getId(), entity.getNumber(),
                entity.getCapacity(), entity.getStatus());
    }
}
