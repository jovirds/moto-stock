package dev.gui.moto_stock.modules.user.service;

import dev.gui.moto_stock.modules.user.dto.request.RegisterRequest;
import dev.gui.moto_stock.modules.user.dto.request.UserRequest;
import dev.gui.moto_stock.modules.user.dto.response.UserResponse;
import dev.gui.moto_stock.modules.user.ensurer.UserEnsurer;
import dev.gui.moto_stock.modules.user.entity.User;
import dev.gui.moto_stock.modules.user.entity.enums.AppRole;
import dev.gui.moto_stock.modules.user.mapper.UserMapper;
import dev.gui.moto_stock.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    public List<UserResponse> listAll() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    public UserResponse findById(Long id) {

        User user = userEnsurer.ensureUserExists(id);
        return userMapper.toResponse(user);
    }
}
