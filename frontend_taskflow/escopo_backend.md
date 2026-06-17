# Escopo — Backend Java: To-Do List Colaborativo

## Visão geral

API REST em Java para uma aplicação de gerenciamento de tarefas com suporte a quadros colaborativos. Usuários podem criar quadros, convidar outros usuários para participar e criar tarefas dentro desses quadros. Membros do quadro podem comentar nas tarefas e ser atribuídos a elas.

---

## Stack tecnológica

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 3.x |
| Banco de dados | PostgreSQL |
| ORM | Spring Data JPA + Hibernate |
| Autenticação | Spring Security + JWT |
| Build | Maven |
| Validação | Spring Validation (Bean Validation) |
| Documentação | Springdoc OpenAPI (Swagger UI) |
| Testes | JUnit 5 + Mockito + MockMvc |
| Migrations | Flyway |
| Mapeamento | MapStruct |
| Containerização | Docker + Docker Compose |

---

## Modelo de dados

### User

| Campo | Tipo | Restrições |
|---|---|---|
| id | UUID | PK |
| name | String | obrigatório |
| email | String | obrigatório, único |
| password | String | obrigatório, hash BCrypt |
| createdAt | LocalDateTime | gerado automaticamente |

### Board

| Campo | Tipo | Restrições |
|---|---|---|
| id | UUID | PK |
| name | String | obrigatório |
| description | String | opcional |
| owner | User | FK, obrigatório |
| createdAt | LocalDateTime | gerado automaticamente |

### BoardMember

Representa a relação entre um usuário e um quadro, com papel atribuído.

| Campo | Tipo | Restrições |
|---|---|---|
| id | UUID | PK |
| board | Board | FK, obrigatório |
| user | User | FK, obrigatório |
| role | BoardRole | enum |
| joinedAt | LocalDateTime | gerado automaticamente |

> Índice único em `(board_id, user_id)` para evitar duplicidade.

### BoardInvite

| Campo | Tipo | Restrições |
|---|---|---|
| id | UUID | PK |
| board | Board | FK, obrigatório |
| invitedBy | User | FK, obrigatório |
| email | String | obrigatório |
| token | String | único, gerado automaticamente |
| status | InviteStatus | enum |
| expiresAt | LocalDateTime | obrigatório |
| createdAt | LocalDateTime | gerado automaticamente |

### Task

| Campo | Tipo | Restrições |
|---|---|---|
| id | UUID | PK |
| title | String | obrigatório |
| description | String | opcional |
| status | TaskStatus | enum, padrão PENDING |
| priority | Priority | enum, padrão MEDIUM |
| dueDate | LocalDate | opcional |
| board | Board | FK, obrigatório |
| createdBy | User | FK, obrigatório |
| assignee | User | FK, opcional |
| createdAt | LocalDateTime | gerado automaticamente |
| updatedAt | LocalDateTime | atualizado automaticamente |

### Comment

| Campo | Tipo | Restrições |
|---|---|---|
| id | UUID | PK |
| content | String | obrigatório |
| task | Task | FK, obrigatório |
| author | User | FK, obrigatório |
| createdAt | LocalDateTime | gerado automaticamente |
| updatedAt | LocalDateTime | atualizado automaticamente |

---

## Enumerações

### BoardRole

| Valor | Descrição |
|---|---|
| `OWNER` | Criador do quadro. Pode fazer tudo, inclusive excluir o quadro. |
| `ADMIN` | Pode convidar/remover membros e fazer CRUD de tarefas. Não pode excluir o quadro. |
| `MEMBER` | Pode criar tarefas e comentar. Não pode convidar ou excluir tarefas alheias. |

### InviteStatus

`PENDING` · `ACCEPTED` · `DECLINED` · `EXPIRED`

### TaskStatus

`PENDING` · `IN_PROGRESS` · `DONE`

### Priority

`LOW` · `MEDIUM` · `HIGH`

---

## Endpoints

### Auth — `/api/auth`

| Método | Rota | Descrição | Auth |
|---|---|---|---|
| POST | `/register` | Cadastrar novo usuário | Público |
| POST | `/login` | Login — retorna access token + refresh token | Público |
| POST | `/refresh` | Renovar access token via refresh token | Público |

---

### User — `/api/users`

| Método | Rota | Descrição | Auth |
|---|---|---|---|
| GET | `/me` | Retornar perfil do usuário logado | JWT |
| PUT | `/me` | Atualizar nome ou senha | JWT |
| DELETE | `/me` | Excluir conta | JWT |

---

### Boards — `/api/boards`

| Método | Rota | Descrição | Papel mínimo |
|---|---|---|---|
| GET | `/` | Listar quadros do usuário (como owner ou membro) | Qualquer membro |
| POST | `/` | Criar novo quadro | — |
| GET | `/{id}` | Detalhe do quadro com membros e tarefas | Qualquer membro |
| PUT | `/{id}` | Editar nome e descrição do quadro | ADMIN |
| DELETE | `/{id}` | Excluir quadro e todos os dados relacionados | OWNER |
| GET | `/{id}/members` | Listar membros e seus papéis | Qualquer membro |
| DELETE | `/{id}/members/{userId}` | Remover membro do quadro | ADMIN |
| PATCH | `/{id}/members/{userId}/role` | Alterar papel do membro | OWNER |
| POST | `/{id}/leave` | Sair do quadro (owner não pode sair) | Qualquer membro |

---

### Convites — `/api/boards/{boardId}/invites`

| Método | Rota | Descrição | Papel mínimo |
|---|---|---|---|
| POST | `/` | Enviar convite por e-mail | ADMIN |
| GET | `/` | Listar convites pendentes do quadro | ADMIN |
| DELETE | `/{inviteId}` | Cancelar convite pendente | ADMIN |
| POST | `/accept` | Aceitar convite via token | Público |
| POST | `/decline` | Recusar convite via token | Público |

> Os endpoints `/accept` e `/decline` recebem o `token` no corpo da requisição e são públicos — o próprio token autentica a ação. Ao aceitar, o usuário é adicionado como `MEMBER` do quadro.

---

### Tasks — `/api/boards/{boardId}/tasks`

| Método | Rota | Descrição | Papel mínimo |
|---|---|---|---|
| GET | `/` | Listar tarefas do quadro (paginado, com filtros) | Qualquer membro |
| POST | `/` | Criar tarefa no quadro | MEMBER |
| GET | `/{taskId}` | Detalhe da tarefa com comentários | Qualquer membro |
| PUT | `/{taskId}` | Atualizar título, descrição, prioridade e data | MEMBER (própria) / ADMIN (qualquer) |
| PATCH | `/{taskId}/status` | Alterar status da tarefa | MEMBER (própria) / ADMIN (qualquer) |
| PATCH | `/{taskId}/assign` | Atribuir tarefa a um membro | ADMIN |
| DELETE | `/{taskId}` | Excluir tarefa | ADMIN |

**Parâmetros de filtro (GET `/`):** `status`, `priority`, `assigneeId`, `dueDateBefore`, `page`, `size`, `sort`.

---

### Comentários — `/api/boards/{boardId}/tasks/{taskId}/comments`

| Método | Rota | Descrição | Papel mínimo |
|---|---|---|---|
| GET | `/` | Listar comentários da tarefa (paginado) | Qualquer membro |
| POST | `/` | Adicionar comentário | MEMBER |
| PUT | `/{commentId}` | Editar comentário | Somente autor |
| DELETE | `/{commentId}` | Excluir comentário | Autor ou ADMIN |

---

## Arquitetura de pacotes

```
src/main/java/com/seuprojeto/todo/
├── auth/
│   ├── AuthController.java
│   ├── AuthService.java
│   └── dto/
├── board/
│   ├── BoardController.java
│   ├── BoardService.java
│   ├── BoardRepository.java
│   ├── BoardMemberRepository.java
│   └── dto/
├── invite/
│   ├── InviteController.java
│   ├── InviteService.java
│   ├── InviteRepository.java
│   └── dto/
├── task/
│   ├── TaskController.java
│   ├── TaskService.java
│   ├── TaskRepository.java
│   └── dto/
├── comment/
│   ├── CommentController.java
│   ├── CommentService.java
│   ├── CommentRepository.java
│   └── dto/
├── user/
│   ├── UserController.java
│   ├── UserService.java
│   ├── UserRepository.java
│   └── dto/
├── security/
│   ├── JwtAuthFilter.java
│   ├── JwtService.java
│   └── SecurityConfig.java
├── permission/
│   └── BoardPermissionService.java   ← centraliza checagem de roles
└── exception/
    ├── GlobalExceptionHandler.java
    ├── ResourceNotFoundException.java
    ├── ForbiddenException.java
    └── InviteExpiredException.java
```

### Responsabilidades por camada

**Controller** — recebe requisições HTTP, aplica `@Valid` nos DTOs de entrada, delega ao Service e retorna `ResponseEntity` com DTO de resposta.

**Service** — contém todas as regras de negócio. Antes de qualquer operação sensível, chama o `BoardPermissionService` para verificar se o usuário autenticado tem o papel necessário no quadro.

**Repository** — interfaces `JpaRepository`. Queries derivadas e `@Query` JPQL garantem que dados são sempre filtrados por `boardId`, impedindo vazamento entre quadros.

**BoardPermissionService** — serviço utilitário que centraliza a lógica de autorização baseada em `BoardRole`. Evita duplicação de checagens nos Services.

**DTO** — objetos `Request` e `Response` separados para cada entidade, mapeados via `MapStruct`. Nenhuma entidade JPA é exposta diretamente.

**GlobalExceptionHandler** — `@ControllerAdvice` que captura exceções customizadas e retorna respostas padronizadas no formato RFC 7807 (`ProblemDetail`).

**Security** — filtro `JwtAuthFilter` intercepta todas as requisições protegidas, valida o token e popula o `SecurityContext`. Rotas públicas: `/api/auth/**`, `/api/boards/*/invites/accept`, `/api/boards/*/invites/decline` e a documentação Swagger.

---

## Regras de negócio relevantes

- Um usuário não pode ser convidado para um quadro do qual já é membro.
- O token de convite expira em 7 dias. Expirado, o status muda para `EXPIRED`.
- O `OWNER` não pode sair do quadro. Para encerrar, deve excluí-lo.
- O `OWNER` não pode ter seu papel alterado.
- Ao excluir um quadro, todas as tarefas, comentários, membros e convites são removidos em cascata.
- Um membro só pode editar/excluir seus próprios comentários; ADMINs podem excluir qualquer comentário.
- A atribuição de uma tarefa (`assignee`) deve ser um membro ativo do quadro.

---

## Testes

| Camada | Estratégia |
|---|---|
| Services | Testes unitários com JUnit 5 + Mockito (mock dos repositories) |
| Controllers | Testes de integração com `MockMvc` + banco H2 em memória |
| Repositórios | Testes com `@DataJpaTest` + banco H2 |
| Segurança | Testes de rotas protegidas e públicas com `MockMvc` |

---

## Infraestrutura

Toda a aplicação roda em containers Docker. Não há dependência de instalação local do Java ou do PostgreSQL — basta ter Docker e Docker Compose instalados para subir o ambiente completo.

### Arquivos de containerização

```
projeto/
├── Dockerfile
├── docker-compose.yml
└── docker-compose.override.yml   ← configurações extras para desenvolvimento local
```

### `Dockerfile`

Build em dois estágios para manter a imagem final enxuta:

1. **Estágio `build`** — usa a imagem `maven:3.9-eclipse-temurin-21` para compilar o projeto e gerar o `.jar`.
2. **Estágio `runtime`** — usa a imagem mínima `eclipse-temurin:21-jre-alpine` e copia apenas o `.jar` gerado. A imagem final fica em torno de 90–120 MB.

```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### `docker-compose.yml`

Dois serviços: `db` (PostgreSQL 16) e `app` (Spring Boot). O serviço `app` depende do `db` e aguarda o banco estar saudável antes de iniciar, evitando falhas de conexão na inicialização.

```yaml
services:
  db:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: todo_db
      POSTGRES_USER: todo_user
      POSTGRES_PASSWORD: todo_pass
    volumes:
      - postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U todo_user -d todo_db"]
      interval: 10s
      timeout: 5s
      retries: 5

  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/todo_db
      SPRING_DATASOURCE_USERNAME: todo_user
      SPRING_DATASOURCE_PASSWORD: todo_pass
      JWT_SECRET: ${JWT_SECRET}
    depends_on:
      db:
        condition: service_healthy

volumes:
  postgres_data:
```

### Variáveis de ambiente

As credenciais sensíveis nunca são hardcoded. Em desenvolvimento usa-se um arquivo `.env` (ignorado pelo `.gitignore`); em produção as variáveis são injetadas pelo provedor de hospedagem.

| Variável | Descrição |
|---|---|
| `SPRING_DATASOURCE_URL` | URL JDBC de conexão com o banco |
| `SPRING_DATASOURCE_USERNAME` | Usuário do PostgreSQL |
| `SPRING_DATASOURCE_PASSWORD` | Senha do PostgreSQL |
| `JWT_SECRET` | Chave secreta para assinar os tokens JWT |
| `JWT_EXPIRATION_MS` | Tempo de expiração do access token em ms |

### Comandos principais

```bash
# Subir todo o ambiente (build + banco + app)
docker compose up --build

# Subir em background
docker compose up -d --build

# Ver logs da aplicação
docker compose logs -f app

# Parar e remover containers (mantém o volume do banco)
docker compose down

# Parar e remover containers e dados do banco
docker compose down -v
```

### Persistência de dados

O volume `postgres_data` garante que os dados do banco sobrevivem ao reinício dos containers. Para resetar o banco completamente, basta remover o volume com `docker compose down -v`.

### Migrations (Flyway)

O Flyway executa as migrations automaticamente quando a aplicação sobe, após confirmar que o banco está acessível.

```
src/main/resources/db/migration/
├── V1__create_users.sql
├── V2__create_boards_and_members.sql
├── V3__create_board_invites.sql
├── V4__create_tasks.sql
└── V5__create_comments.sql
```

---

## Documentação

A documentação interativa é gerada automaticamente pelo Springdoc OpenAPI e fica disponível em `/swagger-ui.html`. Todos os endpoints são anotados com `@Operation` e `@ApiResponse` para descrever comportamentos esperados e códigos de erro.