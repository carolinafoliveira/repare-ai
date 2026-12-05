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

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_name", nullable = false, length = 120)
    private String itemName;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private RepairCategory category;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDate createdDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false, updatable = false)
    private User requester;

    protected RepairRequest() {
    }

    public RepairRequest(User requester, String itemName, RepairCategory category, String description) {
        this.requester = requester;
        this.createdDate = LocalDate.now();
        update(itemName, category, description);
    }

    public void update(String itemName, RepairCategory category, String description) {
        this.itemName = itemName.strip();
        this.category = category;
        this.description = description.strip();
    }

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
