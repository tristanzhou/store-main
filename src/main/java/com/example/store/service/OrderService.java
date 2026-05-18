package com.example.store.service;

import com.example.store.dto.OrderDTO;
import com.example.store.dto.OrderRequest;

import java.util.List;

public interface OrderService {

    List<OrderDTO> getAllOrders();

    OrderDTO createOrder(OrderRequest request);

}
