package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.model.Order;
import com.example.LumiereSecrete.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    public List<Order> getByUser(Long userId) {
        return orderRepository.findByUser_Id(userId);
    }

    public List<Order> getByStore(Long storeId) {
        return orderRepository.findByStore_Id(storeId);
    }

    public List<Order> getByStatus(Long statusId) {
        return orderRepository.findByStatus_Id(statusId);
    }

    public Order create(Order order) {
        return orderRepository.save(order);
    }

    public void delete(Long id) {
        if (orderRepository.existsByStore_Id(id)) {
            throw new IllegalStateException("Cannot delete order: store has linked orders");
        }
        orderRepository.deleteById(id);
    }

    public void deleteMultiple(List<Long> ids) {
        orderRepository.deleteAllByIdInBatch(ids);
    }
}
