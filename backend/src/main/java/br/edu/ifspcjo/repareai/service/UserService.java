package br.edu.ifspcjo.repareai.service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifspcjo.repareai.api.dto.UserRegistrationRequest;
import br.edu.ifspcjo.repareai.api.dto.UserResponse;
import br.edu.ifspcjo.repareai.domain.model.Permission;
import br.edu.ifspcjo.repareai.domain.model.User;
import br.edu.ifspcjo.repareai.repository.PermissionRepository;
import br.edu.ifspcjo.repareai.repository.UserRepository;
import br.edu.ifspcjo.repareai.service.exception.EmailAlreadyRegisteredException;
import br.edu.ifspcjo.repareai.service.exception.PasswordTooLongException;
import br.edu.ifspcjo.repareai.service.exception.UserNotFoundException;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PermissionRepository permissionRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.permissionRepository = permissionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse save(UserRegistrationRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyRegisteredException();
        }

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new PasswordTooLongException();
        }

        User user = new User(
                request.name().trim(),
                email,
                passwordEncoder.encode(request.password()),
                request.birthDate(),
                request.gender(),
                request.neighborhood().trim(),
                request.profile(),
                normalizeDisplayName(request.displayName()));

        user.setPermissions(List.of(permissionRepository.findById(1L)
                .orElseThrow(() -> new IllegalStateException("Default user permission is not configured."))));
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        return UserResponse.from(user);
    }

    private String normalizeDisplayName(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            return null;
        }
        return displayName.trim();
    }
}
