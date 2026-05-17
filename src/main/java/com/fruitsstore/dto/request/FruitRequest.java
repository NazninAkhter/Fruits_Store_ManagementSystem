package com.fruitsstore.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class FruitRequest {

    @NotBlank(message = "Fruit name is required")
    private String name;

    @NotNull(message = "Available quantity is required")
    @Positive(message = "Available quantity must be greater than zero")
    private Integer availableQuantity;

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.01", message = "Unit price must be greater than 0")
    private BigDecimal unitPrice;

    private String description;
    private String imageUrl;


    public FruitRequest() {}

    public FruitRequest(String name, Integer availableQuantity, BigDecimal unitPrice,
                        String description, String imageUrl) {
        this.name = name;
        this.availableQuantity = availableQuantity;
        this.unitPrice = unitPrice;
        this.description = description;
        this.imageUrl = imageUrl;
    }


    public String getName() { return name; }
    public Integer getAvailableQuantity() { return availableQuantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }


    public void setName(String name) { this.name = name; }
    public void setAvailableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public void setDescription(String description) { this.description = description; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }


    public static FruitRequestBuilder builder() {
        return new FruitRequestBuilder();
    }

    public static class FruitRequestBuilder {
        private String name;
        private Integer availableQuantity;
        private BigDecimal unitPrice;
        private String description;
        private String imageUrl;

        public FruitRequestBuilder name(String name) { this.name = name; return this; }
        public FruitRequestBuilder availableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; return this; }
        public FruitRequestBuilder unitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; return this; }
        public FruitRequestBuilder description(String description) { this.description = description; return this; }
        public FruitRequestBuilder imageUrl(String imageUrl) { this.imageUrl = imageUrl; return this; }

        public FruitRequest build() {
            return new FruitRequest(name, availableQuantity, unitPrice, description, imageUrl);
        }
    }
}