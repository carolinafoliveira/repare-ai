// Consulta pedidos do morador e aplica os filtros no banco de dados.
package br.edu.ifspcjo.repareai.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.edu.ifspcjo.repareai.domain.model.RepairCategory;
import br.edu.ifspcjo.repareai.domain.model.RepairRequest;

public interface RepairRequestRepository extends JpaRepository<RepairRequest, Long> {

    // Consulta um único pedido usando tanto o ID quanto o e-mail do dono.
    Optional<RepairRequest> findByIdAndRequesterEmail(long id, String email);

    // Ignora filtros ausentes, inclui as datas limite e ordena os pedidos mais recentes primeiro.
    @Query("""
            select request from RepairRequest request join fetch request.requester requester
            where requester.email = :email
              and (:category is null or request.category = :category)
              and (:initialDate is null or request.createdDate >= :initialDate)
              and (:finalDate is null or request.createdDate <= :finalDate)
            order by request.createdDate desc, request.id desc
            """)
    List<RepairRequest> filter(@Param("email") String email, @Param("category") RepairCategory category,
            @Param("initialDate") LocalDate initialDate, @Param("finalDate") LocalDate finalDate);
}
