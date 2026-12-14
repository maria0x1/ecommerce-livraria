# E-commerce de Livraria

API REST de e-commerce de livros, desenvolvida com Java 25, Quarkus 3, Hibernate ORM com Panache, PostgreSQL e Flyway.

## Requisitos

- JDK 25.
- Docker Desktop com Docker Compose.
- Git.

## Preparar o ambiente local

Clone o repositório e selecione a branch de estabilização:

```powershell
git fetch origin
git switch --track origin/estabilizacao-jwt
```

Suba o PostgreSQL e o Mailpit:

```powershell
docker compose up -d
docker compose ps
```

Os serviços devem aparecer como saudáveis:

| Serviço | Endereço | Finalidade |
|---|---|---|
| PostgreSQL | `localhost:5433` | Banco `livraria_dev` |
| Mailpit | `http://localhost:8025` | Caixa de entrada para recuperação de senha |
| SMTP Mailpit | `localhost:1025` | Envio local de e-mails |

O banco local é isolado do PostgreSQL que possa estar instalado no computador na porta 5432. Não altere a porta do serviço Docker para 5432.

### Chaves JWT de desenvolvimento

A chave privada não é versionada. O arquivo `src/main/resources/privateKey.pem` deve existir localmente e corresponder à chave pública `src/main/resources/publicKey.pem`.

Se a chave privada local ainda não existir, gere um novo par com OpenSSL:

```powershell
openssl genpkey -algorithm RSA -out src/main/resources/privateKey.pem -pkeyopt rsa_keygen_bits:2048
openssl pkey -in src/main/resources/privateKey.pem -pubout -out src/main/resources/publicKey.pem
```

Nesse caso, a chave pública gerada substituirá a cópia local do repositório. Não versione a chave privada nem a utilize em produção. Para produção, forneça os caminhos das chaves por `JWT_PRIVATE_KEY_PATH` e `JWT_PUBLIC_KEY_PATH`.

## Executar a API

No Windows:

```powershell
.\mvnw.cmd quarkus:dev
```

A API utiliza a porta 8081:

- Swagger UI: http://localhost:8081/q/swagger-ui
- OpenAPI: http://localhost:8081/q/openapi

O Flyway executa as migrations na inicialização. O arquivo `import.sql` carrega dados de demonstração somente no perfil de desenvolvimento.

## Autenticação local com JWT

A autenticação é implementada localmente pela própria API. Não é necessário servidor de identidade externo.

### Conta administrativa de demonstração

No perfil de desenvolvimento, o banco recebe uma conta administrativa:

- E-mail: `admin@livraria.local`
- Senha: `Admin@12345`

Essa credencial existe somente para demonstração local. Não a utilize em produção.

### Login

`POST /auth/login`

```json
{
  "email": "admin@livraria.local",
  "senha": "Admin@12345"
}
```

A resposta contém `accessToken`, `tokenType`, `expiresIn`, `usuarioId` e `papel`. O token é assinado com RSA, tem validade de 30 minutos e carrega o ID do usuário no claim `sub` e o papel no claim `groups`.

Para acessar uma rota protegida, envie:

```
Authorization: Bearer SEU_TOKEN
```

Os papéis disponíveis são `ADMIN` e `CLIENTE`. O cadastro público sempre cria contas com papel `CLIENTE`; não é possível solicitar papel administrativo pelo corpo da requisição.

### Cadastro de clientes

- `POST /cadastro/clientes/simples`: cria conta e perfil básico, com CPF opcional.
- `POST /cadastro/clientes/completo`: cria conta, perfil comercial e endereços informados.

O cadastro cria a conta local e o perfil do cliente na mesma transação. Senhas são armazenadas somente como hash PBKDF2.

### Conta e recuperação de senha

- `GET /clientes/me`: consulta o próprio perfil.
- `PUT /clientes/me`: atualiza o próprio perfil.
- `PUT /clientes/me/senha`: altera a senha autenticada, exigindo a senha atual.
- `DELETE /clientes/me`: desativa a própria conta.
- `POST /cadastro/clientes/recuperar-senha`: solicita recuperação sem revelar se o e-mail existe.
- `POST /cadastro/clientes/redefinir-senha`: redefine a senha com token temporário de uso único.

O token de recuperação é armazenado somente como hash e expira em 20 minutos. Em desenvolvimento, as mensagens são enviadas ao Mailpit. Consulte http://localhost:8025 para visualizar o e-mail e copiar o token.

### Autorização e titularidade

As rotas administrativas exigem `ADMIN`; as rotas de perfil, endereços, lista de desejos e compras exigem `CLIENTE`. As operações de cliente identificam o titular pelo `sub` do JWT validado. A API não confia em IDs de cliente enviados pelo consumidor para selecionar o proprietário.

## Catálogo, endereços e compras

Recursos administrativos:

- `/editoras`
- `/categorias`
- `/livros/fisicos`
- `/livros/digitais`

Os recursos de catálogo oferecem operações de administração e consultas públicas conforme as regras de autorização. O catálogo de consumo utiliza DTOs de resumo e detalhe, sem expor diretamente entidades JPA.

Recursos de cliente:

- `/clientes/me/enderecos`: CRUD de endereços do titular autenticado.
- `/lista-desejos`: consulta, inclusão, remoção e limpeza da lista do titular.
- `/pedidos/checkout`: criação de pedido com valores calculados pelo backend.
- `/pedidos/me`: histórico de compras do titular.
- `/pedidos/me/{id}`: detalhe de uma compra do titular.

O checkout aceita pagamento simulado. Livros físicos exigem endereço de entrega e reserva de estoque; pedidos somente digitais não exigem endereço.

## Banco de dados e migrações

As migrations `V1` a `V5` representam a estrutura anterior de catálogo, clientes, lista de desejos, pedidos, estoque e pagamentos. A migration `V6` introduz a entidade local `usuario` e vincula novos perfis de cliente por `id_usuario`.

Registros antigos de clientes são preservados, mas não recebem contas locais automaticamente: não existem credenciais locais verificáveis para realizar essa associação com segurança. O banco de desenvolvimento Docker começa vazio e recebe o esquema completo pelas migrations.

As tabelas antigas `usuario_admin` e `perfil_acesso` são mantidas para preservar dados legados. O endpoint `/usuarios-admin` permanece somente para leitura desses registros antigos; o login administrativo atual utiliza a tabela `usuario`.

## Configuração de produção

Em produção, configure externamente:

- `DB_USERNAME`, `DB_PASSWORD` e `DB_JDBC_URL`.
- `JWT_PRIVATE_KEY_PATH` e `JWT_PUBLIC_KEY_PATH`.
- `SMTP_HOST`, `SMTP_PORT`, `SMTP_FROM`, `SMTP_USERNAME` e `SMTP_PASSWORD`.

Não utilize as chaves, credenciais ou dados de demonstração do perfil local em produção.
