// Concentra as regras de criação e consulta de contas.
package br.edu.ifspcjo.repareai.service;

import static java.util.Objects.requireNonNull;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifspcjo.repareai.api.dto.UserRegistrationRequest;
import br.edu.ifspcjo.repareai.api.dto.UserResponse;
import br.edu.ifspcjo.repareai.domain.model.User;
import br.edu.ifspcjo.repareai.domain.model.UserProfile;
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
        // Padroniza o e-mail antes de verificar a duplicidade.
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyRegisteredException();
        }

        // Confere o comprimento em bytes porque caracteres acentuados podem ocupar mais de um byte.
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            // Constrói a entidade com os dados validados e transforma a senha em hash antes de salvar.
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

        // Usa a permissão básica da V2 e acrescenta as permissões de pedido da V4 para moradores.
        List<Long> permissionIds = user.getProfile() == UserProfile.MORADOR
                ? List.of(1L, 6L, 7L, 8L)
                : List.of(1L);
        var permissions = permissionRepository.findAllById(requireNonNull(permissionIds));
        if (permissions.size() != permissionIds.size()) {
            throw new IllegalStateException("Default user permissions are not configured.");
        }
        user.setPermissions(permissions);
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    // Ordena as contas por ID e converte cada entidade para o formato de resposta.
    public List<UserResponse> findAll() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    // Busca uma conta pelo identificador e sinaliza quando o registro não existe.
    public UserResponse findById(long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        return UserResponse.from(user);
    }

    // Normaliza nomes de divulgação ausentes ou em branco para null.
    private String normalizeDisplayName(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            return null;
        }
        return displayName.trim();
    }
}
