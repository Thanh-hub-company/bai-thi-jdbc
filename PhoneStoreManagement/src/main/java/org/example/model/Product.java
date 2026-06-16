package org.example.model;

import java.math.BigDecimal;

public class Product {
    private int id;
    private String name;
    private String brand;
    private BigDecimal price;
    private int stock;

    public Product() {}
    public Product(int id, String name, String brand, BigDecimal price, int stock) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.price = price;
        this.stock = stock;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return String.format("Mã SP: %-3d | Tên: %-26s | Hãng: %-10s | Giá: %,14.0fđ | Tồn: %-3d",
                id, name, brand, price, stock);
    }
}