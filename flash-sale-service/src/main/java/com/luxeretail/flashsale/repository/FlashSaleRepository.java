
package com.luxeretail.flashsale.repository;

import com.luxeretail.flashsale.entity.FlashSale;
import com.luxeretail.flashsale.entity.FlashSaleStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface FlashSaleRepository extends JpaRepository<FlashSale, UUID> {

    List<FlashSale> findByStatus(FlashSaleStatus status);

    @Modifying
    @Query("""
        update FlashSale f
        set f.status = :active
        where f.status = :scheduled
          and f.startTime <= :now
          and f.endTime > :now
        """)
    int activateScheduledSales(
            @Param("scheduled") FlashSaleStatus scheduled,
            @Param("active") FlashSaleStatus active,
            @Param("now") LocalDateTime now
    );

    @Modifying
    @Query("""
        update FlashSale f
        set f.status = :completed
        where f.status in (:scheduled, :active)
          and f.endTime <= :now
        """)
    int completeExpiredSales(
            @Param("scheduled") FlashSaleStatus scheduled,
            @Param("active") FlashSaleStatus active,
            @Param("completed") FlashSaleStatus completed,
            @Param("now") LocalDateTime now
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update FlashSale f
        set f.soldQuantity = f.soldQuantity + 1
        where f.id = :id
          and f.status = :active
          and f.startTime <= :now
          and f.endTime > :now
          and f.soldQuantity < f.totalQuantity
        """)
    int reserveOneUnit(
            @Param("id") UUID id,
            @Param("active") FlashSaleStatus active,
            @Param("now") LocalDateTime now
    );
}
