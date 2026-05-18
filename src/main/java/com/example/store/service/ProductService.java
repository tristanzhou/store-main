package com.example.store.service;

import com.example.store.dto.ProductDTO;
import com.example.store.dto.ProductRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    Page<ProductDTO> getAllProducts(Pageable pageable);

    ProductDTO getProductById(Long id);

    ProductDTO createProduct(ProductRequest request);

}
