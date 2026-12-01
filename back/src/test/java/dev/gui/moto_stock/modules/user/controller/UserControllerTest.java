package dev.gui.moto_stock.modules.user.controller;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.GlobalExceptionHandler;
import dev.gui.moto_stock.core.security.CustomUserDetails;
import dev.gui.moto_stock.core.security.CustomUserDetailsService;
import dev.gui.moto_stock.core.security.JwtTokenProvider;
import dev.gui.moto_stock.core.security.SecurityConfig;
import dev.gui.moto_stock.modules.user.dto.request.ChangePasswordRequest;
import dev.gui.moto_stock.modules.user.entity.User;
import dev.gui.moto_stock.modules.user.entity.enums.AppRole;
import dev.gui.moto_stock.modules.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private CustomUserDetails authenticatedUser(Long id, AppRole role) {
        User user = User.builder()
                .name("Usuário Teste")
                .email("usuario" + id + "@motostock.com")
                .password("$2a$10$hash")
                .role(role)
                .build();
        user.setId(id);
        return new CustomUserDetails(user);
    }

    @Test
    void changePassword_ShouldReturnNoContentWithoutBody_WhenRequestIsValid() throws Exception {
        String body = """
                {
                  "currentPassword": "SenhaAntiga@123",
                  "newPassword": "SenhaNova@456",
                  "confirmNewPassword": "SenhaNova@456"
                }
                """;

        mockMvc.perform(patch("/api/users/me/password")
                        .with(user(authenticatedUser(10L, AppRole.EMPLOYEE)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(userService).changePassword(
                eq(10L),
                eq(new ChangePasswordRequest("SenhaAntiga@123", "SenhaNova@456", "SenhaNova@456"))
        );
    }

    @Test
    void changePassword_ShouldIgnoreArbitraryUserIdInPayloadAndUseAuthenticatedUser() throws Exception {
        String body = """
                {
                  "userId": 999,
                  "id": 999,
                  "currentPassword": "SenhaAntiga@123",
                  "newPassword": "SenhaNova@456",
                  "confirmNewPassword": "SenhaNova@456"
                }
                """;

        mockMvc.perform(patch("/api/users/me/password")
                        .with(user(authenticatedUser(5L, AppRole.EMPLOYEE)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNoContent());

        verify(userService).changePassword(eq(5L), any(ChangePasswordRequest.class));
        verify(userService, never()).changePassword(eq(999L), any(ChangePasswordRequest.class));
    }

    @Test
    void changePassword_ShouldRejectUnauthenticatedUser() throws Exception {
        String body = """
                {
                  "currentPassword": "SenhaAntiga@123",
                  "newPassword": "SenhaNova@456",
                  "confirmNewPassword": "SenhaNova@456"
                }
                """;

        mockMvc.perform(patch("/api/users/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().is4xxClientError());

        verifyNoInteractions(userService);
    }

    @Test
    void changePassword_ShouldReturn422StandardError_WhenNewPasswordIsInvalid() throws Exception {
        String body = """
                {
                  "currentPassword": "SenhaAntiga@123",
                  "newPassword": "fraca",
                  "confirmNewPassword": "fraca"
                }
                """;

        mockMvc.perform(patch("/api/users/me/password")
                        .with(user(authenticatedUser(10L, AppRole.MANAGER)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.error").value("Erro de validação nos campos"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/users/me/password"))
                .andExpect(jsonPath("$.timestamp").exists());

        verifyNoInteractions(userService);
    }

    @Test
    void changePassword_ShouldReturn400StandardError_WhenServiceThrowsBusinessRuleException() throws Exception {
        doThrow(new BusinessRuleException("A senha atual está incorreta."))
                .when(userService).changePassword(eq(10L), any(ChangePasswordRequest.class));

        String body = """
                {
                  "currentPassword": "SenhaErrada@123",
                  "newPassword": "SenhaNova@456",
                  "confirmNewPassword": "SenhaNova@456"
                }
                """;

        mockMvc.perform(patch("/api/users/me/password")
                        .with(user(authenticatedUser(10L, AppRole.ADMIN)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Violação de regra de negócio"))
                .andExpect(jsonPath("$.message").value("A senha atual está incorreta."))
                .andExpect(jsonPath("$.path").value("/api/users/me/password"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
