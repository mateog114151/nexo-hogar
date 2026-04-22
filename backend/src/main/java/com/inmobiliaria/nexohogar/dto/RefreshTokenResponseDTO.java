package com.inmobiliaria.nexohogar.dto;
import lombok.Data;
@Data
public class RefreshTokenResponseDTO extends MessageResponseDTO {
    private String jwt;
}
