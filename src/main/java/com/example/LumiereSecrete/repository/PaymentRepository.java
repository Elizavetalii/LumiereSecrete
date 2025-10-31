package com.example.LumiereSecrete.repository;

import com.example.LumiereSecrete.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByOrder_Id(Long orderId);
    List<Payment> findByStatus(String status);
}
