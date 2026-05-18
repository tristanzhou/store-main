package com.example.store.service;

import com.example.store.dto.CustomerDTO;
import com.example.store.dto.CustomerRequest;

import java.util.List;

public interface CustomerService {

    List<CustomerDTO> getAllCustomers();

    List<CustomerDTO> searchCustomersByName(String name);

    CustomerDTO createCustomer(CustomerRequest request);

}
