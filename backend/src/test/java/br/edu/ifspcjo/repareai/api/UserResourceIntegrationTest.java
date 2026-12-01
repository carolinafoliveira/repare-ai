package br.edu.ifspcjo.repareai.api;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasKey;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifspcjo.repareai.repository.UserRepository;
import br.edu.ifspcjo.repareai.repository.PermissionRepository;
import br.edu.ifspcjo.repareai.domain.model.Permission;
import br.edu.ifspcjo.repareai.domain.model.User;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:repareai;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "app.security.jwt-secret-base64=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
})
@AutoConfigureMockMvc
@Transactional
class UserResourceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void seedPermissions() {
        permissionRepository.save(new Permission(1L, "ROLE_USER"));
        permissionRepository.save(new Permission(2L, "ROLE_ADMIN"));
    }

    @Test
    void registersAndReturnsUserWithoutPassword() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUser("ana@example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("ana@example.com"))
                .andExpect(jsonPath("$.profile").value("MORADOR"))
                .andExpect(jsonPath("$", not(hasKey("password"))))
                .andReturn();

        String id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();

        String token = loginToken("ana@example.com", "senha-segura-123");

        mockMvc.perform(get("/api/users/{id}", id).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@example.com"))
                .andExpect(jsonPath("$", not(hasKey("password"))));

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.userMessage")
                        .value("Você não tem permissão para executar esta ação"));

        String storedPassword = userRepository.findAll().get(0).getPasswordHash();
        assertNotEquals("senha-segura-123", storedPassword);
        assertTrue(passwordEncoder.matches("senha-segura-123", storedPassword));
    }

    @Test
    void rejectsDuplicateEmailWithoutReturningPassword() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUser("ana@example.com")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUser("ANA@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$[0].userMessage").value("E-mail já cadastrado"));
    }

    @Test
    void returnsNotFoundForUnknownUser() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUser("ana@example.com")))
                .andExpect(status().isCreated());
        String token = loginToken("ana@example.com", "senha-segura-123");

        mockMvc.perform(get("/api/users/999").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$[0].userMessage").value("Usuário não encontrado"));
    }

    @Test
    void validatesRequiredFields() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nao-e-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].userMessage").exists());
    }

    @Test
    void rejectsFutureBirthDate() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUser("ana@example.com").replace("03/10/2000", "31/12/2999")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].userMessage").value("A data de nascimento deve estar no passado"));
    }

    @Test
    void allowsAngularCorsPreflight() throws Exception {
        mockMvc.perform(options("/api/users")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    @Test
    void requiresAuthenticationForProtectedEndpoints() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.userMessage").value("Usuário e/ou senha inválidos"));
    }

    @Test
    void rejectsIncorrectLoginCredentials() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUser("ana@example.com")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequest("ana@example.com", "senha-incorreta")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.userMessage").value("Usuário e/ou senha inválidos"));
    }

    @Test
    void adminCanListUsersAfterLogin() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUser("admin@example.com")))
                .andExpect(status().isCreated());
        User admin = userRepository.findByEmailIgnoreCase("admin@example.com").orElseThrow();
        admin.setPermissions(List.of(permissionRepository.findById(2L).orElseThrow()));
        userRepository.save(admin);

        String token = loginToken("admin@example.com", "senha-segura-123");

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("admin@example.com"));
    }

    private String loginToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequest(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("accessToken").asText();
    }

    private String loginRequest(String email, String password) {
        return """
                {"email":"%s","password":"%s"}
                """.formatted(email, password);
    }

    private String validUser(String email) {
        return """
                {
                  "name": "Ana da Silva",
                  "email": "%s",
                  "password": "senha-segura-123",
                  "birthDate": "03/10/2000",
                  "gender": "FEMININO",
                  "neighborhood": "Abernessia",
                  "profile": "MORADOR",
                  "displayName": ""
                }
                """.formatted(email);
    }
}
