package com.example.store.service;

import com.example.store.dto.ProductDTO;
import com.example.store.dto.ProductRequest;
import com.example.store.entity.Product;
import com.example.store.exception.ResourceNotFoundException;
import com.example.store.mapper.ProductMapper;
import com.example.store.repository.ProductRepository;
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
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> getAllProducts(Pageable pageable) {
        log.info("Fetching all products - page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

        // Step 1: Get paginated product IDs (efficient pagination at DB level)
        Page<Product> productPage = productRepository.findAllProducts(pageable);

        if (productPage.isEmpty()) {
            return Page.empty(pageable);
        }

        // Step 2: Extract product IDs
        List<Long> productIds = productPage.getContent().stream().map(Product::getId).toList();

        // Step 3: Fetch products with orders using IDs (avoids N+1 queries)
        List<Product> productsWithOrders = productRepository.findAllWithOrdersByIds(productIds);

        // Step 4: Map to DTOs and recreate Page with correct metadata
        List<ProductDTO> productDTOs = productMapper.productsToProductDTOs(productsWithOrders);

        Page<ProductDTO> result = new PageImpl<>(productDTOs, pageable, productPage.getTotalElements());

        log.debug("Retrieved {} products", result.getTotalElements());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        log.info("Fetching product by ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        log.debug("Product found: ID={}, description={}", product.getId(), product.getDescription());

        return productMapper.productToProductDTO(product);
    }

    @Override
    public ProductDTO createProduct(ProductRequest request) {
        log.info("Creating new product with description: '{}'", request.getDescription());

        Product product = productMapper.productRequestToProduct(request);
        Product savedProduct = productRepository.save(product);

        log.info("Product created successfully with ID: {}", savedProduct.getId());

        return productMapper.productToProductDTO(savedProduct);
    }

}
