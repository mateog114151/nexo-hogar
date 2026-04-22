package com.inmobiliaria.nexohogar.dto;
import java.math.BigDecimal;
import lombok.Data;
@Data
public class PurchaseHistoryResponseDTO {
    private BigDecimal totalPrice;
    private String status;
    private String title;
    private String type;
    private String location;
    private Integer bedrooms;
    private Integer bathrooms;
    private Double area;
    private String imageUrl;
    private Integer quantity;
    private BigDecimal price;
}
