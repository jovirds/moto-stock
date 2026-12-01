package dev.gui.moto_stock.modules.catalog.controller;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.GlobalExceptionHandler;
import dev.gui.moto_stock.core.security.JwtAuthenticationFilter;
import dev.gui.moto_stock.modules.catalog.dto.response.ProductPageResponse;
import dev.gui.moto_stock.modules.catalog.dto.response.ProductResponse;
import dev.gui.moto_stock.modules.catalog.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = ProductController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class)
)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void searchProducts_shouldReturn200WithPageStructure() throws Exception {
        ProductResponse item = new ProductResponse(
                1L, "Capacete Pro", "Desc", "Marca", "Universal",
                "7891234567890", "CAP-001",
                BigDecimal.valueOf(100), BigDecimal.valueOf(180),
                10, 2, true, 1L, 1L,
                LocalDateTime.now(), LocalDateTime.now()
        );
        ProductPageResponse page = new ProductPageResponse(List.of(item), 0, 10, 1L, 1);

        when(productService.searchProducts("Capacete", 0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/products/search")
                        .param("q", "Capacete")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Capacete Pro"))
                .andExpect(jsonPath("$.content[0].SKU").value("CAP-001"))
                .andExpect(jsonPath("$.content[0].barcode").value("7891234567890"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void searchProducts_shouldReturn400InStandardErrorFormatWhenInvalidParams() throws Exception {
        when(productService.searchProducts(" ", 0, 10))
                .thenThrow(new BusinessRuleException("O termo de busca não pode estar em branco."));

        mockMvc.perform(get("/api/products/search")
                        .param("q", " ")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Violação de regra de negócio"))
                .andExpect(jsonPath("$.message").value("O termo de busca não pode estar em branco."))
                .andExpect(jsonPath("$.path").value("/api/products/search"));
    }

    @Test
    void searchProducts_shouldNotConflictWithExistingProductRoutes() throws Exception {
        when(productService.searchProducts("CAP", 0, 10))
                .thenReturn(new ProductPageResponse(List.of(), 0, 10, 0L, 0));
        when(productService.listProductById(1L)).thenReturn(null);
        when(productService.listProductsWithLowStock(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));
        when(productService.listProductsByCategory(eq(2L), any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/api/products/search").param("q", "CAP")).andExpect(status().isOk());
        mockMvc.perform(get("/api/products/1")).andExpect(status().isOk());
        mockMvc.perform(get("/api/products/low-stock")).andExpect(status().isOk());
        mockMvc.perform(get("/api/products/category/2")).andExpect(status().isOk());

        verify(productService).searchProducts("CAP", 0, 10);
        verify(productService).listProductById(1L);
        verify(productService).listProductsWithLowStock(any(Pageable.class));
        verify(productService).listProductsByCategory(eq(2L), any(Pageable.class));
    }
}
