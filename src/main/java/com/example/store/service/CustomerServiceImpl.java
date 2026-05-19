package com.example.store.service;

import com.example.store.dto.CustomerDTO;
import com.example.store.dto.CustomerRequest;
import com.example.store.entity.Customer;
import com.example.store.mapper.CustomerMapper;
import com.example.store.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerDTO> getAllCustomers(Pageable pageable) {
        log.info("Fetching all customers - page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

        // Step 1: Get paginated customer IDs (efficient pagination at DB level)
        Page<Customer> customerPage = customerRepository.findAllCustomers(pageable);

        if (customerPage.isEmpty()) {
            return Page.empty(pageable);
        }

        // Step 2: Extract customer IDs
        List<Long> customerIds = customerPage.getContent().stream()
                .map(Customer::getId)
                .toList();

        // Step 3: Fetch customers with orders using IDs (avoids in-memory pagination)
        List<Customer> customersWithOrders = customerRepository.findAllWithOrdersByIds(customerIds);

        // Step 4: Map to DTOs and recreate Page with correct metadata
        List<CustomerDTO> customerDTOs = customerMapper.customersToCustomerDTOs(customersWithOrders);

        Page<CustomerDTO> result = new PageImpl<>(customerDTOs, pageable, customerPage.getTotalElements());

        log.debug("Retrieved {} customers", result.getTotalElements());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDTO> searchCustomersByName(String name) {
        log.info("Searching customers by name containing: '{}'", name);

        List<CustomerDTO> result =
                customerMapper.customersToCustomerDTOs(customerRepository.findByNameContainingIgnoreCase(name));

        log.debug("Found {} customers matching '{}'", result.size(), name);
        return result;
    }

    @Override
    public CustomerDTO createCustomer(CustomerRequest request) {
        log.info("Creating new customer with name: '{}'", request.getName());

        Customer customer = customerMapper.customerRequestToCustomer(request);
        Customer savedCustomer = customerRepository.save(customer);

        log.info("Customer created successfully with ID: {}", savedCustomer.getId());

        return customerMapper.customerToCustomerDTO(savedCustomer);
    }

}
