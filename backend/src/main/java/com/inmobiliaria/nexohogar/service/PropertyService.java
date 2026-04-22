package com.inmobiliaria.nexohogar.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.inmobiliaria.nexohogar.dto.PropertyClientResponseDTO;
import com.inmobiliaria.nexohogar.dto.RegisterPropertyRequestDTO;
import com.inmobiliaria.nexohogar.dto.RegisterPropertyResponseDTO;
import com.inmobiliaria.nexohogar.entity.Property;
import com.inmobiliaria.nexohogar.repository.PropertyRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyRepository propertyRepository;

    public RegisterPropertyResponseDTO create(RegisterPropertyRequestDTO dto) {
        int nuevoStock = propertyRepository.countByTitleIgnoreCaseAndLocationIgnoreCase(
                dto.getTitle(), dto.getLocation()) + 1;

        Property property = mapToEntity(dto);
        property.setStock(nuevoStock);

        List<Property> existentes = propertyRepository.findByTitleIgnoreCase(dto.getTitle())
                .stream()
                .filter(p -> p.getLocation().equalsIgnoreCase(dto.getLocation()))
                .toList();

        for (Property p : existentes) {
            p.setStock(nuevoStock);
        }
        propertyRepository.saveAll(existentes);

        Property saved = propertyRepository.save(property);
        return mapToResponse(saved, "Propiedad \"" + saved.getTitle() + "\" registrada correctamente. Stock actual: " + saved.getStock());
    }

    public List<Property> findAll() {
        return propertyRepository.findAll();
    }

    public Property findById(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se encontró ninguna propiedad con el id " + id));
    }

    public RegisterPropertyResponseDTO update(Long id, RegisterPropertyRequestDTO dto) {
        Property existing = findById(id);
        existing.setTitle(dto.getTitle());
        existing.setType(dto.getType());
        existing.setPrice(dto.getPrice());
        existing.setLocation(dto.getLocation());
        existing.setBedrooms(dto.getBedrooms());
        existing.setBathrooms(dto.getBathrooms());
        existing.setArea(dto.getArea());
        existing.setDescription(dto.getDescription());
        existing.setImageUrl(dto.getImageUrl());
        Property updated = propertyRepository.save(existing);
        return mapToResponse(updated, "Propiedad \"" + updated.getTitle() + "\" actualizada correctamente");
    }

    public void delete(Long id) {
        Property existing = findById(id);
        propertyRepository.delete(existing);

        List<Property> restantes = propertyRepository.findByTitleIgnoreCase(existing.getTitle())
                .stream()
                .filter(p -> p.getLocation().equalsIgnoreCase(existing.getLocation()))
                .toList();

        int nuevoStock = restantes.size();
        for (Property p : restantes) {
            p.setStock(nuevoStock);
        }
        propertyRepository.saveAll(restantes);
    }

    public PropertyClientResponseDTO mapToClientDTO(Property p) {
        PropertyClientResponseDTO dto = new PropertyClientResponseDTO();
        dto.setId(p.getId());
        dto.setTitle(p.getTitle());
        dto.setType(p.getType());
        dto.setPrice(p.getPrice());
        dto.setLocation(p.getLocation());
        dto.setBedrooms(p.getBedrooms());
        dto.setBathrooms(p.getBathrooms());
        dto.setArea(p.getArea());
        dto.setDescription(p.getDescription());
        dto.setImageUrl(p.getImageUrl());
        dto.setStock(p.getStock());
        return dto;
    }

    private Property mapToEntity(RegisterPropertyRequestDTO dto) {
        Property p = new Property();
        p.setTitle(dto.getTitle());
        p.setType(dto.getType());
        p.setPrice(dto.getPrice());
        p.setLocation(dto.getLocation());
        p.setBedrooms(dto.getBedrooms());
        p.setBathrooms(dto.getBathrooms());
        p.setArea(dto.getArea());
        p.setDescription(dto.getDescription());
        p.setImageUrl(dto.getImageUrl());
        return p;
    }

    private RegisterPropertyResponseDTO mapToResponse(Property p, String message) {
        RegisterPropertyResponseDTO response = new RegisterPropertyResponseDTO();
        response.setId(p.getId());
        response.setTitle(p.getTitle());
        response.setType(p.getType());
        response.setPrice(p.getPrice());
        response.setLocation(p.getLocation());
        response.setBedrooms(p.getBedrooms());
        response.setBathrooms(p.getBathrooms());
        response.setArea(p.getArea());
        response.setDescription(p.getDescription());
        response.setImageUrl(p.getImageUrl());
        response.setStock(p.getStock());
        response.setCreatedAt(p.getCreatedAt());
        response.setMessage(message);
        return response;
    }
}
