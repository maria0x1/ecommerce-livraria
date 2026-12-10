# livraria

This project uses Quarkus, the Supersonic Subatomic Java Framework.

If you want to learn more about Quarkus, please visit its website: <https://quarkus.io/>.

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Packaging and running the application

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

## Error responses

API errors use the `application/problem+json` media type and follow RFC 9457. The response includes `type`, `title`, `status`, `detail`, and `instance`. Validation failures also include a `violations` array with the invalid `field` and its `message`, for example:

```json
{
  "type": "about:blank",
  "title": "Erro de validação",
  "status": 400,
  "detail": "Um ou mais campos da requisição são inválidos.",
  "instance": "/livros/digitais",
  "violations": [
    {
      "field": "inserir.dto.titulo",
      "message": "O campo titulo é obrigatório"
    }
  ]
}
```

Validation errors, malformed requests (`BadRequestException`), and missing resources (`NotFoundException`) are converted centrally by JAX-RS exception mappers. Missing book IDs in read, update, and delete operations are reported as `404 Not Found`.

## Administrative resources

The administrative endpoints are:

- `/editoras`
- `/categorias`
- `/usuarios-admin`
- `/livros/fisicos`
- `/livros/digitais`

Category, publisher, and book resources support administrative CRUD; `POST` returns 201 and `DELETE` returns 204. `/usuarios-admin` is retained for ADMIN-only reads; writes/deletes return 410 while Keycloak migration is pending. Physical and digital book request bodies require a non-empty `idsCategorias` array to match the UML cardinality; category IDs that do not exist are rejected with `404 Not Found`. When updating, the array replaces the book's existing category associations.

Administrator creation and updates accept a nested `perfilAcesso` object. `nivel` uses the enum names `ROOT`, `GERENTE`, or `OPERACIONAL` in JSON. Each enum also has a stable numeric ID and label for internal use; JPA persists the enum name rather than its ordinal or ID.

## Swagger and development configuration

In development, open Swagger UI at <http://localhost:8080/q/swagger-ui>; the OpenAPI document is at <http://localhost:8080/q/openapi>. Configure `DB_USERNAME`, `DB_PASSWORD`, and `DB_JDBC_URL` in the environment before starting Quarkus. Keycloak configuration is documented in the section above. No development administrator password or local login endpoint is provided; create and assign test identities in Keycloak.

The legacy `usuario_admin` records remain available for migration review. Its HTTP resource allows ADMIN-only reads; create, update, and delete return `410 Gone` so this API cannot create local admin credentials or remove records before migration is confirmed. Existing rows are not deleted by this change.
Publisher CNPJ values are normalized to uppercase alphanumeric characters, validated with check digits, and unique. This accepts both numeric CNPJs and the current alphanumeric format.

Book payload fields follow the UML names: `isbn`, `preco`, `dataPublicacao`, `pesoKg`, `quantidadeEstoque`, `tipoCapa`, `formatoArquivo`, `tamanhoMb`, and `licencaDrm`. This changes the previous JSON property names. Stock reduction and price discount are available at:

- `POST /livros/fisicos/{id}/baixas-estoque` with `{"quantidade": 1}`
- `POST /livros/fisicos/{id}/descontos` or `POST /livros/digitais/{id}/descontos` with `{"percentual": 10}`

Concrete shipping rates and secure temporary download links require a configured provider/storage and business rules; these are not fabricated by the API.

## Clientes, endereços, estados e cidades

A API expõe o perfil do cliente em `/clientes/me` e os endereços em `/clientes/me/enderecos`. As operações exigem a role `CLIENTE` e usam o `sub` do JWT validado para localizar o proprietário. Nenhuma rota aceita `clienteId` ou `keycloakId` enviados pelo cliente. O cliente deve primeiro se cadastrar no Keycloak e receber a role padrão `CLIENTE`; depois envia seu perfil à API. O cadastro local é transacional e repetição para o mesmo `sub` retorna o registro existente, permitindo retomar a conclusão do perfil se a resposta anterior se perder. Como a identidade nasce no fluxo externo do Keycloak, uma falha na gravação local deixa a conta em onboarding pendente: sem perfil, operações de cliente retornam `404` e nenhum dado de domínio fica acessível. A compensação automática é o reenvio idempotente do perfil após corrigir a causa; identidades com conflitos irrecuperáveis devem ser desativadas no Keycloak durante a revisão operacional.

CPF é validado e armazenado com 11 dígitos e unicidade no banco. Endereços sempre pertencem ao cliente resolvido do token. Estados e cidades são referências públicas somente de leitura.

## Keycloak e autorização

O serviço valida access tokens bearer com Quarkus OIDC. Configure no ambiente da API:

- `KEYCLOAK_URL`: URL base do servidor, sem `/realms/...`.
- `KEYCLOAK_REALM`: realm que emite os tokens.
- `KEYCLOAK_CLIENT_ID`: client identificador da API no realm.
- `KEYCLOAK_CLIENT_SECRET`: necessário somente para fluxos de cliente confidencial, como chamadas futuras à Admin API; a validação de JWT por JWKS não exige esse segredo.
- `DB_USERNAME`, `DB_PASSWORD` e opcionalmente `DB_JDBC_URL` para PostgreSQL.

No Keycloak, configure o client da API como resource server e crie as realm roles `ADMIN` e `CLIENTE`. Configure um audience mapper para incluir o `KEYCLOAK_CLIENT_ID` da API no claim `aud`, e garanta que as roles atribuídas sejam incluídas no access token em `realm_access.roles`. A API valida issuer, assinatura, expiração e audience. Configure `CLIENTE` como role padrão de novos usuários (ou atribua-a pelo fluxo de cadastro) e atribua `ADMIN` explicitamente aos administradores. O client usado pelo frontend deve usar Authorization Code Flow com PKCE e redirect URIs restritas aos domínios da aplicação. Não habilite password grant para o frontend.

Os endpoints de livros físicos/digitais, categorias/editoras administrativas e `/usuarios-admin` exigem `ADMIN`. A busca geral do catálogo e os GETs de estados/cidades são públicos. As rotas `/clientes/me` e `/clientes/me/enderecos` exigem `CLIENTE`. Rotas JAX-RS sem anotação de acesso são negadas por padrão.

A tabela e entidade legadas `usuario_admin` são mantidas nesta etapa para permitir migração assistida; ainda não se deve removê-las. As contas administrativas precisam ser recriadas/testadas no Keycloak e receber `ADMIN` antes de uma migração/remoção futura. Login, sessão, recuperação e alteração de senha ficam exclusivamente nos fluxos do Keycloak; a API não emite tokens nem implementa esses fluxos.
## Database and migrations

`src/main/resources/import.sql` contains local demonstration data, including the development-only ROOT account. Keep real production credentials out of this file and out of source-controlled configuration. Set `DB_USERNAME`, `DB_PASSWORD`, and optionally `DB_JDBC_URL` through the deployment environment. For Swagger testing, point `DB_JDBC_URL` to a disposable development database before starting the app because `%dev` recreates its schema.

The `%prod` profile applies versioned Flyway migrations and validates the Hibernate schema. Existing non-empty databases are baselined at migration version 1 before the UML alignment migration is applied. Review backups and resolve duplicate CNPJs, null CNPJs, and books without a publisher before rollout; the migration adds a unique CNPJ index and requires each book to reference an editor. Books that have no existing category are linked to an inactive `Sem categoria` migration category. The migration adds ISBN, price, and publication date as nullable for pre-existing books because reliable values cannot be inferred; new API writes validate these fields.

SQL statement and bind-parameter logging are disabled to avoid writing personal data, tokens, or password hashes to logs.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/livraria-1.0.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## Related Guides

- REST ([guide](https://quarkus.io/guides/rest)): Build RESTful web services and APIs using Jakarta REST (formerly JAX-RS)
- SmallRye OpenAPI ([guide](https://quarkus.io/guides/openapi-swaggerui)): Generate OpenAPI schemas and serve Swagger UI for REST API documentation
- REST Jackson ([guide](https://quarkus.io/guides/rest#json-serialisation)): Jackson serialization support for Quarkus REST. This extension is not compatible with the quarkus-resteasy extension, or any of the extensions that depend on it
- Hibernate ORM with Panache ([guide](https://quarkus.io/guides/hibernate-orm-panache)): Simplified JPA/Hibernate data access layer with active record and repository patterns
- JDBC Driver - PostgreSQL ([guide](https://quarkus.io/guides/datasource)): Connect to the PostgreSQL database via JDBC

## Provided Code

### Hibernate ORM

Create your first JPA entity

[Related guide section...](https://quarkus.io/guides/hibernate-orm)


[Related Hibernate with Panache section...](https://quarkus.io/guides/hibernate-orm-panache)


### REST

Easily start your REST Web Services

[Related guide section...](https://quarkus.io/guides/getting-started-reactive#reactive-jax-rs-resources)
