# Vehicles API

API REST para gerenciamento de veículos desenvolvida com Spring Boot.

## Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.x**
  - Spring Web
  - Spring Data JPA
  - Spring Security
  - Spring Boot Test
- **PostgreSQL** - Banco de dados principal
- **Flyway** - Migração de banco de dados
- **Maven** - Gerenciamento de dependências
- **Docker & Docker Compose** - Containerização
- **Hibernate** - ORM com soft delete
- **Jackson** - Serialização JSON
- **Lombok** - Redução de boilerplate
- **SpringDoc OpenAPI** - Documentação Swagger

## Pré-requisitos

- Java 17+
- Maven 3.6+
- Docker e Docker Compose

## Setup do Ambiente

### 1 Inicializar o Banco de Dados

O projeto utiliza PostgreSQL em container Docker. Execute o comando abaixo para inicializar o banco tanto para **desenvolvimento** quanto para **testes**:

```bash
docker-compose up
```

Este comando criará:

- Banco `vehicles` (desenvolvimento) na porta 5432
- Banco `vehicles_test` (testes) na mesma instância
- Usuário: `postgres`
- Senha: `secret`

### 2 Instalar as dependências

```bash
mvn clean install
```

A API estará disponível em: `http://localhost:8080`

### 3 executar a aplicação em ambiente de desenvolvimento

Se estiver usando o VS Code, haverá uma configuração já configurada. Caso contrário, configure sua IDE para executar a classe `com.tinnova.vehiclesapi.VehiclesApiApplication`

### 4 Executar Testes

```bash
mvn test -Ptest
```

## Deploy em produção

Execute o comando:

```bash
docker build -t vehicles-api.latest .
```

Será criada uma imagem Docker com o jar da aplicação sendo executado no entrypoint do container

## Endpoints da API

### Veículos

- `GET /api/v1/vehicles` - Listar veículos (com filtros opcionais)
- `GET /api/v1/vehicles/{id}` - Buscar veículo por ID
- `POST /api/v1/vehicles` - Criar veículo (requer autenticação)
- `PUT /api/v1/vehicles/{id}` - Atualizar veículo (requer autenticação)
- `PATCH /api/v1/vehicles/{id}` - Atualização parcial (requer autenticação)
- `DELETE /api/v1/vehicles/{id}` - Excluir veículo (requer autenticação)

### Filtros Disponíveis

- `marca` - Filtrar por marca
- `ano` - Filtrar por ano
- `cor` - Filtrar por cor
- `minPreco` - Preço mínimo
- `maxPreco` - Preço máximo

Exemplo: `GET /api/v1/vehicles?marca=Toyota&ano=2020`

## Autenticação

A API utiliza HTTP Basic Authentication com usuário e senha fixos para operações de escrita:

- **Usuário:** `admin`
- **Senha:** `admin`

Operações de leitura (GET) são públicas.

## Documentação da API

A documentação interativa da API está disponível através do Swagger UI:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

A documentação inclui:

- Descrição detalhada de todos os endpoints
- Exemplos de requisições e respostas
- Esquemas de dados
- Interface para testar a API diretamente
