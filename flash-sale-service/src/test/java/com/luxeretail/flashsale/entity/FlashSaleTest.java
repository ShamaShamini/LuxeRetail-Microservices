
package com.luxeretail.flashsale.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FlashSaleTest {

    @Test
    void onCreateShouldSetCreatedAtAndDefaultValuesWhenFieldsAreNull() {
        FlashSale sale = new FlashSale();

        sale.setSoldQuantity(null);
        sale.setStatus(null);

        sale.onCreate();

        assertNotNull(sale.getCreatedAt());
        assertEquals(0, sale.getSoldQuantity());
        assertEquals(FlashSaleStatus.SCHEDULED, sale.getStatus());
    }

    @Test
    void onCreateShouldPreserveExistingSoldQuantityAndStatus() {
        FlashSale sale = new FlashSale();

        sale.setSoldQuantity(5);
        sale.setStatus(FlashSaleStatus.ACTIVE);

        sale.onCreate();

        assertNotNull(sale.getCreatedAt());
        assertEquals(5, sale.getSoldQuantity());
        assertEquals(FlashSaleStatus.ACTIVE, sale.getStatus());
    }

    @Test
    void gettersAndSettersShouldWorkCorrectly() {
        FlashSale sale = new FlashSale();

        UUID id = UUID.randomUUID();
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = startTime.plusHours(2);
        LocalDateTime createdAt = LocalDateTime.now();

        sale.setId(id);
        sale.setProductId(10L);
        sale.setSaleName("Weekend Flash Sale");
        sale.setDescription("Special weekend discount");
        sale.setDiscountPercentage(new BigDecimal("25.00"));
        sale.setTotalQuantity(100);
        sale.setSoldQuantity(20);
        sale.setStartTime(startTime);
        sale.setEndTime(endTime);
        sale.setStatus(FlashSaleStatus.ACTIVE);

        assertEquals(id, sale.getId());
        assertEquals(10L, sale.getProductId());
        assertEquals("Weekend Flash Sale", sale.getSaleName());
        assertEquals("Special weekend discount", sale.getDescription());
        assertEquals(new BigDecimal("25.00"), sale.getDiscountPercentage());
        assertEquals(100, sale.getTotalQuantity());
        assertEquals(20, sale.getSoldQuantity());
        assertEquals(startTime, sale.getStartTime());
        assertEquals(endTime, sale.getEndTime());
        assertEquals(FlashSaleStatus.ACTIVE, sale.getStatus());

        assertNull(sale.getVersion());

        // createdAt has no public setter; it is assigned by onCreate().
        sale.onCreate();
        assertNotNull(sale.getCreatedAt());
    }
}
