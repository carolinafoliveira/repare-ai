package br.edu.ifspcjo.repareai.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifspcjo.repareai.domain.model.Permission;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
}
