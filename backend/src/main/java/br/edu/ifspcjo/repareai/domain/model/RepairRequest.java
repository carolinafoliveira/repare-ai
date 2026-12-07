// Mapeia a solicitação na tabela criada pela migração V4 e vincula cada pedido ao morador.
package br.edu.ifspcjo.repareai.domain.model;

import java.time.LocalDate;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "repair_requests")
public class RepairRequest {

    // O MySQL gera o identificador do pedido quando o registro é inserido.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_name", nullable = false, length = 120)
    private String itemName;

    // Grava o nome da categoria, de modo que a ordem dos valores do enum possa mudar sem alterar o significado dos registros.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private RepairCategory category;

    @Column(nullable = false, length = 1000)
    private String description;

    // A data de criação é definida no cadastro e fica fora das atualizações do Hibernate.
    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDate createdDate;

    // Vários pedidos podem pertencer a uma conta. A chave estrangeira guarda essa relação.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false, updatable = false)
    private User requester;

    // O construtor vazio permite que o JPA carregue a entidade.
    protected RepairRequest() {
    }

    // A criação define dono e data. O método update concentra a atribuição dos campos editáveis.
    public RepairRequest(User requester, String itemName, RepairCategory category, String description) {
        this.requester = requester;
        this.createdDate = LocalDate.now();
        update(itemName, category, description);
    }

    // Remove espaços nas extremidades do nome e da descrição antes de atribuir os valores.
    public void update(String itemName, RepairCategory category, String description) {
        this.itemName = itemName.strip();
        this.category = category;
        this.description = description.strip();
    }

    // Os métodos get disponibilizam os campos à conversão para a resposta da API.
    public Long getId() {
        return id;
    }

    public String getItemName() {
        return itemName;
    }

    public RepairCategory getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public User getRequester() {
        return requester;
    }
}
