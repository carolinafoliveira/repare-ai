package br.edu.ifspcjo.repareai.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import br.edu.ifspcjo.repareai.domain.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
