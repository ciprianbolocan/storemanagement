package org.project.mapper;

import org.project.domain.Product;
import org.project.dto.ProductDto;

public class ProductMapper {

    private ProductMapper() {}

    public static Product toEntity(ProductDto productDto) {
        return Product.builder()
                      .name(productDto.name())
                      .price(productDto.price())
                      .description(productDto.description())
                      .build();
    }

    public static ProductDto toDto(Product product) {
        return new ProductDto(product.getName(), product.getPrice(), product.getDescription());
    }
}
