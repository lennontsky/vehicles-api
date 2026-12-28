# Vehicles API — Serviço REST Resiliente em Spring Boot 3

**🇧🇷 Português (BR)** | [🇺🇸 English](README.en.md)

Uma API REST em Spring Boot 3 orientada à produção para gestão de estoque de veículos, com arquitetura em camadas, versionamento de schema de banco com Flyway, soft delete, relatórios agregados por marca, documentação OpenAPI/Swagger e conversão de preço em tempo real USD/BRL com fallback automático entre provedores.

## Destaques

- **Conversão de Moeda Resiliente:** Consulta a AwesomeAPI para obter a cotação USD/BRL em tempo real e realiza fallback automático para a API Frankfurter em caso de erro ou resposta vazia.
- **Hardening de Segurança:** Todas as credenciais e chaves de API são externalizadas via variáveis de ambiente (sem segredos hardcoded, template `.env.example` incluído e logs estruturados com SLF4J sem expor tokens em query string).
- **Containerização Limpa:** Build Docker multi-stage gerando uma imagem mínima em JRE 17 Alpine executando com usuário não-root e healthcheck em `/actuator/health`.
- **Automação de CI:** Workflow no GitHub Actions executando testes e empacotamento a cada push e pull request com permissões mínimas (`contents: read`).
- **Testes Isolados:** Suíte automatizada de testes rodando 100% offline usando banco H2 em memória (`MODE=MySQL`).

## Arquitetura

```mermaid
flowchart LR
    Client["Cliente HTTP / Swagger UI"] --> Controller["VeiculosController"]
    Controller --> Processor["VeiculoProcessor"]
    Processor --> Repository["VeiculoRepository"]
    Processor --> Service["ConversorMoedaService"]
    Controller -.-> Handler["VeiculosHandler (@RestControllerAdvice)"]
    Repository --> DB[("MySQL 8.0 (Flyway)")]

    Service -->|"Primário (USD-BRL)"| AwesomeAPI["AwesomeAPI"]
    AwesomeAPI -.->|"Fallback em erro / bid vazio"| Frankfurter["Frankfurter API"]
```

## Stack Tecnológica

- **Linguagem & Runtime:** Java 17 (Eclipse Temurin)
- **Framework:** Spring Boot 3.5.8 (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `spring-boot-starter-actuator`)
- **Banco de Dados & Migrations:** MySQL 8.0 (`mysql-connector-j`), Flyway (`flyway-core`, `flyway-mysql`)
- **Testes:** JUnit 5, Mockito, Spring Boot Test (`spring-boot-starter-test`), H2 2.3.232 (escopo `test`)
- **Documentação da API:** SpringDoc OpenAPI Starter WebMVC UI `2.8.14` (OpenAPI 3.1 + tema CSS escuro customizado)
- **Ferramentas de Desenvolvimento:** Maven Wrapper (Maven 3.9.11), Lombok
- **Containers & CI:** Docker (multi-stage Alpine, non-root), Docker Compose, GitHub Actions

## Variáveis de Ambiente

Copie `.env.example` para `.env` e configure seus valores locais antes de subir a aplicação:

```bash
cp .env.example .env
```

| Variável | Descrição | Padrão |
|---|---|---|
| `MYSQL_DATABASE` | Nome do banco MySQL | `vehicles_api` |
| `MYSQL_ROOT_PASSWORD` | Senha root do MySQL (Docker Compose) | *(obrigatória no Compose)* |
| `DB_URL` | URL de conexão JDBC | `jdbc:mysql://localhost:3306/vehicles_api` |
| `DB_USER` | Usuário do banco de dados | `root` |
| `DB_PASSWORD` | Senha do banco de dados | *(vazia)* |
| `AWESOME_API_KEY` | Token opcional da AwesomeAPI (usa fallback Frankfurter se vazio/indisponível) | *(vazia)* |
| `APP_PORT` | Porta do host mapeada para a porta `8080` do container (Docker Compose) | `8080` |
| `JPA_SHOW_SQL` | Ativa log de SQL (`true`/`false`) | `false` |

## Como Rodar Localmente

### Opção 1: Docker Compose (Recomendado)

Sobe o MySQL 8.0 e a API com healthchecks e migrations Flyway automáticas:

```bash
cp .env.example .env
# Edite o .env com suas credenciais locais
docker compose up --build
```

Para parar e remover os containers:

```bash
docker compose down
```

### Opção 2: Maven Wrapper

Garanta um servidor MySQL 8.0 ativo e exporte as variáveis de ambiente:

```bash
export DB_URL=jdbc:mysql://localhost:3306/vehicles_api
export DB_USER=vehicles_user
export DB_PASSWORD=sua_senha_local
export AWESOME_API_KEY=seu_token_opcional

./mvnw spring-boot:run
```

No Windows PowerShell:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/vehicles_api"
$env:DB_USER = "vehicles_user"
$env:DB_PASSWORD = "sua_senha_local"
.\mvnw.cmd spring-boot:run
```

## Endpoints da API

Com o serviço em execução, acesse em `http://localhost:8080`:

- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI Spec:** `http://localhost:8080/v3/api-docs`
- **Health Check:** `http://localhost:8080/actuator/health`

| Método | Caminho | Descrição |
|---|---|---|
| `GET` | `/veiculos` | Lista veículos com paginação e filtros opcionais `valorMinimo` / `valorMaximo` |
| `GET` | `/veiculos/{id}` | Retorna os detalhes de um veículo pelo ID (`404` se não encontrado) |
| `GET` | `/veiculos/relatorios/por-marca` | Contagem agregada de veículos agrupada por marca |
| `POST` | `/veiculos` | Cadastra um novo veículo (`201 Created` com `Location: /veiculos/{id}`) |
| `PUT` | `/veiculos/{id}` | Atualiza completamente um veículo existente pelo ID da rota |
| `PATCH` | `/veiculos` | Atualiza parcialmente quilometragem, status, preço e moeda |
| `DELETE` | `/veiculos/{id}` | Executa soft delete do veículo (`ativo = false`, `204 No Content`) |

### Exemplo de Requisição (`POST /veiculos`)

```bash
curl -i -X POST http://localhost:8080/veiculos \
  -H "Content-Type: application/json" \
  -d '{
    "placa": "ABC1D23",
    "chassi": "9BWZZZ377VT004251",
    "modelo": "Civic",
    "marca": "Honda",
    "ano": 2024,
    "kilometragem": 15000,
    "tipo": "CARRO",
    "preco": 120000.00,
    "moeda": "BRL"
  }'
```

## Como Rodar os Testes

Os testes rodam totalmente offline com banco H2 em memória (`MODE=MySQL`) configurado em `src/test/resources/application.properties`:

```bash
./mvnw test
```

Para empacotar o JAR da aplicação:

```bash
./mvnw package -DskipTests
```

## Evoluções Planejadas

- Controle de acesso baseado em papéis (RBAC — `ADMIN` / `USER`) com Spring Security e JWT.
- Filtros estendidos de consulta por cor, marca e ano de fabricação.
- Cache em memória e circuit breaker (ex.: Resilience4j) para consultas de câmbio.
- Suíte dedicada de testes de integração contra MySQL usando Testcontainers.
