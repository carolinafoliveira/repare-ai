# API do Repare Aí

API REST Spring Boot para cadastro e consulta de usuários. O pacote Java da aplicação é `br.edu.ifspcjo.repareai`; os nomes e as rotas do exemplo iFitness foram adaptados ao Repare Aí.

## Requisitos

- JDK 21
- Maven 3.9+
- MySQL 8+

## Configuração local

Crie o banco local automaticamente com Flyway e configure as credenciais do MySQL por variáveis de ambiente:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/repareai?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = ""
.\mvnw.cmd spring-boot:run
```

O servidor inicia em `http://localhost:8080`. Para outra origem do Angular, configure `CORS_ALLOWED_ORIGIN` (padrão: `http://localhost:4200`).

## Endpoints implementados

- `POST /api/users` — cadastra usuário e responde `201 Created`.
- `GET /api/users` — lista usuários.
- `GET /api/users/{id}` — consulta usuário; responde `404` se não existir.

O cadastro exige nome, e-mail, senha, data de nascimento (`dd/MM/yyyy`), gênero, bairro e perfil (`MORADOR` ou `PRESTADOR`). O nome público do prestador é opcional. E-mail duplicado responde `409 Conflict`; validações inválidas respondem `400 Bad Request`.

Senhas são armazenadas com BCrypt e nunca incluídas nas respostas. O endpoint ainda não implementa login nem autenticação JWT; por isso, os endpoints de consulta permanecem públicos nesta etapa de desenvolvimento.

## Migrações e testes

O Flyway cria a tabela `users` ao iniciar a aplicação. Os testes de integração usam H2 em memória:

```powershell
.\mvnw.cmd test
```
