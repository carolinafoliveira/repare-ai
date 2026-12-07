// Configura a proteção de senhas e quais origens podem chamar a API pelo navegador.
package br.edu.ifspcjo.repareai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ApiConfiguration {

    // Registra BCrypt como algoritmo de hash para gravar e verificar senhas.
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Usa a origem configurada para decidir de onde o navegador pode chamar a API.
    @Bean
    WebMvcConfigurer corsConfigurer(
            @Value("${app.cors.allowed-origin:http://localhost:4200}") String allowedOrigin) {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(@NonNull CorsRegistry registry) {
                // A política se aplica a /api/** e permite os métodos e cabeçalhos usados pelo Angular.
                registry.addMapping("/api/**")
                        .allowedOrigins(allowedOrigin)
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("Content-Type", "Authorization", "Accept")
                        // As chamadas usam o cabeçalho Authorization. O navegador pode guardar o resultado da verificação preliminar por uma hora.
                        .allowCredentials(false)
                        .maxAge(3600);
            }
        };
    }
}
