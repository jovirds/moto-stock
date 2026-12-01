package dev.gui.moto_stock.modules.user.service;

import dev.gui.moto_stock.modules.user.dto.request.ChangePasswordRequest;
import dev.gui.moto_stock.modules.user.dto.request.RegisterRequest;
import dev.gui.moto_stock.modules.user.dto.request.UserRequest;
import dev.gui.moto_stock.modules.user.dto.response.UserResponse;
import dev.gui.moto_stock.modules.user.ensurer.UserEnsurer;
import dev.gui.moto_stock.modules.user.entity.User;
import dev.gui.moto_stock.modules.user.entity.enums.AppRole;
import dev.gui.moto_stock.modules.user.mapper.UserMapper;
import dev.gui.moto_stock.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final PasswordEncoder passwordEncoder;

    private final UserEnsurer userEnsurer;


    @Transactional
    public UserResponse createUser(UserRequest request) {

        userEnsurer.ensureEmailNotExists(request.email());

        User userToSave = userMapper.toEntity(request);

        userToSave.setPassword(passwordEncoder.encode(request.password()));

        User savedUser = userRepository.save(userToSave);
        return userMapper.toResponse(savedUser);
    }

    @Transactional
    public UserResponse registerUser(RegisterRequest request) {
        UserRequest registerRequest = new UserRequest(
                request.name(),
                request.email(),
                request.password(),
                AppRole.EMPLOYEE
        );

        return createUser(registerRequest);
    }

    public Page<UserResponse> listAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toResponse);
    }

    public UserResponse findById(Long id) {

        User user = userEnsurer.ensureUserExists(id);
        return userMapper.toResponse(user);
    }

    @Transactional
    public void changePassword(Long authenticatedUserId, ChangePasswordRequest request) {
        User user = userEnsurer.ensureUserExists(authenticatedUserId);

        userEnsurer.ensureCurrentPasswordMatches(request.currentPassword(), user.getPassword());
        userEnsurer.ensureNewPasswordMatchesConfirmation(request.newPassword(), request.confirmNewPassword());

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }
}
