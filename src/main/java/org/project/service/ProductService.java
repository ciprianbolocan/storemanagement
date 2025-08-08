package org.project.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.project.domain.Product;
import org.project.dto.ProductDto;
import org.project.mapper.ProductMapper;
import org.project.persistence.ProductRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    public static final String PRODUCT_NOT_FOUND = "Product not found";

    private final ProductRepository repository;

    public List<ProductDto> getProducts() {
        return repository.findAll()
                         .stream()
                         .map(ProductMapper::toDto)
                         .toList();
    }

    public ProductDto addProduct(ProductDto product) {
        Product savedProduct = repository.save(ProductMapper.toEntity(product));
        return ProductMapper.toDto(savedProduct);
    }

    public Optional<ProductDto> findProduct(Long id) {
        return repository.findById(id)
                         .map(ProductMapper::toDto)
                         .or(Optional::empty);
    }

    public ProductDto updatePrice(Long id, double newPrice) {
        Product product = repository.findById(id)
                                    .orElseThrow(() -> new NoSuchElementException(PRODUCT_NOT_FOUND));
        Product updatedProduct = product.toBuilder()
                                        .price(newPrice)
                                        .build();
        Product savedProduct = repository.save(updatedProduct);
        return ProductMapper.toDto(savedProduct);
    }

    public void deleteProduct(Long id) {
        if (!repository.existsById(id)) {
            throw new NoSuchElementException(PRODUCT_NOT_FOUND);
        }
        repository.deleteById(id);
    }
}
