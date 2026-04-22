package com.inmobiliaria.nexohogar.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.inmobiliaria.nexohogar.dto.OrderItemsRequestDTO;
import com.inmobiliaria.nexohogar.dto.PurchaseHistoryAdminResponseDTO;
import com.inmobiliaria.nexohogar.dto.PurchaseHistoryResponseDTO;
import com.inmobiliaria.nexohogar.dto.SelectedItemResponseDTO;
import com.inmobiliaria.nexohogar.entity.OrderItem;
import com.inmobiliaria.nexohogar.entity.Orders;
import com.inmobiliaria.nexohogar.entity.Property;
import com.inmobiliaria.nexohogar.repository.OrderItemRepository;
import com.inmobiliaria.nexohogar.repository.OrdersRepository;
import com.inmobiliaria.nexohogar.repository.PropertyRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final PropertyRepository propertyRepository;
    private final JwtService jwtService;
    private final OrdersRepository ordersRepository;

    public List<OrderItem> saveItems(OrderItemsRequestDTO requestDTO, String token) {
        List<OrderItem> items = new ArrayList<>();

        Long userId = jwtService.extractUserId(token);

        for (Long propertyId : requestDTO.getPropertyIds()) {
            Property property = propertyRepository.findById(propertyId)
                    .orElseThrow(() -> new RuntimeException("Propiedad no encontrada: " + propertyId));

            OrderItem item = new OrderItem();
            item.setProperty(propertyId);
            item.setQuantity(requestDTO.getPropertyIds().size());
            item.setPrice(property.getPrice());
            item.setUserId(userId);

            if (item.getQuantity() > 1) {
                item.setPrice(property.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            }

            orderItemRepository.save(item);
            items.add(item);
        }

        return items;
    }

    public List<SelectedItemResponseDTO> getSelectedItems(String token) {
        Long userId = jwtService.extractUserId(token);
        List<OrderItem> items = orderItemRepository.findByUserIdAndOrderIdIsNull(userId);

        if (items.isEmpty()) {
            throw new RuntimeException("No tienes propiedades seleccionadas");
        }

        return items.stream().map(item -> {
            Property property = propertyRepository.findById(item.getProperty())
                    .orElseThrow(() -> new RuntimeException("Propiedad no encontrada: " + item.getProperty()));

            SelectedItemResponseDTO response = new SelectedItemResponseDTO();
            response.setItemId(item.getId());
            response.setQuantity(item.getQuantity());
            response.setPrice(item.getPrice());
            response.setPropertyId(property.getId());
            response.setTitle(property.getTitle());
            response.setType(property.getType() != null ? property.getType().name() : "N/A");
            response.setLocation(property.getLocation());
            response.setBedrooms(property.getBedrooms());
            response.setBathrooms(property.getBathrooms());
            response.setArea(property.getArea());
            response.setImageUrl(property.getImageUrl());

            return response;
        }).collect(Collectors.toList());
    }

    public void deleteItem(Long itemId, Long userId) {
        OrderItem item = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Ítem no encontrado"));

        if (!item.getUserId().equals(userId)) {
            throw new RuntimeException("No puedes eliminar un ítem que no es tuyo");
        }

        if (item.getOrderId() != null) {
            throw new RuntimeException("No puedes eliminar una propiedad que ya fue adquirida");
        }

        orderItemRepository.delete(item);
    }

    public List<PurchaseHistoryResponseDTO> getPurchaseHistory(String token) {
        Long userId = jwtService.extractUserId(token);
        List<OrderItem> items = orderItemRepository.findByUserIdAndOrderIdIsNotNull(userId);

        if (items.isEmpty()) {
            throw new RuntimeException("No tienes historial de adquisiciones");
        }

        return items.stream().map(item -> {
            Property property = propertyRepository.findById(item.getProperty())
                    .orElseThrow(() -> new RuntimeException("Propiedad no encontrada: " + item.getProperty()));

            Orders order = ordersRepository.findById(item.getOrderId())
                    .orElseThrow(() -> new RuntimeException("Orden no encontrada"));

            PurchaseHistoryResponseDTO response = new PurchaseHistoryResponseDTO();
            response.setTotalPrice(order.getTotalPrice());
            response.setStatus(order.getStatus().name());
            response.setTitle(property.getTitle());
            response.setType(property.getType() != null ? property.getType().name() : "N/A");
            response.setLocation(property.getLocation());
            response.setBedrooms(property.getBedrooms());
            response.setBathrooms(property.getBathrooms());
            response.setArea(property.getArea());
            response.setImageUrl(property.getImageUrl());
            response.setQuantity(item.getQuantity());
            response.setPrice(item.getPrice());

            return response;
        }).collect(Collectors.toList());
    }

    public List<PurchaseHistoryAdminResponseDTO> getAllPurchaseHistory() {
        List<OrderItem> items = orderItemRepository.findByOrderIdIsNotNull();

        if (items.isEmpty()) {
            throw new RuntimeException("No hay historial de adquisiciones");
        }

        return items.stream().map(item -> {
            Property property = propertyRepository.findById(item.getProperty())
                    .orElseThrow(() -> new RuntimeException("Propiedad no encontrada: " + item.getProperty()));

            Orders order = ordersRepository.findById(item.getOrderId())
                    .orElseThrow(() -> new RuntimeException("Orden no encontrada"));

            PurchaseHistoryAdminResponseDTO response = new PurchaseHistoryAdminResponseDTO();
            response.setUserId(item.getUserId());
            response.setTotalPrice(order.getTotalPrice());
            response.setStatus(order.getStatus().name());
            response.setTitle(property.getTitle());
            response.setType(property.getType() != null ? property.getType().name() : "N/A");
            response.setLocation(property.getLocation());
            response.setBedrooms(property.getBedrooms());
            response.setBathrooms(property.getBathrooms());
            response.setArea(property.getArea());
            response.setImageUrl(property.getImageUrl());
            response.setQuantity(item.getQuantity());
            response.setPrice(item.getPrice());

            return response;
        }).collect(Collectors.toList());
    }
}
