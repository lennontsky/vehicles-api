# Vehicles API

🇧🇷 Português (BR) | [🇺🇸 English](./README.en.md)

API REST em Java 17 e Spring Boot 3 para cadastro, consulta e atualização de veículos. Inclui versionamento de banco com Flyway, soft delete, relatório agrupado por marca, documentação OpenAPI/Swagger e conversão de preço USD/BRL em tempo real com fallback automático.

## Como funciona

- **Arquitetura & stack:** Java 17, Spring Boot 3.5, Spring Data JPA, MySQL 8, Flyway e SpringDoc OpenAPI (Swagger), organizados em camadas (`Controller → Processor → Repository / Service`) com tratamento global via `@RestControllerAdvice` e logs estruturados em SLF4J.
- **Cotação com fallback:** consulta a **AwesomeAPI** para converter preços em USD/BRL e cai automaticamente para a **Frankfurter API** em caso de erro ou resposta vazia.
- **Segurança & container:** credenciais 100% via variáveis de ambiente (ver [`.env.example`](.env.example)), `Dockerfile` multi-stage em JRE 17 Alpine rodando com usuário não-root e healthcheck em `/actuator/health`.
- **Testes offline:** suíte JUnit 5 + Mockito rodando sem depender de MySQL usando H2 em memória (`MODE=MySQL`).

## Como rodar

**Com Docker Compose (recomendado)** — sobe MySQL 8 e a API juntos:

```bash
git clone https://github.com/lennontsky/vehicles-api.git
cd vehicles-api
cp .env.example .env    # preencha suas credenciais locais
docker compose up --build
```

**Via Maven Wrapper** — com MySQL 8 ativo e variáveis de ambiente definidas (`DB_URL`, `DB_USER`, `DB_PASSWORD` e opcionalmente `AWESOME_API_KEY`):

```bash
./mvnw spring-boot:run
```

Com a API rodando na `:8080`:
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Health check: `http://localhost:8080/actuator/health`
- Testes automatizados: `./mvnw test`

## Endpoints

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/veiculos` | Lista veículos com paginação e filtro opcional por `valorMinimo` e `valorMaximo` |
| `GET` | `/veiculos/{id}` | Retorna os detalhes de um veículo por ID |
| `GET` | `/veiculos/relatorios/por-marca` | Total de veículos agrupado por marca |
| `POST` | `/veiculos` | Cadastra um veículo (`201 Created` com `Location: /veiculos/{id}`) |
| `PUT` | `/veiculos/{id}` | Atualiza todos os campos de um veículo existente |
| `PATCH` | `/veiculos` | Atualiza parcialmente quilometragem, status, preço e moeda |
| `DELETE` | `/veiculos/{id}` | Desativa o veículo via soft delete (`ativo = false`, `204 No Content`) |

Exemplo de cadastro:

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

## Evoluções planejadas

- Controle de acesso por perfil (RBAC) com Spring Security e JWT.
- Filtros combinados por cor, marca e ano na listagem.
- Cache e circuit breaker nas chamadas de cotação.
- Testes de integração contra MySQL real com Testcontainers.
