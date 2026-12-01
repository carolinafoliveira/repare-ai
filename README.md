# Repara Aí

**Rede de Conserto e Reaproveitamento de Materiais ou Equipamentos em Campos do Jordão**

Proposta de projeto final da disciplina de Web 2, desenvolvida por **Carolina Francisca Claro Oliveira** (CJ: 3037932).

## Por que criar o Repara Aí?

Quem precisa ajustar uma roupa, recuperar um calçado ou consertar um móvel ou eletrodoméstico pode ter dificuldade para encontrar um profissional perto de casa. Essa dificuldade pode levar ao descarte de itens que ainda têm conserto.

O Repara Aí aproximará moradores de Campos do Jordão dos prestadores que oferecem esses serviços na cidade. A proposta busca prolongar a vida útil dos produtos, dar visibilidade aos profissionais locais e fortalecer a economia regional.

## Como a aplicação funcionará

1. O prestador fará login e cadastrará um serviço com título, categoria e descrição.
2. O morador fará login, pesquisará os serviços por categoria e bairro e selecionará a oferta desejada.
3. Ao solicitar o conserto, o morador descreverá o problema e poderá anexar uma foto do item.
4. O prestador poderá consultar a foto vinculada à solicitação para avaliar o conserto.

## Tecnologias previstas

A interface será desenvolvida em **Angular** e se comunicará com uma API em **Spring Boot**. A API usará o token **JWT** para identificar o prestador que cadastrar um serviço ou o morador que registrar uma solicitação.

O backend Spring Boot está em [`backend/`](./backend/README.md). Ele oferece cadastro de usuários, login JWT, controle de permissões, validação, migração MySQL com Flyway e senhas armazenadas com BCrypt. A API protege as consultas de usuários e não cria uma conta administrativa ou credenciais padrão.

A interface Angular oferece cadastro em `/users/new`, login JWT, sessão no navegador, proteção de rotas, painel inicial com os dados do usuário autenticado, navegação e páginas de acesso negado e 404. Para testar, cadastre pela própria tela um usuário chamado **Carolina Oliveira**, preencha os demais campos com dados válidos e escolha o e-mail e a senha usados depois no login. Não há usuário de teste criado automaticamente.

Os recursos de serviços e solicitações de conserto ainda estão previstos para etapas futuras.

## Entidades e relacionamentos

| Entidade | O que representa | Dados principais |
| --- | --- | --- |
| Usuário | Conta de acesso com perfil de morador ou prestador. | Nome, bairro, contato e perfil. O prestador também poderá informar um nome de divulgação. |
| Serviço de Conserto | Oferta cadastrada pelo prestador e exibida na pesquisa dos moradores. | Título, categoria, descrição e prestador responsável. |
| Solicitação de Conserto | Pedido de um morador para um serviço específico. | Descrição do problema, foto opcional, morador solicitante e serviço escolhido. |

Um prestador poderá cadastrar vários serviços, e cada serviço pertencerá a um único prestador. Um morador poderá abrir várias solicitações, e cada solicitação pertencerá ao morador que a criou.

Um mesmo serviço poderá receber várias solicitações. No código, cada `SolicitacaoConserto` terá uma referência a um único `ServicoConserto`, mapeada com a anotação `@ManyToOne`.

## Regra de negócio para serviços duplicados

Ao cadastrar ou atualizar um serviço, a API verificará se o mesmo prestador já possui **outro serviço com o mesmo título e a mesma categoria**. Na atualização, a comparação considerará apenas os demais serviços desse prestador.

Em caso de duplicidade, a API lançará a exceção `ServicoDuplicadoException` e retornará o status **HTTP 409 (Conflict)** com a mensagem:

> Você já cadastrou um serviço com este título nesta categoria.

## Tópico de pesquisa

O projeto investigará como receber uma imagem enviada pelo morador e vinculá-la à solicitação de conserto. A foto será opcional e complementará a descrição do problema, permitindo que o prestador veja o estado do item ao avaliar o pedido.
