package com.sergiocuervo.restaurant.infrastructure.persistence.repository;

import com.sergiocuervo.restaurant.infrastructure.persistence.entity.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TableJpaRepository extends JpaRepository<TableEntity, Long> {

    Optional<TableEntity> findByNumber(int number);

    boolean existsByNumber(int number);

    List<TableEntity> findAllByOrderByNumberAsc();
}
