package com.example.ecommerce.services;

import com.example.ecommerce.dtos.ProductDto;
import com.example.ecommerce.mappers.ProductMapper;
import com.example.ecommerce.models.Category;
import com.example.ecommerce.models.Product;
import com.example.ecommerce.repositories.CategoryRepository;
import com.example.ecommerce.repositories.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.stream.Collectors;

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
        if (!Set.of("id", "name", "price", "stockQuantity", "category.name", "isActive", "createdAt").contains(sortBy)) {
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

    public ResponseEntity<?> addProduct(ProductDto productDto) {
        Category category = categoryRepository.findById(productDto.getCategoryId())
                .orElse(null);
        if (category == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ProductDto("Category not found with id: " + productDto.getCategoryId()));
        }

        Product product = productMapper.toEntity(productDto);
        product.setCategory(category);

        if (product.getCreatedAt() == null) {
            product.setCreatedAt(LocalDateTime.now());
        }
        Product savedProduct = productRepository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(productMapper.toDto(savedProduct));
    }

    @Transactional
    public ResponseEntity<?> addProductsBatch(List<ProductDto> productDtos) {
        List<ProductDto> createdDtos = new ArrayList<>();
        List<Map<String, Object>> conflictingItems = new ArrayList<>();
        List<Product> productsToSave = new ArrayList<>();
        Set<Integer> categoryIds = productDtos.stream()
                .map(ProductDto::getCategoryId)
                .collect(Collectors.toSet());
        Map<Integer, Category> categoryMap = categoryRepository.findAllById(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, category -> category));
        Set<String> processedKeys = new HashSet<>();
        for (ProductDto dto : productDtos) {
            Category category = categoryMap.get(dto.getCategoryId());
            String reason;
            if (category == null) {
                reason = "Category not found with id: " + dto.getCategoryId();
                conflictingItems.add(Map.of("dto", dto, "reason", reason));
                continue;
            }
            if (productRepository.existsByNameAndCategory(dto.getName(), category)) {
                reason = "Product name '" + dto.getName() + "' already exists for category: '" + category.getName() + "'";
                conflictingItems.add(Map.of("dto", dto, "reason", reason));
                continue;
            }
            String uniqueKey = dto.getName() + ":" + category.getId();
            if (!processedKeys.add(uniqueKey)) {
                reason = "Duplicate entry in batch: '" + dto.getName() + "' for category: '" + category.getName() + "'";
                conflictingItems.add(Map.of("dto", dto, "reason", reason));
                continue;
            }
            Product product = productMapper.toEntity(dto);
            product.setCategory(category);
            if (product.getCreatedAt() == null) {
                product.setCreatedAt(LocalDateTime.now());
            }
            productsToSave.add(product);
        }
        if (!productsToSave.isEmpty()) {
            var savedProducts = productRepository.saveAll(productsToSave);
            createdDtos = savedProducts.stream()
                    .map(productMapper::toDto)
                    .toList();
        }
        Map<String, Object> responseBody = Map.of(
                "created", createdDtos,
                "conflicted", conflictingItems
        );
        if (!createdDtos.isEmpty() && conflictingItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
        } else if (createdDtos.isEmpty() && !conflictingItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(responseBody);
        } else if (!createdDtos.isEmpty() && !conflictingItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(responseBody);
        } else {
            return ResponseEntity.ok(responseBody);
        }
    }

    public ResponseEntity<ProductDto> getProduct(int id) {
        return productRepository.findById(id)
                .map(product -> ResponseEntity.ok(productMapper.toDto(product)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<?> updateProduct(int id, ProductDto productDto) {
        return productRepository.findById(id)
                .map(existingProduct -> {
                    Category category = categoryRepository.findById(productDto.getCategoryId())
                            .orElse(null);
                    if (category == null) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ProductDto("Category not found with id: " + productDto.getCategoryId()));
                    }

                    // Check if name changed, and if so, check for conflict
                    if (!existingProduct.getName().equals(productDto.getName()) &&
                            productRepository.existsByNameAndCategory(productDto.getName(), category)) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(new ProductDto("Product name '" + productDto.getName() + "' already exists for category: '" + category.getName() + "'"));
                    }

                    Product product = productMapper.toEntity(productDto);
                    product.setId(id);
                    product.setCategory(category);
                    product.setCreatedAt(existingProduct.getCreatedAt());

                    Product updatedProduct = productRepository.save(product);
                    return ResponseEntity.ok(productMapper.toDto(updatedProduct));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<?> deleteProductById(int id) {
        // @Where clause handles the check, this will 404 if not found or already deleted
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        // @SQLDelete annotation handles the soft-delete
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    public ResponseEntity<List<ProductDto>> getDeletedProducts() {
        var deletedProducts = productRepository.findAllDeleted()
                .stream()
                .map(productMapper::toDto)
                .toList();
        return ResponseEntity.ok(deletedProducts);
    }

    public ResponseEntity<?> restoreProduct(int id) {
        // Use native query to find by ID, ignoring @Where filter
        return productRepository.findTrulyById(id)
                .map(product -> {
                    if (!product.isDeleted()) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(new ProductDto("Product '" + product.getName() + "' is not deleted."));
                    }

                    product.setDeleted(false);
                    Product savedProduct = productRepository.save(product);
                    return ResponseEntity.ok(productMapper.toDto(savedProduct));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}