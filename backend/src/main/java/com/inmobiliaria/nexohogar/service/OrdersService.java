package com.inmobiliaria.nexohogar.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.inmobiliaria.nexohogar.entity.OrderItem;
import com.inmobiliaria.nexohogar.entity.Orders;
import com.inmobiliaria.nexohogar.entity.Orders.OrderStatus;
import com.inmobiliaria.nexohogar.entity.Property;
import com.inmobiliaria.nexohogar.repository.OrderItemRepository;
import com.inmobiliaria.nexohogar.repository.OrdersRepository;
import com.inmobiliaria.nexohogar.repository.PropertyRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrdersService {

    private final OrdersRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PropertyRepository propertyRepository;
    private final JwtService jwtService;

    @Transactional
    public Orders purchase(String token) {

        Long userId = jwtService.extractUserId(token);

        List<OrderItem> items = orderItemRepository.findByUserIdAndOrderIdIsNull(userId);

        if (items.isEmpty()) {
            throw new RuntimeException("No se encontraron propiedades seleccionadas");
        }

        for (OrderItem item : items) {
            Property property = propertyRepository.findById(item.getProperty())
                    .orElseThrow(() -> new RuntimeException("Propiedad no encontrada: " + item.getProperty()));

            int nuevoStock = property.getStock() - item.getQuantity();
            if (nuevoStock < 0) {
                throw new RuntimeException(
                        "Stock insuficiente para: \"" + property.getTitle() + "\"."
                        + " Disponible: " + property.getStock()
                        + ", solicitado: " + item.getQuantity());
            }

            property.setStock(nuevoStock);
            propertyRepository.save(property);
        }

        BigDecimal total = items.stream()
                .map(OrderItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Orders order = new Orders();
        order.setUserId(userId);
        order.setTotalPrice(total);
        order.setStatus(OrderStatus.COMPLETED);
        order.setCreatedAt(LocalDateTime.now());
        orderRepository.save(order);

        items.forEach(item -> item.setOrderId(order.getId()));
        orderItemRepository.saveAll(items);

        return order;
    }
}
