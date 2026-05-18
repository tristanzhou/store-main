package com.example.store.service;

import com.example.store.dto.CustomerDTO;
import com.example.store.dto.CustomerRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CustomerService {

    Page<CustomerDTO> getAllCustomers(Pageable pageable);

    List<CustomerDTO> searchCustomersByName(String name);

    CustomerDTO createCustomer(CustomerRequest request);

}
