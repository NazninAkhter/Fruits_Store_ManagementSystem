package com.fruitsstore.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class FruitUpdateRequest {

    private String name;

    @Positive(message = "Available quantity must be positive")
    private Integer availableQuantity;

    @DecimalMin(value = "0.01", message = "Unit price must be greater than 0")
    private BigDecimal unitPrice;

    private String description;
    private String imageUrl;
    private Boolean isAvailable;

    public FruitUpdateRequest() {}

    public FruitUpdateRequest(String name, Integer availableQuantity, BigDecimal unitPrice,
                              String description, String imageUrl, Boolean isAvailable) {
        this.name = name;
        this.availableQuantity = availableQuantity;
        this.unitPrice = unitPrice;
        this.description = description;
        this.imageUrl = imageUrl;
        this.isAvailable = isAvailable;
    }


    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Boolean getIsAvailable() { return isAvailable; }
    public void setIsAvailable(Boolean isAvailable) { this.isAvailable = isAvailable; }
}