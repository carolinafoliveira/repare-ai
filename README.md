# Repara Aí

**Rede de Conserto e Reaproveitamento de Materiais ou Equipamentos em Campos do Jordão**

Proposta de projeto final da disciplina de Web 2, desenvolvida por **Carolina Francisca Claro Oliveira** (CJ: 3037932).

## Por que criar o Repara Aí?

Quem precisa ajustar uma roupa, recuperar um calçado ou consertar um móvel ou eletrodoméstico pode ter dificuldade para encontrar um profissional perto de casa. Essa dificuldade pode levar ao descarte de itens que ainda têm conserto.

O Repara Aí aproximará moradores de Campos do Jordão dos prestadores que oferecem esses serviços na cidade. A proposta busca prolongar a vida útil dos produtos, dar visibilidade aos profissionais locais e fortalecer a economia regional.

## Como a aplicação funciona

1. O morador faz login e abre uma solicitação com o nome do item, a categoria e a descrição do problema. Também pode anexar fotos para complementar a descrição.
2. Em **Minhas solicitações**, o morador consulta os próprios pedidos, filtra por categoria e período e visualiza as fotos anexadas.
3. A API oferece operações de edição e exclusão. As telas correspondentes ficam para WEB3.

## Tecnologias

A interface usa **Angular** com **Bootstrap 5** e se comunica com uma API em **Spring Boot**. A API usa o token **JWT** para identificar o morador autenticado.

O backend Spring Boot está em [`backend/`](./backend/README.md). Ele oferece cadastro de usuários, login JWT, controle de permissões, validação, migração MySQL com Flyway e senhas armazenadas com BCrypt. A API protege as consultas de usuários e não cria uma conta administrativa ou credenciais padrão.

A interface Angular oferece cadastro em `/users/new`, login JWT, sessão no navegador, proteção de rotas, painel inicial com os dados do usuário autenticado, navegação e páginas de acesso negado e 404. Para testar, cadastre pela própria tela um usuário chamado **Carolina Oliveira**, preencha os demais campos com dados válidos e escolha o e-mail e a senha usados depois no login. Não há usuário de teste criado automaticamente.

A API permite que moradores cadastrem e gerenciem as próprias solicitações de conserto.

## Estrutura e execução local

- [`backend/`](./backend/README.md) contém a API Spring Boot e as migrações do banco.
- [`frontend/`](./frontend/) contém a aplicação Angular, os estilos e as imagens.

Configure e inicie a API seguindo o README do backend. Em outro terminal, a partir da raiz do repositório, inicie o Angular:

```powershell
cd frontend
npm ci
npm start
```

A interface abre em `http://localhost:4200` e usa a API em `http://localhost:8080`. Execute `npm run build` e `npm test` dentro de `frontend/`.

## Entidades e relacionamentos

| Entidade | O que representa | Dados principais |
| --- | --- | --- |
| Usuário | Conta de acesso com perfil de morador ou prestador. | Nome, bairro, contato e perfil. O prestador também poderá informar um nome de divulgação. |
| Solicitação de Conserto | Pedido de um morador para consertar um item. | Nome do item, categoria, descrição do problema, data e morador solicitante. |

Um morador pode abrir várias solicitações. Cada `RepairRequest` pertence a um único usuário, em um relacionamento `@ManyToOne`.

## Tópico de pesquisa — Upload de arquivos

Em **Nova solicitação**, o morador pode anexar até cinco fotos opcionais nos formatos JPEG, PNG ou WebP, com até 2 MB por arquivo.

- Sem fotos, o Angular envia os dados da solicitação em JSON. Com fotos, usa `FormData` para enviar uma requisição `multipart/form-data` para `POST /api/repair-requests`, com os dados em uma parte JSON e os arquivos em partes separadas.
- O Spring Boot valida os anexos e guarda os bytes, o tipo e a posição de cada imagem na tabela `repair_request_photos` do MySQL, vinculada à solicitação.
- Em **Minhas solicitações**, o botão **Ver fotos** consulta `GET /api/repair-requests/{id}/photos` e exibe as imagens do pedido. A API restringe a consulta ao morador que criou a solicitação.

Para demonstrar, entre como morador, cadastre uma solicitação com uma foto e abra **Ver fotos** na lista. Para mostrar a validação de tamanho, selecione um arquivo com mais de 2 MB e confira a mensagem do formulário.
