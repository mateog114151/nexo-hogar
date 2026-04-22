package com.inmobiliaria.nexohogar.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.inmobiliaria.nexohogar.dto.MessageResponseDTO;
import com.inmobiliaria.nexohogar.dto.OrderItemsRequestDTO;
import com.inmobiliaria.nexohogar.service.JwtService;
import com.inmobiliaria.nexohogar.service.OrderItemService;
import com.inmobiliaria.nexohogar.service.OrdersService;
import com.inmobiliaria.nexohogar.service.TokenBlacklistService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/ordersItems")
@RequiredArgsConstructor
public class OrderController {

    private final TokenBlacklistService tokenBlacklistService;
    private final OrderItemService orderItemService;
    private final OrdersService ordersService;
    private final JwtService jwtService;

    @PostMapping("/selectProduct")
    public ResponseEntity<?> selectProducts(@RequestBody OrderItemsRequestDTO request, HttpServletRequest httpRequest) {

        if (request == null || request.getPropertyIds() == null || request.getPropertyIds().isEmpty()) {
            MessageResponseDTO error = new MessageResponseDTO();
            error.setMessage("Debes seleccionar al menos una propiedad");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }

        String token = extractToken(httpRequest);
        if (token == null) return tokenMissing();
        if (tokenBlacklistService.isBlacklisted(token)) return sessionClosed();

        String role = jwtService.extractRole(token);
        if (!role.equals("CLIENT")) return forbidden();

        orderItemService.saveItems(request, token);
        MessageResponseDTO response = new MessageResponseDTO();
        response.setMessage("Propiedad(es) seleccionada(s) correctamente");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/purchase")
    public ResponseEntity<?> purchase(HttpServletRequest httpRequest) {
        String token = extractToken(httpRequest);
        if (token == null) return tokenMissing();
        if (tokenBlacklistService.isBlacklisted(token)) return sessionClosed();

        String role = jwtService.extractRole(token);
        if (!role.equals("CLIENT")) return forbidden();

        ordersService.purchase(token);
        MessageResponseDTO response = new MessageResponseDTO();
        response.setMessage("Adquisición realizada exitosamente");
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @GetMapping("/viewSelectedProducts")
    public ResponseEntity<?> getSelectedProducts(HttpServletRequest httpRequest) {
        String token = extractToken(httpRequest);
        if (token == null) return tokenMissing();
        if (tokenBlacklistService.isBlacklisted(token)) return sessionClosed();

        String role = jwtService.extractRole(token);
        if (!role.equals("CLIENT")) return forbidden();

        return ResponseEntity.ok(orderItemService.getSelectedItems(token));
    }

    @DeleteMapping("/deleteItem/{itemId}")
    public ResponseEntity<?> deleteItem(@PathVariable Long itemId, HttpServletRequest httpRequest) {
        String token = extractToken(httpRequest);
        if (token == null) return tokenMissing();
        if (tokenBlacklistService.isBlacklisted(token)) return sessionClosed();

        String role = jwtService.extractRole(token);
        if (!role.equals("CLIENT")) return forbidden();

        Long userId = jwtService.extractUserId(token);
        orderItemService.deleteItem(itemId, userId);

        MessageResponseDTO response = new MessageResponseDTO();
        response.setMessage("Propiedad eliminada del carrito correctamente");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/purchaseHistory")
    public ResponseEntity<?> getPurchaseHistory(HttpServletRequest httpRequest) {
        String token = extractToken(httpRequest);
        if (token == null) return tokenMissing();
        if (tokenBlacklistService.isBlacklisted(token)) return sessionClosed();

        String role = jwtService.extractRole(token);
        if (!role.equals("CLIENT")) return forbidden();

        try {
            return ResponseEntity.ok(orderItemService.getPurchaseHistory(token));
        } catch (RuntimeException e) {
            MessageResponseDTO error = new MessageResponseDTO();
            error.setMessage(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/admin/purchaseHistory")
    public ResponseEntity<?> getAllPurchaseHistory(HttpServletRequest httpRequest) {
        String token = extractToken(httpRequest);
        if (token == null) return tokenMissing();
        if (tokenBlacklistService.isBlacklisted(token)) return sessionClosed();

        String role = jwtService.extractRole(token);
        if (!role.equals("ADMIN")) return forbidden();

        try {
            return ResponseEntity.ok(orderItemService.getAllPurchaseHistory());
        } catch (RuntimeException e) {
            MessageResponseDTO error = new MessageResponseDTO();
            error.setMessage(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
        return authHeader.substring(7);
    }

    private ResponseEntity<MessageResponseDTO> tokenMissing() {
        MessageResponseDTO e = new MessageResponseDTO(); e.setMessage("Token no proporcionado");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e);
    }

    private ResponseEntity<MessageResponseDTO> sessionClosed() {
        MessageResponseDTO e = new MessageResponseDTO(); e.setMessage("La sesión fue cerrada, inicia sesión nuevamente");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e);
    }

    private ResponseEntity<MessageResponseDTO> forbidden() {
        MessageResponseDTO e = new MessageResponseDTO(); e.setMessage("No tienes permisos para realizar esta acción");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e);
    }
}
