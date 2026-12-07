// Expõe o cadastro público e as consultas de conta protegidas por permissões.
package br.edu.ifspcjo.repareai.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifspcjo.repareai.api.dto.UserRegistrationRequest;
import br.edu.ifspcjo.repareai.api.dto.UserResponse;
import br.edu.ifspcjo.repareai.service.UserService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserResource {

    private final UserService userService;

    public UserResource(UserService userService) {
        this.userService = userService;
    }

    // A listagem de todas as contas exige a permissão de administrador.
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public List<UserResponse> list() {
        return userService.findAll();
    }

    // O cadastro recebe JSON validado e devolve 201 quando a conta é criada.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserRegistrationRequest request) {
        return userService.save(request);
    }

    // Esta operação exige ROLE_USER e busca o identificador indicado na URL.
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public UserResponse findById(@PathVariable Long id) {
        return userService.findById(id);
    }
}
