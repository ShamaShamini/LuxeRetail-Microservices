package com.luxeretail.inventory.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "inventory", uniqueConstraints = @UniqueConstraint(name = "uk_inventory_sku", columnNames = "sku"))
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 80)
    private String sku;

    @Column(nullable = false, length = 160)
    private String productName;

    @Column(nullable = false)
    private int availableQuantity;

    @Column(nullable = false)
    private int reservedQuantity;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Version
    private long version;

    protected Inventory() {}

    public Inventory(String sku, String productName, int availableQuantity, BigDecimal price) {
        this.sku = sku;
        this.productName = productName;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = 0;
        this.price = price;
    }

    public UUID getId() { return id; }
    public String getSku() { return sku; }
    public String getProductName() { return productName; }
    public int getAvailableQuantity() { return availableQuantity; }
    public int getReservedQuantity() { return reservedQuantity; }
    public BigDecimal getPrice() { return price; }
    public long getVersion() { return version; }

    public void update(String productName, int availableQuantity, BigDecimal price) {
        this.productName = productName;
        this.availableQuantity = availableQuantity;
        this.price = price;
    }

    public void reserve(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than zero");
        if (availableQuantity < quantity) {
            throw new IllegalStateException("Insufficient stock. Available quantity: " + availableQuantity);
        }
        availableQuantity -= quantity;
        reservedQuantity += quantity;
    }

    public void release(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than zero");
        if (reservedQuantity < quantity) {
            throw new IllegalStateException("Cannot release more stock than is reserved");
        }
        reservedQuantity -= quantity;
        availableQuantity += quantity;
    }
}
