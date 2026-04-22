package com.inmobiliaria.nexohogar.dto;
import lombok.Data;
@Data
public class LoginResponseDTO extends MessageResponseDTO {
    private String jwt;
}
