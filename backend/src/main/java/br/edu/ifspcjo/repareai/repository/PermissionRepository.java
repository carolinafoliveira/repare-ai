// Consulta as permissões que o cadastro pode atribuir a uma conta.
package br.edu.ifspcjo.repareai.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifspcjo.repareai.domain.model.Permission;

// JpaRepository fornece operações como findAllById, usado para montar as permissões do cadastro.
public interface PermissionRepository extends JpaRepository<Permission, Long> {
}
