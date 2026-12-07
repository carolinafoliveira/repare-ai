// Mapeia uma conta na tabela users, criada pela V1, e suas permissões, associadas pela V2.
package br.edu.ifspcjo.repareai.domain.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "users", indexes = @Index(name = "uk_users_email", columnList = "email", unique = true))
public class User {

    // O banco gera o ID, enquanto o e-mail funciona como identificador de login e tem uma restrição de unicidade.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 254)
    private String email;

    // Armazena o resultado do BCrypt usado para conferir a senha durante o login.
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private Gender gender;

    // A conta nasce ativa. Esse estado é consultado durante a autenticação.
    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false, length = 100)
    private String neighborhood;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    // O perfil representa o papel no projeto. A lista de permissões determina o acesso a cada operação.
    @Column(nullable = false, length = 20)
    private UserProfile profile;

    @Column(name = "display_name", length = 100)
    private String displayName;

    // A tabela de junção relaciona usuários e permissões, permitindo compartilhar a mesma permissão.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_permissions",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id"))
    private List<Permission> permissions = new ArrayList<>();

    // O construtor vazio permite ao JPA recuperar contas do banco.
    protected User() {
    }

    public User(
            String name,
            String email,
            String passwordHash,
            LocalDate birthDate,
            Gender gender,
            String neighborhood,
            UserProfile profile,
            String displayName) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.birthDate = birthDate;
        this.gender = gender;
        this.neighborhood = neighborhood;
        this.profile = profile;
        this.displayName = displayName;
        this.active = true;
    }

    // Os getters fornecem os dados usados pelos serviços e pelas respostas. O DTO seleciona o que pode sair na API.
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public Gender getGender() {
        return gender;
    }

    public boolean isActive() {
        return active;
    }

    public String getNeighborhood() {
        return neighborhood;
    }

    public UserProfile getProfile() {
        return profile;
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<Permission> getPermissions() {
        return List.copyOf(permissions);
    }

    // O cadastro usa este método para associar as permissões encontradas no banco.
    public void setPermissions(List<Permission> permissions) {
        this.permissions = new ArrayList<>(permissions);
    }
}
