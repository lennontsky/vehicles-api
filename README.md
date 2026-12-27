
# Vehicle API

O objetivo deste projeto é demonstrar minha capacidade de projetar, implementar e testar uma API REST, começando a partir de requisitos de negócio e contemplando abstrações de  segurança e qualidade de código.

A API será responsável por gerenciar veículos, permitindo operações de consulta, cadastro, atualização e remoção, com controle de acesso baseado em papéis.

---

## Funcionalidades

- Inclusão de veículo
- Consulta de veículos
- Conversão do preço para a cotação em tempo real do dolar
- Atualização parcial ou completa de um veículo já cadastrado
- Desativação de veículo cadastrado
- TBD - Controle de acesso baseado em papéis (admin, user)

  
---

## Rodando localmente

Clone o projeto

```bash
  git clone https://github.com/lennontsky/vehicles-api
```

Instalar as dependências utilizando o Maven

```bash
  mvn install 
```

Inicie o servidor a partir da classe principal 

```bash
  VehiclesApiApplication
```

---

## Rodando os testes

Para rodar os testes, rode o seguinte comando

```bash
  mvn test
  ```

---

## Documentação da API

Swagger disponível em: 

```http
  http://localhost:8080/swagger-ui/index.html
```
---

##Issues do projeto

- Todos os todos do código e pontos de dúvida que surgiram durante o desenvolvimento foram documentados como issues no github pra serem revisados antes do commit final
<img width="1730" height="719" alt="image" src="https://github.com/user-attachments/assets/fd789066-0c61-4fb3-ad93-b9abfa6664c8" />



---
## Stack utilizada

**Back-end:** Java 17, Spring Framework

**Dependências:** Maven, Lombok, Flyway

**Banco de dados:** MySQL (requer servidor rodando para executar as migrations e criar o db)
