package dev.gui.moto_stock.modules.sales.controller;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.GlobalExceptionHandler;
import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.core.security.CustomUserDetails;
import dev.gui.moto_stock.core.security.CustomUserDetailsService;
import dev.gui.moto_stock.core.security.JwtAuthenticationFilter;
import dev.gui.moto_stock.core.security.JwtTokenProvider;
import dev.gui.moto_stock.core.security.SecurityConfig;
import dev.gui.moto_stock.modules.sales.dto.request.SaleDiscountRequest;
import dev.gui.moto_stock.modules.sales.dto.response.SaleResponse;
import dev.gui.moto_stock.modules.sales.service.SaleService;
import dev.gui.moto_stock.modules.user.entity.User;
import dev.gui.moto_stock.modules.user.entity.enums.AppRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SaleController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, GlobalExceptionHandler.class})
class SaleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SaleService saleService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void applyDiscount_withoutAuthentication_returnsUnauthorizedOrForbidden() throws Exception {
        mockMvc.perform(patch("/api/sales/1/discount")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"percentage\": 10.00}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void applyDiscount_asEmployeeWithValidPercentage_returnsOk() throws Exception {
        SaleResponse response = new SaleResponse(
                1L, null, "Venda Avulsa", 10L,
                new BigDecimal("10.00"), new BigDecimal("20.00"), new BigDecimal("180.00"),
                true, LocalDateTime.now(), List.of()
        );
        when(saleService.applyDiscount(eq(1L), any(SaleDiscountRequest.class), eq(AppRole.EMPLOYEE)))
                .thenReturn(response);

        mockMvc.perform(patch("/api/sales/1/discount")
                        .with(authenticatedAs(AppRole.EMPLOYEE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"percentage\": 10.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.discountPercentage").value(10.00))
                .andExpect(jsonPath("$.discountAmount").value(20.00))
                .andExpect(jsonPath("$.totalAmount").value(180.00));
    }

    @Test
    void applyDiscount_whenBusinessRuleViolated_returnsBadRequestWithStandardError() throws Exception {
        when(saleService.applyDiscount(eq(1L), any(SaleDiscountRequest.class), eq(AppRole.EMPLOYEE)))
                .thenThrow(new BusinessRuleException("Percentual de desconto excede o limite permitido para o seu perfil."));

        mockMvc.perform(patch("/api/sales/1/discount")
                        .with(authenticatedAs(AppRole.EMPLOYEE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"percentage\": 11.00}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Violação de regra de negócio"));
    }

    @Test
    void applyDiscount_whenSaleNotFound_returnsNotFoundWithStandardError() throws Exception {
        when(saleService.applyDiscount(eq(999L), any(SaleDiscountRequest.class), eq(AppRole.ADMIN)))
                .thenThrow(new ResourceNotFoundException("Venda não encontrada com o ID: 999"));

        mockMvc.perform(patch("/api/sales/999/discount")
                        .with(authenticatedAs(AppRole.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"percentage\": 10.00}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Recurso não encontrado"));
    }

    @Test
    void applyDiscount_withInvalidPercentage_returnsUnprocessableEntity() throws Exception {
        for (String payload : List.of("{\"percentage\": 0}", "{\"percentage\": -5}", "{\"percentage\": 101}")) {
            mockMvc.perform(patch("/api/sales/1/discount")
                            .with(authenticatedAs(AppRole.ADMIN))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.status").value(422))
                    .andExpect(jsonPath("$.error").value("Erro de validação nos campos"));
        }
    }

    private RequestPostProcessor authenticatedAs(AppRole role) {
        User user = User.builder()
                .name("Tester")
                .email("tester@motostock.dev")
                .password("encoded")
                .role(role)
                .build();
        user.setId(42L);
        return user(new CustomUserDetails(user));
    }
}
