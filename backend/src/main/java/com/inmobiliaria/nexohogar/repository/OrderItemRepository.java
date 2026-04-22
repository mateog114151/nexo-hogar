package com.inmobiliaria.nexohogar.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.inmobiliaria.nexohogar.entity.OrderItem;
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderIdIsNull();
    List<OrderItem> findByUserIdAndOrderIdIsNull(Long userId);
    List<OrderItem> findByUserIdAndOrderIdIsNotNull(Long userId);
    List<OrderItem> findByOrderIdIsNotNull();
}
