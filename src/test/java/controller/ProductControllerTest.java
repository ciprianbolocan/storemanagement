package controller;

import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.project.Application;
import org.project.controller.ProductController;
import org.project.dto.ProductDto;
import org.project.service.ProductService;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = Application.class)
class ProductControllerTest {


    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String ADMIN_ROLE = "ADMIN";
    private static final String USER_ROLE = "USER";

    @MockBean
    private ProductService productService;

    @BeforeEach
    void setUp() {
        ProductController productController = new ProductController(productService);
        mockMvc = MockMvcBuilders.standaloneSetup(productController)
                                 .build();
    }

    @Test
    @SneakyThrows
    @WithMockUser(roles = ADMIN_ROLE)
    void shouldAddProducts() {
        ProductDto productDto = buildProductDto();

        when(productService.addProduct(any(ProductDto.class))).thenReturn(productDto);

        mockMvc.perform(post("/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(productDto)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.name").value("Test product"))
               .andExpect(jsonPath("$.price").value(100.0))
               .andExpect(jsonPath("$.description").value("Test description"));
    }

    @Test
    @SneakyThrows
    @WithMockUser(roles = {USER_ROLE, ADMIN_ROLE})
    void shouldGetAllProducts() {
        ProductDto productDto1 = buildProductDto();
        ProductDto productDto2 = buildProductDto();

        List<ProductDto> productDtos = List.of(productDto1, productDto2);

        when(productService.getProducts()).thenReturn(productDtos);

        mockMvc.perform(get("/products")
                            .contentType(MediaType.APPLICATION_JSON))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$[0].name").value("Test product"))
               .andExpect(jsonPath("$[0].price").value(100.0))
               .andExpect(jsonPath("$[0].description").value("Test description"))
               .andExpect(jsonPath("$[1].name").value("Test product"))
               .andExpect(jsonPath("$[1].price").value(100.0))
               .andExpect(jsonPath("$[1].description").value("Test description"));
    }

    @Test
    @SneakyThrows
    @WithMockUser(roles = {USER_ROLE, ADMIN_ROLE})
    void shouldFindProducts() {
        ProductDto productDto = buildProductDto();

        when(productService.findProduct(1L)).thenReturn(Optional.of(productDto));

        mockMvc.perform(get("/products/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.name").value("Test product"))
               .andExpect(jsonPath("$.price").value(100.0))
               .andExpect(jsonPath("$.description").value("Test description"));
    }

    @Test
    @SneakyThrows
    @WithMockUser(roles = ADMIN_ROLE)
    void shouldUpdatePrice() {
        ProductDto productDto = buildProductDto();

        when(productService.updatePrice(1L, 100)).thenReturn(productDto);

        mockMvc.perform(put("/products/1/price")
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("price", "100.0"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.price").value(100.0));
    }

    @Test
    @SneakyThrows
    @WithMockUser(roles = ADMIN_ROLE)
    void shouldDeleteProduct() {
        doNothing().when(productService)
                   .deleteProduct(1L);

        mockMvc.perform(delete("/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("id", "1"))
               .andExpect(status().isNoContent());
    }

    private ProductDto buildProductDto() {
        return new ProductDto(
            "Test product",
            100.0,
            "Test description");
    }
}
