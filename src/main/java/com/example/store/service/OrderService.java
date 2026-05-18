package com.example.store.service;

import com.example.store.dto.OrderDTO;
import com.example.store.dto.OrderRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {

    Page<OrderDTO> getAllOrders(Pageable pageable);

    OrderDTO getOrderById(Long id);

    OrderDTO createOrder(OrderRequest request);

}
