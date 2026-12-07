// Representa uma autorização persistida que pode ser associada a várias contas.
package br.edu.ifspcjo.repareai.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "permissions")
public class Permission {

    // O ID identifica a permissão e a descrição exclusiva guarda o código avaliado pelo Spring Security.
    @Id
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String description;

    // O construtor vazio é usado pelo JPA para reconstruir objetos consultados no banco.
    protected Permission() {
    }

    public Permission(Long id, String description) {
        this.id = id;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }
}
