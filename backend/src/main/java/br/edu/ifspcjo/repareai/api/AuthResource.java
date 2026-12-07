// Recebe e-mail e senha, solicita a autenticação ao Spring Security e devolve o token.
package br.edu.ifspcjo.repareai.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifspcjo.repareai.service.TokenService;

@RestController
@RequestMapping("/api/auth")
public class AuthResource {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AuthResource(AuthenticationManager authenticationManager, TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    // @RequestBody lê o JSON e @Valid verifica os campos antes de enviar as credenciais ao AuthenticationManager.
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        return tokenService.generateToken(authentication);
    }

    // O e-mail precisa ser preenchido e válido. A senha precisa ser preenchida.
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {
    }

    // A resposta transporta o JWT, seu tipo, o prazo de validade e os dados básicos da conta.
    public record LoginResponse(
            String accessToken,
            String tokenType,
            long expiresIn,
            Long userId,
            String name,
            String profile) {
    }
}
