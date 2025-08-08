package service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.project.domain.Product;
import org.project.dto.ProductDto;
import org.project.persistence.ProductRepository;
import org.project.service.ProductService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldAddProduct() {
        Product product = buildProduct(1L);
        ProductDto productDto = buildProductDto();

        when(repository.save(any(Product.class))).thenReturn(product);

        ProductDto result = productService.addProduct(productDto);

        assertEquals(productDto, result);
    }

    @Test
    void shouldFindProduct() {
        Product product = buildProduct(1L);
        ProductDto productDto = buildProductDto();

        when(repository.findById(1L)).thenReturn(Optional.of(product));

        Optional<ProductDto> result = productService.findProduct(1L);

        assertEquals(Optional.of(productDto), result);
    }

    @Test
    void shouldGetProducts() {
        Product product1 = buildProduct(1L);
        Product product2 = buildProduct(2L);

        ProductDto productDto1 = buildProductDto();
        ProductDto productDto2 = buildProductDto();

        when(repository.findAll()).thenReturn(List.of(product1, product2));
        List<ProductDto> result = productService.getProducts();

        assertEquals(List.of(productDto1, productDto2), result);
    }

    @Test
    void shouldUpdatePrice() {
        Product product = buildProduct(1L);
        Product updatedProduct = product.toBuilder()
                                        .price(150.0)
                                        .build();

        ProductDto updatedProductDto = buildProductDto(150.0);

        when(repository.findById(1L)).thenReturn(Optional.of(product));
        when(repository.save(any(Product.class))).thenReturn(updatedProduct);

        ProductDto result = productService.updatePrice(1L, 150.0);

        assertEquals(updatedProductDto, result);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingPriceForNonExistentProduct() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> productService.updatePrice(1L, 150.0));
    }

    @Test
    void shouldDeleteProduct() {
        when(repository.existsById(1L)).thenReturn(true);

        productService.deleteProduct(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentProduct() {
        when(repository.existsById(1L)).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> productService.deleteProduct(1L));
    }

    private Product buildProduct(long id) {
        return Product.builder()
                      .id(id)
                      .name("Test product")
                      .price(100.0)
                      .description("Test description")
                      .build();
    }

    private ProductDto buildProductDto() {
        return new ProductDto(
            "Test product",
            100.0,
            "Test description");
    }

    private ProductDto buildProductDto(double price) {
        return new ProductDto(
            "Test product",
            price,
            "Test description");
    }
}
