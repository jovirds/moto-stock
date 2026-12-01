package dev.gui.moto_stock.modules.user.ensurer;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.modules.user.entity.User;
import dev.gui.moto_stock.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserEnsurer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public void ensureEmailNotExists(String email) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new BusinessRuleException("Já existe um usuário cadastrado com este e-mail: " + email);
        }
    }

    public User ensureUserExists(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com o ID: " + id));
    }

    public void ensureCurrentPasswordMatches(String rawCurrentPassword, String encodedPassword) {
        if (!passwordEncoder.matches(rawCurrentPassword, encodedPassword)) {
            throw new BusinessRuleException("A senha atual está incorreta.");
        }
    }

    public void ensureNewPasswordMatchesConfirmation(String newPassword, String confirmNewPassword) {
        if (!newPassword.equals(confirmNewPassword)) {
            throw new BusinessRuleException("A confirmação da nova senha não confere.");
        }
    }
}
