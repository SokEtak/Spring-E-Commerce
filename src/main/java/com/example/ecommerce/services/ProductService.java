package com.example.ecommerce.services;

import com.example.ecommerce.dtos.ProductDto;
import com.example.ecommerce.mappers.ProductMapper;
import com.example.ecommerce.models.Product;
import com.example.ecommerce.repositories.CategoryRepository;
import com.example.ecommerce.repositories.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper,
                          CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.categoryRepository = categoryRepository;
    }

    public ResponseEntity<List<ProductDto>> getProducts(String sortBy, String direction) {
        if (!Set.of("id", "name", "price", "stockQuantity", "category", "isActive", "createdAt").contains(sortBy)) {
            sortBy = "id";
        }
        if (!Set.of("asc", "desc").contains(direction.toLowerCase())) {
            direction = "asc";
        }

        Sort sort = Sort.by(direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);

        List<ProductDto> products = productRepository.findAll(sort)
                .stream()
                .map(productMapper::toDto)
                .toList();
        return ResponseEntity.ok(products);
    }

    public ResponseEntity<ProductDto> addProduct(ProductDto productDto) {
        // Validate category
        if (productDto.getCategory() != null && !productDto.getCategory().isEmpty() &&
                categoryRepository.findByName(productDto.getCategory()).isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ProductDto("Category " + productDto.getCategory() + " does not exist"));
        }

        Product product = productMapper.toEntity(productDto);
        // Set createdAt if null
        if (product.getCreatedAt() == null) {
            product.setCreatedAt(LocalDateTime.now());
        }
        Product savedProduct = productRepository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(productMapper.toDto(savedProduct));
    }

    public ResponseEntity<ProductDto> getProduct(int id) {
        return productRepository.findById(id)
                .map(product -> ResponseEntity.ok(productMapper.toDto(product))) // Fix: Call toDto(product)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<ProductDto> updateProduct(int id, ProductDto productDto) {
        return productRepository.findById(id)
                .map(existingProduct -> {
                    // Validate category
                    if (productDto.getCategory() != null && !productDto.getCategory().isEmpty() &&
                            categoryRepository.findByName(productDto.getCategory()).isEmpty()) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ProductDto("Category " + productDto.getCategory() + " does not exist"));
                    }

                    Product product = productMapper.toEntity(productDto);
                    product.setId(id);
                    // Preserve original createdAt
                    product.setCreatedAt(existingProduct.getCreatedAt());
                    Product updatedProduct = productRepository.save(product);
                    return ResponseEntity.ok(productMapper.toDto(updatedProduct));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<Void> deleteProductById(int id) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}