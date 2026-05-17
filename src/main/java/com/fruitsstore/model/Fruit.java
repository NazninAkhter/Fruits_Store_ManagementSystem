package com.fruitsstore.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Fruit {
    private Long id;
    private String name;
    private Integer availableQuantity;
    private BigDecimal unitPrice;
    private String description;
    private String imageUrl;
    private Boolean isAvailable;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Fruit() {}


    public Long getId() { return id; }
    public String getName() { return name; }
    public Integer getAvailableQuantity() { return availableQuantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public Boolean getIsAvailable() { return isAvailable; }
    public Timestamp getCreatedAt() { return createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }


    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAvailableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public void setDescription(String description) { this.description = description; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setIsAvailable(Boolean isAvailable) { this.isAvailable = isAvailable; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }


    public boolean isAvailable() {
        return availableQuantity != null && availableQuantity > 0;
    }

    public static FruitBuilder builder() {
        return new FruitBuilder();
    }

    public static class FruitBuilder {
        private Long id;
        private String name;
        private Integer availableQuantity;
        private BigDecimal unitPrice;
        private String description;
        private String imageUrl;
        private Boolean isAvailable;

        public FruitBuilder id(Long id) { this.id = id; return this; }
        public FruitBuilder name(String name) { this.name = name; return this; }
        public FruitBuilder availableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; return this; }
        public FruitBuilder unitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; return this; }
        public FruitBuilder description(String description) { this.description = description; return this; }
        public FruitBuilder imageUrl(String imageUrl) { this.imageUrl = imageUrl; return this; }
        public FruitBuilder isAvailable(Boolean isAvailable) { this.isAvailable = isAvailable; return this; }

        public Fruit build() {
            Fruit f = new Fruit();
            f.id = id; f.name = name; f.availableQuantity = availableQuantity;
            f.unitPrice = unitPrice; f.description = description;
            f.imageUrl = imageUrl; f.isAvailable = isAvailable;
            return f;
        }
    }
}
