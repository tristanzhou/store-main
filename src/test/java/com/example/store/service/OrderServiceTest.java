package com.example.store.service;

import com.example.store.dto.OrderDTO;
import com.example.store.dto.OrderRequest;
import com.example.store.entity.Customer;
import com.example.store.entity.Order;
import com.example.store.exception.ResourceNotFoundException;
import com.example.store.mapper.OrderMapper;
import com.example.store.repository.CustomerRepository;
import com.example.store.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
        when(orderRepository.findAll()).thenReturn(List.of(order));
        when(orderMapper.ordersToOrderDTOs(any(List.class))).thenReturn(List.of(orderDTO));

        List<OrderDTO> result = orderService.getAllOrders();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Order", result.get(0).getDescription());
        verify(orderRepository, times(1)).findAll();
        verify(orderMapper, times(1)).ordersToOrderDTOs(any(List.class));
    }

    @Test
    void testCreateOrder_Success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(orderMapper.orderRequestToOrder(any(OrderRequest.class))).thenReturn(order);
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(orderMapper.orderToOrderDTO(any(Order.class))).thenReturn(orderDTO);

        OrderDTO result = orderService.createOrder(orderRequest);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Order", result.getDescription());
        verify(customerRepository, times(1)).findById(1L);
        verify(orderMapper, times(1)).orderRequestToOrder(orderRequest);
        verify(orderRepository, times(1)).save(order);
        verify(orderMapper, times(1)).orderToOrderDTO(order);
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
        when(orderRepository.findAll()).thenReturn(List.of());
        when(orderMapper.ordersToOrderDTOs(any(List.class))).thenReturn(List.of());

        List<OrderDTO> result = orderService.getAllOrders();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(orderRepository, times(1)).findAll();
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
