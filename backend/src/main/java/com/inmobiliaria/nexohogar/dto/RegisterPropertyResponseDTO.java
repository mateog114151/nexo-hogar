package com.inmobiliaria.nexohogar.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.inmobiliaria.nexohogar.entity.Property.PropertyType;

import lombok.Data;

@Data
public class RegisterPropertyResponseDTO {

    private Long id;
    private String title;
    private PropertyType type;
    private BigDecimal price;
    private String location;
    private Integer bedrooms;
    private Integer bathrooms;
    private Double area;
    private String description;
    private String imageUrl;
    private Integer stock;
    private LocalDateTime createdAt;
    private String message;
}
