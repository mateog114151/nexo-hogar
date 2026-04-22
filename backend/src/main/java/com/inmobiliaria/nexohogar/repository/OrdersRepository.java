package com.inmobiliaria.nexohogar.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.inmobiliaria.nexohogar.entity.Orders;
public interface OrdersRepository extends JpaRepository<Orders, Long> {}
