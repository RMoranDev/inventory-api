# Inventory API

API REST desenvolvida em Java com Spring Boot para controle de estoque. A aplicação centraliza o cadastro de usuários, categorias e produtos, com autenticação via JWT, controle de acesso por perfil e regras de integridade para estoque e cadastros.

## Tecnologias utilizadas

- **Java 21**
- **Spring Boot 4.1.1**
- **Spring Web MVC**
- **Spring Data JPA / Hibernate**
- **Spring Security** e **BCrypt** (`spring-security-crypto`)
- **JWT** (`jjwt` 0.12.6)
- **Bean Validation** (`spring-boot-starter-validation`)
- **Flyway** (`spring-boot-starter-flyway` e `flyway-mysql`)
- **MySQL** (`mysql-connector-j`)
- **Lombok**
- **Maven Wrapper** (Maven 3.9.16)
- **JUnit 5 / Spring Boot Test**

> O projeto também declara H2 nas dependências (`pom.xml`), mas a configuração padrão utiliza MySQL.

## Funcionalidades

- **Autenticação e autorização**
  - Login via `POST /auth/login` com emissão de token JWT (`Bearer`) e sessão stateless.
  - Perfis de acesso (`ADMIN`, `MANAGER`, `OPERATOR`), com `OPERATOR` como padrão ao criar novos usuários.
  - Restrição de rotas: `/auth/**` público, `/users/**` exclusivo para `ADMIN` e demais rotas exigindo autenticação.
  - Senhas armazenadas com hash BCrypt.
  - Criação automática de usuário administrador inicial na inicialização (`AdminSeed`), caso a senha esteja configurada e o e-mail ainda não exista.
  - CORS configurado para `http://localhost:3000`.
- **Usuários (`/users`)**
  - Cadastro, listagem, consulta por ID, atualização parcial, ativação e desativação.
  - Impedimento de e-mails duplicados e bloqueio de autenticação para usuários inativos.
- **Categorias (`/categories`)**
  - Cadastro, listagem, consulta por ID, atualização parcial e exclusão.
  - Impedimento de nomes duplicados (case-insensitive) e bloqueio de exclusão de categorias vinculadas a produtos.
- **Produtos (`/products`)**
  - Cadastro, listagem, consulta por ID e atualização parcial.
  - Impedimento de SKUs duplicados, associação obrigatória a uma categoria existente, definição de estoque mínimo (`minQuantity`) e controle de concorrência otimista (`@Version`).
- **Movimentações de estoque (camada de serviço)**
  - `InventoryTransactionService` implementa o registro de entradas (`ENTRADA`) e saídas (`SAIDA`), impedindo saída superior ao saldo disponível, além da consulta de histórico por produto ordenado por data. Esse recurso ainda não possui controller REST.
- **Versionamento de banco de dados**
  - Migrations Flyway (`V1__create_initial_schema.sql` e `V2__add_role_to_users.sql`) com validação do schema pelo Hibernate (`ddl-auto=validate`).

### Endpoints REST

| Método | Rota | Acesso | Descrição |
| --- | --- | --- | --- |
| `POST` | `/auth/login` | Público | Autentica o usuário e retorna o token JWT |
| `POST` | `/users` | `ADMIN` | Cadastra um usuário |
| `GET` | `/users` | `ADMIN` | Lista todos os usuários |
| `GET` | `/users/{id}` | `ADMIN` | Busca um usuário por ID |
| `PATCH` | `/users/{id}` | `ADMIN` | Atualiza dados de um usuário |
| `PATCH` | `/users/{id}/activate` | `ADMIN` | Ativa um usuário |
| `PATCH` | `/users/{id}/deactivate` | `ADMIN` | Desativa um usuário |
| `POST` | `/categories` | Autenticado | Cadastra uma categoria |
| `GET` | `/categories` | Autenticado | Lista todas as categorias |
| `GET` | `/categories/{id}` | Autenticado | Busca uma categoria por ID |
| `PATCH` | `/categories/{id}` | Autenticado | Atualiza uma categoria |
| `DELETE` | `/categories/{id}` | Autenticado | Exclui uma categoria sem produtos vinculados |
| `POST` | `/products` | Autenticado | Cadastra um produto |
| `GET` | `/products` | Autenticado | Lista todos os produtos |
| `GET` | `/products/{id}` | Autenticado | Busca um produto por ID |
| `PATCH` | `/products/{id}` | Autenticado | Atualiza um produto |

## Arquitetura e estrutura do projeto

A aplicação segue arquitetura em camadas tradicional do Spring Boot:

```text
src/main
├── java/com/inventory/api
│   ├── config          # Configurações de segurança (CORS, filtros, roles) e PasswordEncoder
│   ├── controller      # Endpoints REST (Auth, Category, Product, User)
│   ├── model
│   │   ├── dto
│   │   │   ├── request   # DTOs de entrada com anotações de validação
│   │   │   └── response  # DTOs de saída da API
│   │   ├── entities      # Entidades JPA (Category, InventoryTransaction, Product, User)
│   │   └── enums         # Enums de domínio (Role, TransactionType)
│   ├── repository      # Interfaces Spring Data JPA
│   ├── security        # Geração/validação de JWT, filtro de autenticação e AdminSeed
│   ├── service         # Regras de negócio, transações e UserDetailsService
│   └── Application.java
└── resources
    ├── db/migration    # Scripts SQL do Flyway (V1 e V2)
    └── application - example.properties
```

Fluxo básico de uma requisição: `JwtAuthenticationFilter` valida o token Bearer (quando presente) -> `Controller` recebe e valida o DTO -> `Service` executa as regras de negócio e transações -> `Repository` persiste ou consulta no MySQL.

## Pré-requisitos

- **Java 21** (JDK)
- **MySQL** em execução
- **Git**

O projeto inclui o Maven Wrapper (`mvnw` e `mvnw.cmd`), dispensando a instalação prévia do Maven.

## Configuração do ambiente

O arquivo `src/main/resources/application.properties` é ignorado pelo Git para evitar o versionamento de credenciais.

1. Copie [`src/main/resources/application - example.properties`](src/main/resources/application%20-%20example.properties) para `src/main/resources/application.properties`.
2. Ajuste os valores de acordo com o seu ambiente local (ou referencie variáveis de ambiente, como `${DB_USERNAME}`, `${DB_PASSWORD}` e `${JWT_SECRET}`):

```properties
# Conexão com o banco
spring.datasource.url=jdbc:mysql://localhost:3306/inventory?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=SEU_USUARIO
spring.datasource.password=SUA_SENHA

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.open-in-view=false

# JWT
jwt.secret=troque-por-um-segredo-longo-e-aleatorio-com-no-minimo-32-caracteres
jwt.expiration-ms=3600000

# Admin inicial (criado na primeira execução, se a senha não estiver vazia)
app.admin.email=admin@inventory.local
app.admin.password=troque-esta-senha
```

- `spring.datasource.*`: credenciais e URL do MySQL. Com `createDatabaseIfNotExist=true`, o banco é criado automaticamente caso não exista, e o Flyway aplica as migrations na inicialização.
- `jwt.secret`: chave HMAC usada na assinatura dos tokens (deve ter ao menos 32 caracteres).
- `jwt.expiration-ms`: tempo de expiração do token em milissegundos (padrão de 1 hora no exemplo).
- `app.admin.email` e `app.admin.password`: credenciais para criação automática do administrador inicial. Se `app.admin.password` estiver vazia, o seed é ignorado.

## Instalação e execução

1. Clone o repositório:

```bash
git clone https://github.com/RMoranDev/estoque.git
cd estoque
```

2. Configure o arquivo `src/main/resources/application.properties` conforme a seção anterior.

3. Compile o projeto:

```bash
# Windows
.\mvnw.cmd clean package -DskipTests

# Linux / macOS
./mvnw clean package -DskipTests
```

4. Execute a aplicação:

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Por padrão, a API fica disponível em `http://localhost:8080`.

## Testes automatizados

O projeto utiliza **JUnit 5** e **Spring Boot Test**. Atualmente, há o teste de inicialização de contexto (`contextLoads`) em [`ApplicationTests.java`](src/test/java/com/inventory/api/ApplicationTests.java), que valida o carregamento da aplicação com `@SpringBootTest`.

Como o contexto completo é carregado, o MySQL deve estar acessível e o arquivo `application.properties` (com credenciais e `jwt.secret`) precisa estar configurado antes de rodar os testes:

```bash
# Windows
.\mvnw.cmd test

# Linux / macOS
./mvnw test
```
