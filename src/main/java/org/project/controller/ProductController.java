package org.project.controller;

import java.util.List;
import java.util.NoSuchElementException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.project.dto.ProductDto;
import org.project.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Slf4j
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private static final String PRODUCT_NOT_FOUND_ERROR = "Product not found";
    private static final String HAS_ADMIN_ROLE = "hasRole('ADMIN')";
    private static final String HAS_ANY_ROLE = "hasAnyRole('USER', 'ADMIN')";

    private final ProductService service;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(HAS_ANY_ROLE)
    public ResponseEntity<List<ProductDto>> getProducts() {
        return ResponseEntity.ok(service.getProducts());
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(HAS_ADMIN_ROLE)
    public ResponseEntity<ProductDto> findProduct(@PathVariable Long id) {
        return service.findProduct(id)
                      .map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound()
                                            .build());
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(HAS_ADMIN_ROLE)
    public ResponseEntity<ProductDto> addProduct(@RequestBody ProductDto product) {
        return ResponseEntity.ok(service.addProduct(product));
    }

    @PutMapping(value = "/{id}/price", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(HAS_ADMIN_ROLE)
    public ResponseEntity<ProductDto> updatePrice(@PathVariable Long id, @RequestParam double price) {
        return ResponseEntity.ok(service.updatePrice(id, price));
    }

    @DeleteMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(HAS_ADMIN_ROLE)
    public ResponseEntity<Void> deleteProduct(@RequestParam Long id) {
        service.deleteProduct(id);
        return ResponseEntity.noContent()
                             .build();
    }

    @ResponseStatus(BAD_REQUEST)
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> handleProductNotFoundException(NoSuchElementException exception) {
        log.error(PRODUCT_NOT_FOUND_ERROR, exception);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body(exception.getMessage());
    }
}
