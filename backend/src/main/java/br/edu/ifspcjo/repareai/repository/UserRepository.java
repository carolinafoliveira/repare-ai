// Busca as contas usadas no cadastro, na autenticação e na consulta do perfil.
package br.edu.ifspcjo.repareai.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import br.edu.ifspcjo.repareai.domain.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    // O Optional representa uma busca que pode não encontrar conta. IgnoreCase ignora diferenças de maiúsculas e minúsculas.
    Optional<User> findByEmailIgnoreCase(String email);

    // Consulta apenas se o e-mail existe, usada para detectar duplicidade antes de criar a conta.
    boolean existsByEmailIgnoreCase(String email);
}
