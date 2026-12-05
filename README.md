# Repara Aí

**Rede de Conserto e Reaproveitamento de Materiais ou Equipamentos em Campos do Jordão**

Proposta de projeto final da disciplina de Web 2, desenvolvida por **Carolina Francisca Claro Oliveira** (CJ: 3037932).

## Por que criar o Repara Aí?

Quem precisa ajustar uma roupa, recuperar um calçado ou consertar um móvel ou eletrodoméstico pode ter dificuldade para encontrar um profissional perto de casa. Essa dificuldade pode levar ao descarte de itens que ainda têm conserto.

O Repara Aí aproximará moradores de Campos do Jordão dos prestadores que oferecem esses serviços na cidade. A proposta busca prolongar a vida útil dos produtos, dar visibilidade aos profissionais locais e fortalecer a economia regional.

## Como a aplicação funcionará

1. O morador fará login e abrirá uma solicitação com o nome do item, a categoria e a descrição do problema.
2. O morador poderá consultar, editar e excluir suas próprias solicitações.
3. Em uma etapa posterior, o morador poderá anexar uma foto do item para ajudar na avaliação do conserto.

## Tecnologias previstas

A interface será desenvolvida em **Angular** e se comunicará com uma API em **Spring Boot**. A API usa o token **JWT** para identificar o morador que registra uma solicitação.

O backend Spring Boot está em [`backend/`](./backend/README.md). Ele oferece cadastro de usuários, login JWT, controle de permissões, validação, migração MySQL com Flyway e senhas armazenadas com BCrypt. A API protege as consultas de usuários e não cria uma conta administrativa ou credenciais padrão.

A interface Angular oferece cadastro em `/users/new`, login JWT, sessão no navegador, proteção de rotas, painel inicial com os dados do usuário autenticado, navegação e páginas de acesso negado e 404. Para testar, cadastre pela própria tela um usuário chamado **Carolina Oliveira**, preencha os demais campos com dados válidos e escolha o e-mail e a senha usados depois no login. Não há usuário de teste criado automaticamente.

A API permite que moradores cadastrem e gerenciem as próprias solicitações de conserto.

## Entidades e relacionamentos

| Entidade | O que representa | Dados principais |
| --- | --- | --- |
| Usuário | Conta de acesso com perfil de morador ou prestador. | Nome, bairro, contato e perfil. O prestador também poderá informar um nome de divulgação. |
| Solicitação de Conserto | Pedido de um morador para consertar um item. | Nome do item, categoria, descrição do problema, data e morador solicitante. |

Um morador pode abrir várias solicitações. Cada `RepairRequest` pertence a um único usuário, em um relacionamento `@ManyToOne`.

## Tópico de pesquisa

O projeto investigará como receber uma imagem enviada pelo morador e vinculá-la à solicitação de conserto. A foto será opcional e complementará a descrição do problema, permitindo que o prestador veja o estado do item ao avaliar o pedido.
