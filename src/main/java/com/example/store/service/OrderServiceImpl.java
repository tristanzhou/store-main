package com.example.store.service;

import com.example.store.dto.OrderDTO;
import com.example.store.dto.OrderRequest;
import com.example.store.entity.Customer;
import com.example.store.entity.Order;
import com.example.store.entity.Product;
import com.example.store.exception.ResourceNotFoundException;
import com.example.store.mapper.OrderMapper;
import com.example.store.repository.CustomerRepository;
import com.example.store.repository.OrderRepository;
import com.example.store.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<OrderDTO> getAllOrders(Pageable pageable) {
        log.info("Fetching all orders - page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

        // Step 1: Get paginated order IDs (efficient pagination at DB level)
        Page<Order> orderPage = orderRepository.findAllOrders(pageable);

        if (orderPage.isEmpty()) {
            return Page.empty(pageable);
        }

        // Step 2: Extract order IDs
        List<Long> orderIds = orderPage.getContent().stream().map(Order::getId).toList();

        // Step 3: Fetch orders with customer and products using IDs (avoids N+1 queries)
        List<Order> ordersWithDetails = orderRepository.findAllWithCustomerAndProductsByIds(orderIds);

        // Step 4: Map to DTOs and recreate Page with correct metadata
        List<OrderDTO> orderDTOs = orderMapper.ordersToOrderDTOs(ordersWithDetails);

        Page<OrderDTO> result = new PageImpl<>(orderDTOs, pageable, orderPage.getTotalElements());

        log.debug("Retrieved {} orders", result.getTotalElements());

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        log.info("Fetching order by ID: {}", id);

        Order order = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order", id));

        log.debug("Order found: ID={}, description={}", order.getId(), order.getDescription());

        return orderMapper.orderToOrderDTO(order);
    }

    @Override
    public OrderDTO createOrder(OrderRequest request) {
        log.info(
                "Creating new order for customer ID: {} with {} products",
                request.getCustomerId(),
                request.getProductIds() != null ? request.getProductIds().size() : 0);

        // Fetch the customer
        Customer customer = customerRepository
                .findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.getCustomerId()));

        log.debug("Customer found: ID={}, name={}", customer.getId(), customer.getName());

        // Map request to order entity
        Order order = orderMapper.orderRequestToOrder(request);
        order.setCustomer(customer);

        // Fetch and attach products (productIds is required, so this will always execute)
        List<Product> products = new ArrayList<>();
        if (request.getProductIds() != null) {
            for (Long productId : request.getProductIds()) {
                Product product = productRepository
                        .findById(productId)
                        .orElseThrow(() -> new ResourceNotFoundException("Product", productId));
                products.add(product);
            }
        }
        order.setProducts(products);

        Order savedOrder = orderRepository.save(order);

        log.info("Order created successfully with ID: {}", savedOrder.getId());

        return orderMapper.orderToOrderDTO(savedOrder);
    }

}
