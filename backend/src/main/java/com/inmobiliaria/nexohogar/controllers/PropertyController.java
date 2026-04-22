package com.inmobiliaria.nexohogar.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.inmobiliaria.nexohogar.dto.MessageResponseDTO;
import com.inmobiliaria.nexohogar.dto.PropertyClientResponseDTO;
import com.inmobiliaria.nexohogar.dto.RegisterPropertyRequestDTO;
import com.inmobiliaria.nexohogar.dto.RegisterPropertyResponseDTO;
import com.inmobiliaria.nexohogar.entity.Property;
import com.inmobiliaria.nexohogar.service.PropertyService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/properties")
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyService propertyService;

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody RegisterPropertyRequestDTO dto,
                                    HttpServletRequest request) {
        if (!isAdmin(request)) return forbidden();
        try {
            RegisterPropertyResponseDTO response = propertyService.create(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return error("No se pudo registrar la propiedad: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<?> findAll(HttpServletRequest request) {
        try {
            List<Property> properties = propertyService.findAll();
            if (properties.isEmpty()) {
                return error("No hay propiedades registradas en el sistema", HttpStatus.OK);
            }
            if (isAdmin(request)) {
                return ResponseEntity.ok(properties);
            }
            List<PropertyClientResponseDTO> result = properties.stream()
                    .map(propertyService::mapToClientDTO)
                    .toList();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return error("Error al obtener las propiedades: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id, HttpServletRequest request) {
        try {
            Property property = propertyService.findById(id);
            if (isAdmin(request)) return ResponseEntity.ok(property);
            return ResponseEntity.ok(propertyService.mapToClientDTO(property));
        } catch (RuntimeException e) {
            return error(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @Valid @RequestBody RegisterPropertyRequestDTO dto,
                                    HttpServletRequest request) {
        if (!isAdmin(request)) return forbidden();
        try {
            RegisterPropertyResponseDTO response = propertyService.update(id, dto);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return error(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, HttpServletRequest request) {
        if (!isAdmin(request)) return forbidden();
        try {
            Property property = propertyService.findById(id);
            String nombre = property.getTitle();
            propertyService.delete(id);
            return ok("Propiedad \"" + nombre + "\" eliminada correctamente");
        } catch (RuntimeException e) {
            return error(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    private boolean isAdmin(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        return "ADMIN".equals(role);
    }

    private ResponseEntity<MessageResponseDTO> forbidden() {
        return error("Acceso denegado: necesitas rol ADMIN para realizar esta acción", HttpStatus.FORBIDDEN);
    }

    private ResponseEntity<MessageResponseDTO> ok(String mensaje) {
        MessageResponseDTO response = new MessageResponseDTO();
        response.setMessage(mensaje);
        return ResponseEntity.ok(response);
    }

    private ResponseEntity<MessageResponseDTO> error(String mensaje, HttpStatus status) {
        MessageResponseDTO response = new MessageResponseDTO();
        response.setMessage(mensaje);
        return ResponseEntity.status(status).body(response);
    }
}
