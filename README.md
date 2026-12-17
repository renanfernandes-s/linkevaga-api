# LinkeVaga API

API publica para consulta de perfis profissionais e agendamento de servicos.

O projeto foi desenvolvido com Java 21, Spring Boot e PostgreSQL.

## Tecnologias

- Java 21
- Spring Boot 4
- Spring Data JPA
- Flyway
- PostgreSQL 16
- Maven
- Docker Compose

## Configuracao

Copie o arquivo de exemplo:

```bash
cp .env.example .env
```

Edite o `.env` com os valores desejados:

```dotenv
POSTGRES_DB=seu_banco
POSTGRES_USER=seu_usuario
POSTGRES_PASSWORD=sua_senha
DB_URL=jdbc:postgresql://localhost:5432/seu_banco
```

O `.env` nao deve ser enviado ao GitHub. Ele ja esta incluido no `.gitignore`.

Para exportar as variaveis no terminal Linux ou macOS:

```bash
set -a
source .env
set +a
```

## Executando com Docker

Com os valores definidos no `.env`, inicie o PostgreSQL:

```bash
docker compose up -d
```

Para encerrar e remover os containers:

```bash
docker compose down
```

## Executando a API

Com o PostgreSQL em execucao e as variaveis de ambiente exportadas:

```bash
./mvnw spring-boot:run
```

Por padrao, a API ficara disponivel em `http://localhost:8080`.

## Endpoints

Todos os endpoints publicos usam o slug do profissional.

### Consultar perfil

```http
GET /api/v1/public/{slug}
```

Exemplo:

```bash
curl http://localhost:8080/api/v1/public/studio-da-ana
```

### Consultar horarios disponiveis

```http
GET /api/v1/public/{slug}/availability?date={data}&serviceId={serviceId}
```

Exemplo:

```bash
curl "http://localhost:8080/api/v1/public/studio-da-ana/availability?date=2026-12-18&serviceId=UUID_DO_SERVICO"
```

### Criar agendamento

```http
POST /api/v1/public/{slug}/appointments
Content-Type: application/json
```

Exemplo:

```json
{
  "serviceId": "UUID_DO_SERVICO",
  "clientName": "Nome do Cliente",
  "clientPhone": "21999990000",
  "appointmentDate": "2026-12-18",
  "startTime": "10:00",
  "notes": "Observacao opcional"
}
```

```bash
curl -X POST \
  -H "Content-Type: application/json" \
  -d '{
    "serviceId": "UUID_DO_SERVICO",
    "clientName": "Nome do Cliente",
    "clientPhone": "21999990000",
    "appointmentDate": "2026-12-18",
    "startTime": "10:00",
    "notes": "Observacao opcional"
  }' \
  http://localhost:8080/api/v1/public/studio-da-ana/appointments
```

## Testes

Execute os testes com:

```bash
./mvnw test
```
