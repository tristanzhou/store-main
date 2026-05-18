package com.example.store.service;

import com.example.store.dto.CustomerDTO;
import com.example.store.dto.CustomerRequest;
import com.example.store.entity.Customer;
import com.example.store.mapper.CustomerMapper;
import com.example.store.repository.CustomerRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerServiceImpl customerService;

    private Customer customer;
    private CustomerDTO customerDTO;
    private CustomerRequest customerRequest;

    @BeforeEach
    void setUp() {
        customerRequest = new CustomerRequest();
        customerRequest.setName("John Doe");

        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");

        customerDTO = new CustomerDTO();
        customerDTO.setId(1L);
        customerDTO.setName("John Doe");
    }

    @Test
    void testGetAllCustomers() {
        Page<Customer> customerPage = new PageImpl<>(List.of(customer));
        when(customerRepository.findAll(any(Pageable.class))).thenReturn(customerPage);
        when(customerMapper.customerToCustomerDTO(any(Customer.class))).thenReturn(customerDTO);

        Page<CustomerDTO> result = customerService.getAllCustomers(PageRequest.of(0, 20));

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("John Doe", result.getContent().get(0).getName());
        verify(customerRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void testCreateCustomer() {
        when(customerMapper.customerRequestToCustomer(any(CustomerRequest.class))).thenReturn(customer);
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);
        when(customerMapper.customerToCustomerDTO(any(Customer.class))).thenReturn(customerDTO);

        CustomerDTO result = customerService.createCustomer(customerRequest);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Doe", result.getName());
        verify(customerMapper, times(1)).customerRequestToCustomer(customerRequest);
        verify(customerRepository, times(1)).save(customer);
        verify(customerMapper, times(1)).customerToCustomerDTO(customer);
    }

    @Test
    void testCreateCustomer_WithNullName_ShouldStillCreate() {
        CustomerRequest invalidRequest = new CustomerRequest();
        invalidRequest.setName(null);

        Customer nullNameCustomer = new Customer();
        nullNameCustomer.setId(2L);
        nullNameCustomer.setName(null);

        CustomerDTO nullNameDTO = new CustomerDTO();
        nullNameDTO.setId(2L);
        nullNameDTO.setName(null);

        when(customerMapper.customerRequestToCustomer(any(CustomerRequest.class))).thenReturn(nullNameCustomer);
        when(customerRepository.save(any(Customer.class))).thenReturn(nullNameCustomer);
        when(customerMapper.customerToCustomerDTO(any(Customer.class))).thenReturn(nullNameDTO);

        CustomerDTO result = customerService.createCustomer(invalidRequest);

        assertNotNull(result);
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void testSearchCustomersByName() {
        when(customerRepository.findByNameContainingIgnoreCase("John"))
                .thenReturn(List.of(customer));
        when(customerMapper.customersToCustomerDTOs(any(List.class)))
                .thenReturn(List.of(customerDTO));

        List<CustomerDTO> result = customerService.searchCustomersByName("John");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
        verify(customerRepository, times(1)).findByNameContainingIgnoreCase("John");
        verify(customerMapper, times(1)).customersToCustomerDTOs(any(List.class));
    }

    @Test
    void testSearchCustomersByName_EmptyResult() {
        when(customerRepository.findByNameContainingIgnoreCase("NonExistent"))
                .thenReturn(List.of());
        when(customerMapper.customersToCustomerDTOs(any(List.class)))
                .thenReturn(List.of());

        List<CustomerDTO> result = customerService.searchCustomersByName("NonExistent");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(customerRepository, times(1)).findByNameContainingIgnoreCase("NonExistent");
    }

}
