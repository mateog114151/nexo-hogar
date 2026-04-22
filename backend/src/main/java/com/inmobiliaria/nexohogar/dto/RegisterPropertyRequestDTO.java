package com.inmobiliaria.nexohogar.dto;

import java.math.BigDecimal;

import com.inmobiliaria.nexohogar.entity.Property.PropertyType;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class RegisterPropertyRequestDTO {

    @NotBlank(message = "El título es obligatorio")
    private String title;

    @NotNull(message = "El tipo es obligatorio")
    private PropertyType type;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor a 0")
    private BigDecimal price;

    @NotBlank(message = "La ubicación es obligatoria")
    private String location;

    @Min(value = 0, message = "Las habitaciones no pueden ser negativas")
    private Integer bedrooms = 1;

    @Min(value = 0, message = "Los baños no pueden ser negativos")
    private Integer bathrooms = 1;

    @Min(value = 0, message = "El área no puede ser negativa")
    private Double area = 0.0;

    private String description;

    private String imageUrl;
}
