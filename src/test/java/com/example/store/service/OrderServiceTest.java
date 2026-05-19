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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order order;
    private OrderDTO orderDTO;
    private OrderRequest orderRequest;
    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");

        orderRequest = new OrderRequest();
        orderRequest.setDescription("Test Order");
        orderRequest.setCustomerId(1L);
        orderRequest.setProductIds(List.of(10L));

        order = new Order();
        order.setId(1L);
        order.setDescription("Test Order");
        order.setCustomer(customer);

        orderDTO = new OrderDTO();
        orderDTO.setId(1L);
        orderDTO.setDescription("Test Order");
    }

    @Test
    void testGetAllOrders() {
        Page<Order> orderPage = new PageImpl<>(List.of(order));
        when(orderRepository.findAll(any(Pageable.class))).thenReturn(orderPage);
        when(orderMapper.orderToOrderDTO(any(Order.class))).thenReturn(orderDTO);

        Page<OrderDTO> result = orderService.getAllOrders(PageRequest.of(0, 20));

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Test Order", result.getContent().get(0).getDescription());
        verify(orderRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void testCreateOrder_Success() {
        Product product = new Product();
        product.setId(10L);
        product.setDescription("Widget");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(orderMapper.orderRequestToOrder(any(OrderRequest.class))).thenReturn(order);
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(orderMapper.orderToOrderDTO(any(Order.class))).thenReturn(orderDTO);

        OrderDTO result = orderService.createOrder(orderRequest);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Order", result.getDescription());
        verify(customerRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).findById(10L);
        verify(orderMapper, times(1)).orderRequestToOrder(orderRequest);
        verify(orderRepository, times(1)).save(order);
        verify(orderMapper, times(1)).orderToOrderDTO(order);
    }

    @Test
    void testCreateOrder_WithProducts_ShouldAttachProducts() {
        Product product1 = new Product();
        product1.setId(10L);
        product1.setDescription("Widget");

        Product product2 = new Product();
        product2.setId(20L);
        product2.setDescription("Gadget");

        orderRequest.setProductIds(List.of(10L, 20L));

        OrderDTO dtoWithProducts = new OrderDTO();
        dtoWithProducts.setId(1L);
        dtoWithProducts.setDescription("Test Order");
        dtoWithProducts.setProductIds(List.of(10L, 20L));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product1));
        when(productRepository.findById(20L)).thenReturn(Optional.of(product2));
        when(orderMapper.orderRequestToOrder(any(OrderRequest.class))).thenReturn(order);
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(orderMapper.orderToOrderDTO(any(Order.class))).thenReturn(dtoWithProducts);

        OrderDTO result = orderService.createOrder(orderRequest);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertNotNull(result.getProductIds());
        assertEquals(2, result.getProductIds().size());
        verify(customerRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).findById(10L);
        verify(productRepository, times(1)).findById(20L);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void testCreateOrder_ProductNotFound_ShouldThrowException() {
        orderRequest.setProductIds(List.of(999L));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(999L)).thenReturn(Optional.empty());
        when(orderMapper.orderRequestToOrder(any(OrderRequest.class))).thenReturn(order);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.createOrder(orderRequest)
        );

        assertTrue(exception.getMessage().contains("Product"));
        assertTrue(exception.getMessage().contains("999"));
        verify(customerRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).findById(999L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCreateOrder_CustomerNotFound_ShouldThrowException() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        OrderRequest invalidRequest = new OrderRequest();
        invalidRequest.setDescription("Test Order");
        invalidRequest.setCustomerId(999L);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.createOrder(invalidRequest)
        );

        assertTrue(exception.getMessage().contains("Customer"));
        assertTrue(exception.getMessage().contains("999"));
        verify(customerRepository, times(1)).findById(999L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCreateOrder_WithNullCustomerId_ShouldThrowException() {
        OrderRequest invalidRequest = new OrderRequest();
        invalidRequest.setDescription("Test Order");
        invalidRequest.setCustomerId(null);

        when(customerRepository.findById(null)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.createOrder(invalidRequest));
        verify(customerRepository, times(1)).findById(null);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testGetAllOrders_EmptyList() {
        Page<Order> emptyPage = new PageImpl<>(List.of());
        when(orderRepository.findAll(any(Pageable.class))).thenReturn(emptyPage);

        Page<OrderDTO> result = orderService.getAllOrders(PageRequest.of(0, 20));

        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        verify(orderRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void testGetOrderById_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderMapper.orderToOrderDTO(any(Order.class))).thenReturn(orderDTO);

        OrderDTO result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Order", result.getDescription());
        verify(orderRepository, times(1)).findById(1L);
        verify(orderMapper, times(1)).orderToOrderDTO(order);
    }

    @Test
    void testGetOrderById_WithProducts_ShouldIncludeProductIds() {
        Product product1 = new Product();
        product1.setId(10L);
        product1.setDescription("Widget");

        Product product2 = new Product();
        product2.setId(20L);
        product2.setDescription("Gadget");

        order.setProducts(List.of(product1, product2));

        OrderDTO dtoWithProducts = new OrderDTO();
        dtoWithProducts.setId(1L);
        dtoWithProducts.setDescription("Test Order");
        dtoWithProducts.setProductIds(List.of(10L, 20L));

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderMapper.orderToOrderDTO(any(Order.class))).thenReturn(dtoWithProducts);

        OrderDTO result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertNotNull(result.getProductIds());
        assertEquals(2, result.getProductIds().size());
        assertEquals(10L, result.getProductIds().get(0));
        assertEquals(20L, result.getProductIds().get(1));
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    void testGetOrderById_NotFound_ShouldThrowException() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.getOrderById(999L)
        );

        assertTrue(exception.getMessage().contains("Order"));
        assertTrue(exception.getMessage().contains("999"));
        verify(orderRepository, times(1)).findById(999L);
    }

}
