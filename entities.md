# Entidades do fc-eda

As entidades de domínio ficam em `internal/entity`. São três: `Client`, `Account` e `Transaction`.

Um cliente possui contas. Uma transação move um valor de uma conta para outra.

## Client

Arquivo: `internal/entity/client.go`

| Campo | Tipo |
|---|---|
| `ID` | `string` (UUID) |
| `Name` | `string` |
| `Email` | `string` |
| `Accounts` | `[]*Account` |
| `CreatedAt` | `time.Time` |
| `UpdatedAt` | `time.Time` |

Regras:

- `Name` e `Email` são obrigatórios.
- `Update` altera nome e e-mail e renova `UpdatedAt`.
- `AddAccount` só aceita uma conta cujo `Client.ID` seja o mesmo do cliente.

## Account

Arquivo: `internal/entity/account.go`

| Campo | Tipo |
|---|---|
| `ID` | `string` (UUID) |
| `Client` | `*Client` |
| `ClientID` | `string` |
| `Balance` | `float64` |
| `CreatedAt` | `time.Time` |
| `UpdatedAt` | `time.Time` |

Regras:

- `NewAccount` exige um cliente. Sem cliente, retorna `nil`.
- O saldo inicial é `0`.
- `Credit` soma o valor ao saldo. `Debit` subtrai. Os dois renovam `UpdatedAt`.

## Transaction

Arquivo: `internal/entity/transaction.go`

| Campo | Tipo |
|---|---|
| `ID` | `string` (UUID) |
| `AccountFrom` | `*Account` |
| `AccountFromID` | `string` |
| `AccountTo` | `*Account` |
| `AccountToID` | `string` |
| `Amount` | `float64` |
| `CreatedAt` | `time.Time` |

Regras:

- O valor precisa ser maior que zero.
- A conta de origem precisa ter saldo suficiente.
- `Commit` debita a conta de origem e credita a conta de destino.
- `NewTransaction` valida e, se passar, já executa o `Commit`.
