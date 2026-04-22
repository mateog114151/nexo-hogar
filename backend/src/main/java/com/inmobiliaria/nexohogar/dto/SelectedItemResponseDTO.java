package com.inmobiliaria.nexohogar.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class SelectedItemResponseDTO {
    private Long itemId;
    private Integer quantity;
    private BigDecimal price;
    private Long propertyId;
    private String title;
    private String type;
    private String location;
    private Integer bedrooms;
    private Integer bathrooms;
    private Double area;
    private String imageUrl;
}
