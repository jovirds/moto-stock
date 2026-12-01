package dev.gui.moto_stock.modules.user.service;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.core.security.CustomUserDetailsService;
import dev.gui.moto_stock.modules.user.dto.request.ChangePasswordRequest;
import dev.gui.moto_stock.modules.user.ensurer.UserEnsurer;
import dev.gui.moto_stock.modules.user.entity.User;
import dev.gui.moto_stock.modules.user.entity.enums.AppRole;
import dev.gui.moto_stock.modules.user.mapper.UserMapper;
import dev.gui.moto_stock.modules.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    private PasswordEncoder passwordEncoder;
    private UserEnsurer userEnsurer;
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userEnsurer = new UserEnsurer(userRepository, passwordEncoder);
        userService = new UserService(userRepository, userMapper, passwordEncoder, userEnsurer);

        user = User.builder()
                .name("João Silva")
                .email("joao@motostock.com")
                .password(passwordEncoder.encode("SenhaAntiga@123"))
                .role(AppRole.EMPLOYEE)
                .build();
        user.setId(1L);
    }

    @Test
    void changePassword_ShouldEncodeNewPasswordAndPreserveOtherUserFields_WhenCurrentPasswordIsCorrect() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ChangePasswordRequest request = new ChangePasswordRequest(
                "SenhaAntiga@123",
                "SenhaNova@456",
                "SenhaNova@456"
        );

        userService.changePassword(1L, request);

        verify(userRepository).save(user);
        assertNotEquals("SenhaNova@456", user.getPassword());
        assertTrue(passwordEncoder.matches("SenhaNova@456", user.getPassword()));
        assertFalse(passwordEncoder.matches("SenhaAntiga@123", user.getPassword()));
        assertEquals("João Silva", user.getName());
        assertEquals("joao@motostock.com", user.getEmail());
        assertEquals(AppRole.EMPLOYEE, user.getRole());
    }

    @Test
    void changePassword_ShouldAuthenticateWithNewPasswordAndRejectOldPassword() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("joao@motostock.com")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ChangePasswordRequest request = new ChangePasswordRequest(
                "SenhaAntiga@123",
                "SenhaNova@456",
                "SenhaNova@456"
        );

        userService.changePassword(1L, request);

        CustomUserDetailsService userDetailsService = new CustomUserDetailsService(userRepository);
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);

        Authentication authenticated = authProvider.authenticate(
                new UsernamePasswordAuthenticationToken("joao@motostock.com", "SenhaNova@456")
        );
        assertTrue(authenticated.isAuthenticated());

        assertThrows(BadCredentialsException.class, () -> authProvider.authenticate(
                new UsernamePasswordAuthenticationToken("joao@motostock.com", "SenhaAntiga@123")
        ));
    }

    @Test
    void changePassword_ShouldThrowBusinessRuleException_WhenCurrentPasswordIsIncorrect() {
        String originalHash = user.getPassword();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        ChangePasswordRequest request = new ChangePasswordRequest(
                "SenhaErrada@123",
                "SenhaNova@456",
                "SenhaNova@456"
        );

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> userService.changePassword(1L, request)
        );

        assertEquals("A senha atual está incorreta.", exception.getMessage());
        assertEquals(originalHash, user.getPassword());
        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_ShouldThrowBusinessRuleException_WhenConfirmationDoesNotMatch() {
        String originalHash = user.getPassword();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        ChangePasswordRequest request = new ChangePasswordRequest(
                "SenhaAntiga@123",
                "SenhaNova@456",
                "OutraSenha@789"
        );

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> userService.changePassword(1L, request)
        );

        assertEquals("A confirmação da nova senha não confere.", exception.getMessage());
        assertEquals(originalHash, user.getPassword());
        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_ShouldThrowResourceNotFoundException_WhenUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ChangePasswordRequest request = new ChangePasswordRequest(
                "SenhaAntiga@123",
                "SenhaNova@456",
                "SenhaNova@456"
        );

        assertThrows(ResourceNotFoundException.class, () -> userService.changePassword(99L, request));
        verify(userRepository, never()).save(any());
    }
}
