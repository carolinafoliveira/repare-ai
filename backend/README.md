# API do Repare Aí

API REST Spring Boot para cadastro e autenticação de usuários e gerenciamento de solicitações de conserto.

## Requisitos

- JDK 25 (LTS)
- Maven 3.9+
- MySQL 8+

## Configuração local

Crie o banco local automaticamente com Flyway e configure as credenciais do MySQL por variáveis de ambiente:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/repareai?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = ""
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$jwtBytes = New-Object byte[] 32
$rng.GetBytes($jwtBytes)
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String($jwtBytes)
.\mvnw.cmd spring-boot:run
```

O servidor inicia em `http://localhost:8080`. O segredo JWT precisa ser configurado em `JWT_SECRET_BASE64`; ele deve permanecer fora do repositório e ser mantido estável entre reinicializações para que tokens emitidos continuem válidos. Para outra origem do Angular, configure `CORS_ALLOWED_ORIGIN` (padrão: `http://localhost:4200`).

## Endpoints implementados

- `POST /api/users` — público; cadastra usuário e responde `201 Created`.
- `POST /api/auth/login` — público; recebe `{"email":"...","password":"..."}` e retorna `accessToken`, `tokenType`, `expiresIn` e dados básicos do usuário.
- `GET /api/users` — exige token com `ROLE_ADMIN`.
- `GET /api/users/{id}` — exige token com `ROLE_USER`; responde `404` se o usuário não existir.

O cadastro exige nome, e-mail, senha, data de nascimento (`dd/MM/yyyy`), gênero, bairro e perfil (`MORADOR` ou `PRESTADOR`). O nome público do prestador é opcional. E-mail duplicado responde `409 Conflict`; validações inválidas respondem `400 Bad Request`.

Envie o token retornado pelo login nas rotas protegidas usando o cabeçalho `Authorization: Bearer <accessToken>`. O token é assinado com HS256, tem validade de uma hora e valida o emissor `repare-ai-api`. Credenciais inválidas ou token ausente/inválido resultam em `401 Unauthorized`; usuário autenticado sem a permissão necessária recebe `403 Forbidden`.

Senhas são armazenadas com BCrypt e nunca incluídas nas respostas. O cadastro atribui `ROLE_USER`; os perfis de negócio (`MORADOR` e `PRESTADOR`) são separados das permissões técnicas (`ROLE_USER` e `ROLE_ADMIN`). Nenhuma conta administrativa nem senha padrão é criada automaticamente.

Para conceder `ROLE_ADMIN` a uma conta já cadastrada, execute no banco somente após confirmar o e-mail da conta que deve receber a permissão:

```sql
INSERT INTO user_permissions (user_id, permission_id)
SELECT u.id, p.id
FROM users u
CROSS JOIN permissions p
WHERE u.email = 'email-confirmado@exemplo.com'
  AND p.description = 'ROLE_ADMIN'
  AND NOT EXISTS (
    SELECT 1
    FROM user_permissions up
    WHERE up.user_id = u.id AND up.permission_id = p.id
  );
```

## Solicitações de conserto

A migração V4 cria a tabela `repair_requests`, com uma chave estrangeira para o morador em `users`. Moradores novos e já cadastrados recebem as permissões de solicitação. A V3 fica no histórico do Flyway e os dados de ofertas existentes são preservados. Quem já está autenticado precisa entrar novamente para que o JWT inclua as novas permissões.

| Requisição | Resultado |
| --- | --- |
| `GET /api/repair-requests` | Lista as próprias solicitações, das mais recentes às mais antigas. Aceita `category`, `initialDate` e `finalDate`. As datas no filtro usam `yyyy-MM-dd` e são inclusivas. |
| `GET /api/repair-requests/{id}` | Retorna uma solicitação do morador autenticado. |
| `POST /api/repair-requests` | Cria a solicitação e responde `201 Created`. |
| `PUT /api/repair-requests/{id}` | Atualiza nome do item, categoria e descrição e responde `200 OK`. |
| `DELETE /api/repair-requests/{id}` | Exclui a solicitação e responde `204 No Content`. |

Para testar, faça login como `MORADOR` e use o JWT como Bearer token. O solicitante vem do token, e a data de cadastro é definida pela API. Use este corpo no POST ou PUT:

```json
{
  "itemName": "Máquina de lavar",
  "category": "ELETRODOMESTICOS",
  "description": "A máquina liga, mas o tambor não gira"
}
```

Categorias aceitas: `ROUPAS`, `CALCADOS`, `MOVEIS`, `ELETRODOMESTICOS`, `ELETRONICOS` e `OUTROS`. Uma solicitação inexistente ou de outro morador retorna `404`. O cadastro recebe um corpo JSON.

## Migrações e testes

As migrações numeradas registram a evolução do banco. O Flyway confere o checksum dos scripts já aplicados, por isso a explicação dos blocos fica aqui, ao lado do histórico.

- **V1 — Usuários.** O MySQL gera o ID e a restrição de unicidade impede dois registros com o mesmo e-mail. A senha fica na coluna `password_hash`, e `active` começa como verdadeiro. O nome de divulgação é opcional.
- **V2 — Permissões.** A tabela `permissions` guarda os códigos de autorização. As chaves estrangeiras em `user_permissions` relacionam contas e permissões, e a chave composta impede repetir o mesmo par. Os comandos de inserção criam as permissões básicas e concedem `ROLE_USER` às contas existentes.
- **V3 — Ofertas.** A tabela histórica `repair_services` vincula cada oferta a um prestador. A restrição de unicidade impede o mesmo título na mesma categoria para esse prestador, e o índice ajuda nas consultas por prestador e data. As permissões de oferta são associadas aos prestadores existentes na época da migração.
- **V4 — Solicitações.** Cada pedido tem nome, categoria, descrição, data e uma chave estrangeira para o morador. O índice combina morador e data para apoiar a consulta dos próprios pedidos. As três permissões de solicitação são registradas e atribuídas aos moradores existentes.
- **V5 — Fotos.** A tabela guarda o tipo de mídia e os bytes de cada imagem. A chave composta combina a solicitação e a posição da foto para identificar cada anexo. A chave estrangeira com `ON DELETE CASCADE` remove os anexos quando a solicitação é excluída.

O Flyway cria as tabelas `users`, `permissions`, `user_permissions`, `repair_services` (histórico da V3) e `repair_requests` ao iniciar a aplicação. Os testes de integração usam MySQL 8 no banco dedicado `repareai_test` e executam as mesmas migrações Flyway da aplicação. Os dados inseridos por cada teste são revertidos ao final da transação. Reserve esse banco para a suíte.

Na pasta `backend`, configure as credenciais do MySQL de teste e execute:

```powershell
$env:TEST_DB_USERNAME = "seu_usuario_mysql"
$env:TEST_DB_PASSWORD = "sua_senha_mysql"
.\mvnw.cmd test
```

O endereço padrão é `localhost:3306`. Use `TEST_DB_HOST` e `TEST_DB_PORT` para alterá-lo. Se o usuário de teste não puder criar bancos, crie previamente o banco `repareai_test` e conceda a ele as permissões para executar as migrações e os testes nesse banco.
