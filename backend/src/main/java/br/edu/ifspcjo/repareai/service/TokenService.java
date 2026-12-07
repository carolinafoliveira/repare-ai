// Emite o JWT assinado após o login e inclui nele a identidade e as permissões da conta.
package br.edu.ifspcjo.repareai.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import br.edu.ifspcjo.repareai.api.AuthResource.LoginResponse;
import br.edu.ifspcjo.repareai.domain.model.User;
import br.edu.ifspcjo.repareai.repository.UserRepository;

@Service
public class TokenService {

    // O emissor precisa coincidir com o valor esperado na validação do JWT.
    private static final String ISSUER = "repare-ai-api";
    // Define uma hora de validade para o token retornado pelo login.
    private static final long TOKEN_TTL_SECONDS = 3600;

    private final JwtEncoder encoder;
    private final UserRepository userRepository;

    public TokenService(JwtEncoder encoder, UserRepository userRepository) {
        this.encoder = encoder;
        this.userRepository = userRepository;
    }

    // Carrega os dados da conta autenticada para montar o conteúdo do token e da resposta.
    public LoginResponse generateToken(Authentication authentication) {
        Instant now = Instant.now();
        User user = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated account no longer exists."));
        List<String> authorities = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(authority -> authority.startsWith("ROLE_"))
                .distinct()
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .issuedAt(now)
                .expiresAt(now.plus(TOKEN_TTL_SECONDS, ChronoUnit.SECONDS))
                .subject(user.getEmail())
                .claim("authorities", authorities)
                .claim("user_id", user.getId())
                .claim("name", user.getName())
                .claim("profile", user.getProfile().name())
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String accessToken = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new LoginResponse(
                accessToken,
                "Bearer",
                TOKEN_TTL_SECONDS,
                user.getId(),
                user.getName(),
                user.getProfile().name());
    }
}
