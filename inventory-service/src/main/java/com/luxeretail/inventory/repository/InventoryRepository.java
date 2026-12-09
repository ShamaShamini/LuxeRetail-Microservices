package com.luxeretail.inventory.repository;

import com.luxeretail.inventory.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface InventoryRepository extends JpaRepository<Inventory, UUID> {
    boolean existsBySku(String sku);
    Optional<Inventory> findBySku(String sku);
}
