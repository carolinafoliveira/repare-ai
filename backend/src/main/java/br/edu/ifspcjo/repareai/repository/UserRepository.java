package br.edu.ifspcjo.repareai.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifspcjo.repareai.domain.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmailIgnoreCase(String email);
}
