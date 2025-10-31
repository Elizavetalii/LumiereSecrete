package com.example.LumiereSecrete.repository;

import com.example.LumiereSecrete.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser_Id(Long userId);
    List<Order> findByStore_Id(Long storeId);
    List<Order> findByStatus_Id(Long statusId);
    boolean existsByStore_Id(Long storeId);
}
