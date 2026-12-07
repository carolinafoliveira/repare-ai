// Exercita os endpoints com o Spring e o banco de teste. As transações revertem os dados de cada cenário.
package br.edu.ifspcjo.repareai.api;

import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifspcjo.repareai.repository.UserRepository;
import br.edu.ifspcjo.repareai.repository.PermissionRepository;
import br.edu.ifspcjo.repareai.domain.model.User;

@SpringBootTest(properties = {
        "app.security.jwt-secret-base64=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
})
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
@SuppressWarnings("null")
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

    // Confere o cadastro, o perfil devolvido e o armazenamento da senha em hash, além das permissões de consulta.
    @Test
    void registersAndReturnsUserWithoutPassword() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(validUser("ana@example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("ana@example.com"))
                .andExpect(jsonPath("$.profile").value("MORADOR"))
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath())
                .andReturn();

        String id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();

        String token = loginToken("ana@example.com", "senha-segura-123");

        mockMvc.perform(get("/api/users/{id}", id).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@example.com"))
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath());

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.userMessage")
                        .value("Você não tem permissão para executar esta ação"));

        String storedPassword = userRepository.findByEmailIgnoreCase("ana@example.com").orElseThrow().getPasswordHash();
        assertNotEquals("senha-segura-123", storedPassword);
        assertTrue(passwordEncoder.matches("senha-segura-123", storedPassword));
    }

    // Repete o mesmo e-mail com letras maiúsculas para verificar que a duplicidade independe da caixa.
    @Test
    void rejectsDuplicateEmailWithoutReturningPassword() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(validUser("ana@example.com")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(validUser("ANA@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$[0].userMessage").value("E-mail já cadastrado"));
    }

    // Consulta um ID inexistente com token válido e espera 404.
    @Test
    void returnsNotFoundForUnknownUser() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(validUser("ana@example.com")))
                .andExpect(status().isCreated());
        String token = loginToken("ana@example.com", "senha-segura-123");

        mockMvc.perform(get("/api/users/999").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$[0].userMessage").value("Usuário não encontrado"));
    }

    // Envia cadastro incompleto para verificar o retorno de validação dos campos.
    @Test
    void validatesRequiredFields() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content("{\"email\":\"nao-e-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].userMessage").exists());
    }

    // Usa uma data futura e espera rejeição do cadastro.
    @Test
    void rejectsFutureBirthDate() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(validUser("ana@example.com", "31/12/2999")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].userMessage").value("A data de nascimento deve estar no passado"));
    }

    // Simula a requisição OPTIONS que o navegador envia antes de uma chamada entre origens.
    @Test
    void allowsAngularCorsPreflight() throws Exception {
        mockMvc.perform(options("/api/users")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    // Confirma que um endpoint protegido rejeita uma chamada sem token.
    @Test
    void requiresAuthenticationForProtectedEndpoints() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.userMessage").value("Usuário e/ou senha inválidos"));
    }

    // Tenta entrar com credenciais incorretas e espera 401.
    @Test
    void rejectsIncorrectLoginCredentials() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(validUser("ana@example.com")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(loginRequest("ana@example.com", "senha-incorreta")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.userMessage").value("Usuário e/ou senha inválidos"));
    }

    // Concede a permissão de administrador à conta de teste e verifica a listagem.
    @Test
    void adminCanListUsersAfterLogin() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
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

    // Faz login pelo endpoint e extrai o token para simular chamadas autenticadas.
    private String loginToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(loginRequest(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("accessToken").asText();
    }

    // Cria pedidos de moradores distintos e exercita filtro e operações restritas ao dono.
    @Test
    void managesAndFiltersOnlyTheAuthenticatedResidentsRequests() throws Exception {
        String owner = registerResident("morador-a@example.com");
        String other = registerResident("morador-b@example.com");
        String body = """
                {"itemName":"Jaqueta com zíper quebrado","category":"ROUPAS","description":"Conserto de jaquetas"}
                """;
        MvcResult created = mockMvc.perform(post("/api/repair-requests").header("Authorization", owner)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.requester.name").value("Ana da Silva"))
                .andExpect(jsonPath("$.requester.passwordHash").doesNotHaveJsonPath())
                .andReturn();
        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();
        String path = "/api/repair-requests/{id}";

        mockMvc.perform(get("/api/repair-requests").header("Authorization", owner).param("category", "ROUPAS"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id));
        mockMvc.perform(get("/api/repair-requests").header("Authorization", owner).param("category", "MOVEIS"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/api/repair-requests").header("Authorization", owner).param("category", "INVALIDA"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$[0].userMessage").value("Categoria com valor inválido"));
        mockMvc.perform(get("/api/repair-requests").header("Authorization", other))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get(path, id).header("Authorization", other)).andExpect(status().isNotFound());
        mockMvc.perform(put(path, id).header("Authorization", other)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete(path, id).header("Authorization", other)).andExpect(status().isNotFound());
        mockMvc.perform(put(path, id).header("Authorization", owner)
                        .contentType(MediaType.APPLICATION_JSON).content(body.replace("jaquetas", "mochilas")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Conserto de mochilas"));
        mockMvc.perform(delete(path, id).header("Authorization", owner)).andExpect(status().isNoContent());
        mockMvc.perform(delete(path, id).header("Authorization", owner)).andExpect(status().isNotFound());
    }

    // Verifica que o perfil de prestador não consegue cadastrar pedidos.
    @Test
    void rejectsRepairRequestFromProviderAccount() throws Exception {
        String email = "prestador@example.com";
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content(validUser(email).replace("MORADOR", "PRESTADOR")))
                .andExpect(status().isCreated());
        String token = "Bearer " + loginToken(email, "senha-segura-123");
        mockMvc.perform(post("/api/repair-requests").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"itemName":"Geladeira","category":"ELETRODOMESTICOS","description":"Não gela"}
                                """))
                .andExpect(status().isForbidden());
    }

    // Cria um morador de teste e devolve seu token.
    private String registerResident(String email) throws Exception {
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(validUser(email)))
                .andExpect(status().isCreated());
        return "Bearer " + loginToken(email, "senha-segura-123");
    }
    private @NonNull String loginRequest(String email, String password) {
        return requireNonNull("""
                {"email":"%s","password":"%s"}
                """.formatted(email, password));
    }

    private @NonNull String validUser(String email) {
        return validUser(email, "03/10/2000");
    }

    private @NonNull String validUser(String email, String birthDate) {
        return requireNonNull("""
                {
                  "name": "Ana da Silva",
                  "email": "%s",
                  "password": "senha-segura-123",
                  "birthDate": "%s",
                  "gender": "FEMININO",
                  "neighborhood": "Abernessia",
                  "profile": "MORADOR",
                  "displayName": ""
                }
                """.formatted(email, birthDate));
    }
}
