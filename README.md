# EDA — Wallet + Balance MS

Solução de Event-Driven Architecture com:

- **fc-eda (goapp)**: wallet core em Go (clientes, contas, transações) + MySQL + publicação no Kafka
- **balance-ms**: consulta de saldos em Micronaut (porta `3003`) + Postgres + consumo dos eventos Kafka

```text
POST /transactions (goapp :8080)
        │
        ├─► tópico transactions  ──► balance-ms
        └─► tópico balances      ──► balance-ms
                                        │
                                        ▼
                                   GET /balances/{id} (:3003)
```

## Pré-requisitos

- Docker e Docker Compose V2

## Subir a solução

Na raiz do repositório:

```bash
docker compose up -d --build
```

O `balance-ms` só inicia depois do Postgres e do Kafka ficarem healthy.

Verificar status:

```bash
docker compose ps
```

Logs do balance-ms:

```bash
docker compose logs -f balance-ms
```

### Serviços e portas

| Serviço | Porta | Descrição |
|---|---|---|
| goapp | 8080 | Wallet core (Go) |
| balance-ms | 3003 | API de saldos |
| mysql | 3306 | Banco do wallet (`root`/`root`, DB `wallet`) |
| postgres | 5432 | Banco do balance (`balance`/`balance`, DB `balance`) |
| kafka | 9092 | Broker (host); interno na rede Docker: `kafka:29092` |
| zookeeper | 2181 | Coordenação do Kafka |
| control-center | 9021 | UI Confluent |

### Seed do Postgres

Na primeira inicialização do volume, o script [`.docker/postgres-init/01-seed.sql`](.docker/postgres-init/01-seed.sql) cria tabelas e dados de exemplo.

Se o volume `.docker/postgres` já existir, a seed **não** roda de novo. Para reaplicar:

```bash
docker compose down
# apague a pasta .docker/postgres (cuidado: perde os dados)
docker compose up -d
```

Contas seedadas (saldos finais):

| Conta | Cliente | Saldo |
|---|---|---|
| `a1111111-1111-4111-8111-111111111111` | Maria Silva | 800 |
| `a2222222-2222-4222-8222-222222222222` | João Souza | 450 |
| `a3333333-3333-4333-8333-333333333333` | Ana Costa | 50 |

### Wallet core (goapp)

O serviço `goapp` sobe a API na porta `8080` com `go run cmd/walletcore/main.go`.

As tabelas `clients`, `accounts` e `transactions` são criadas automaticamente na **primeira** inicialização do MySQL pelo script [`.docker/mysql-init/01-schema.sql`](.docker/mysql-init/01-schema.sql).

Se o volume `.docker/mysql` já existir, o init **não** roda de novo. Para reaplicar:

```bash
docker compose down
# apague a pasta .docker/mysql (cuidado: perde os dados)
docker compose up -d
```

## Exemplos de API

### Consultar saldo (balance-ms)

```bash
curl http://localhost:3003/balances/a1111111-1111-4111-8111-111111111111
```

Resposta esperada:

```json
{
  "account_id": "a1111111-1111-4111-8111-111111111111",
  "balance": 800.0
}
```

Swagger UI (quando o serviço estiver no ar):

- http://localhost:3003/swagger-ui

### Criar cliente (goapp)

```bash
curl -X POST http://localhost:8080/clients \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"John Doe\",\"email\":\"john@j.com\"}"
```

### Criar conta (goapp)

Use o `id` retornado na criação do cliente:

```bash
curl -X POST http://localhost:8080/accounts \
  -H "Content-Type: application/json" \
  -d "{\"client_id\":\"<CLIENT_ID>\"}"
```

### Criar transação (goapp)

Cria a transferência no MySQL e publica nos tópicos `transactions` e `balances`. O `balance-ms` consome e atualiza o Postgres.

```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d "{\"account_id_from\":\"<ACCOUNT_FROM>\",\"account_id_to\":\"<ACCOUNT_TO>\",\"amount\":10}"
```

Depois, confira o saldo no balance-ms:

```bash
curl http://localhost:3003/balances/<ACCOUNT_FROM>
curl http://localhost:3003/balances/<ACCOUNT_TO>
```

Há exemplos HTTP também em [`fc-eda/api/client.http`](fc-eda/api/client.http) (ajuste as portas: goapp `8080`, balance-ms `3003`).

## Kafka

Tópicos usados:

| Tópico | Evento |
|---|---|
| `transactions` | `TransactionCreated` |
| `balances` | `BalanceUpdated` |

Detalhes dos payloads em [`queue.md`](queue.md).

Control Center: http://localhost:9021

## Parar

```bash
docker compose down
```

Para remover também os volumes de dados locais, apague as pastas em `.docker/` conforme necessário.
