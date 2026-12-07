// Adapta a conta do banco ao formato que o Spring Security usa para autenticar.
package br.edu.ifspcjo.repareai.security;

import java.util.Locale;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import br.edu.ifspcjo.repareai.domain.model.User;
import br.edu.ifspcjo.repareai.repository.UserRepository;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public AppUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    // O Spring chama este método durante o login para buscar a conta pelo e-mail.
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials."));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(user.getPermissions().stream()
                        .map(permission -> permission.getDescription().toUpperCase(Locale.ROOT))
                        .toArray(String[]::new))
                .disabled(!user.isActive())
                .build();
    }
}
