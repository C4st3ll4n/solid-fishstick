# Filas e eventos do fc-eda

O `fc-eda` publica em dois tópicos Kafka. Os dois eventos só são disparados depois que uma transação é criada com sucesso. Criar cliente e criar conta não disparam evento.

Broker: `kafka:29092`. A chave da mensagem é `nil` (`PartitionAny`). O producer serializa o evento inteiro (`Name` + `Payload`).

## Tópicos

| Tópico | Handler | Evento |
|---|---|---|
| `transactions` | `TransactionCreatedKafkaHandler` | `TransactionCreated` |
| `balances` | `UpdateBalanceKafkaHandler` | `BalanceUpdated` |

O registro fica em `cmd/walletcore/main.go`: cada nome de evento aponta para o handler que publica no Kafka.

## Eventos

Os dois são disparados em `CreateTransactionUseCase.Execute`, depois que a unit of work grava a transação e atualiza os saldos.

### TransactionCreated

Publicado no tópico `transactions`. Payload:

- `id`
- `account_id_from`
- `account_id_to`
- `amount`

### BalanceUpdated

Publicado no tópico `balances`. Payload:

- `account_id_from`
- `account_id_to`
- `balance_account_id_from`
- `balance_account_id_to`
