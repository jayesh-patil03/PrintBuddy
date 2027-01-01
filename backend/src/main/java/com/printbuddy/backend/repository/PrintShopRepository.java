package com.printbuddy.backend.repository;

import com.printbuddy.backend.entity.PrintShop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PrintShopRepository
        extends JpaRepository<PrintShop, Long> {

    Optional<PrintShop> findByOwnerId(Long ownerId);

    boolean existsByOwnerId(Long ownerId);

    List<PrintShop> findAllByActiveTrue();
}