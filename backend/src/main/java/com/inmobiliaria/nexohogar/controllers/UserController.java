package com.inmobiliaria.nexohogar.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.inmobiliaria.nexohogar.dto.ChangeRoleRequestDTO;
import com.inmobiliaria.nexohogar.dto.MessageResponseDTO;
import com.inmobiliaria.nexohogar.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PutMapping("/changeRole")
    public ResponseEntity<MessageResponseDTO> changeRole(
            @Valid @RequestBody ChangeRoleRequestDTO dto,
            HttpServletRequest request) {

        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            MessageResponseDTO error = new MessageResponseDTO();
            error.setMessage("Acceso denegado: necesitas rol ADMIN para realizar esta acción");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }

        try {
            return ResponseEntity.ok(userService.changeRole(dto));
        } catch (RuntimeException e) {
            MessageResponseDTO error = new MessageResponseDTO();
            error.setMessage(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
}
