-- Schema e seed alinhados a Client, Account e Transaction (balance-ms / entities.md)
-- Colunas persistidas: sem updated_at (só created_at)

CREATE TABLE IF NOT EXISTS clients (
    id         VARCHAR(36)  PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    email      VARCHAR(255) NOT NULL,
    created_at TIMESTAMP    NOT NULL
);

CREATE TABLE IF NOT EXISTS accounts (
    id         VARCHAR(36)     PRIMARY KEY,
    client_id  VARCHAR(36)     NOT NULL REFERENCES clients (id),
    balance    DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMP       NOT NULL
);

CREATE TABLE IF NOT EXISTS transactions (
    id              VARCHAR(36)      PRIMARY KEY,
    account_id_from VARCHAR(36)      NOT NULL REFERENCES accounts (id),
    account_id_to   VARCHAR(36)      NOT NULL REFERENCES accounts (id),
    amount          DOUBLE PRECISION NOT NULL CHECK (amount > 0),
    created_at      TIMESTAMP        NOT NULL
);

-- Clientes
INSERT INTO clients (id, name, email, created_at) VALUES
    ('c1111111-1111-4111-8111-111111111111', 'Maria Silva', 'maria.silva@email.com', '2024-01-10 10:00:00'),
    ('c2222222-2222-4222-8222-222222222222', 'João Souza',  'joao.souza@email.com',  '2024-01-10 10:05:00'),
    ('c3333333-3333-4333-8333-333333333333', 'Ana Costa',   'ana.costa@email.com',   '2024-01-10 10:10:00')
ON CONFLICT (id) DO NOTHING;

-- Contas (saldos finais após as transferências abaixo)
-- Abertura implícita: Maria 1000, João 300, Ana 0
-- Maria → João 200  => Maria 800, João 500
-- João → Ana 50     => João 450, Ana 50
INSERT INTO accounts (id, client_id, balance, created_at) VALUES
    ('a1111111-1111-4111-8111-111111111111', 'c1111111-1111-4111-8111-111111111111', 800.0, '2024-01-10 11:00:00'),
    ('a2222222-2222-4222-8222-222222222222', 'c2222222-2222-4222-8222-222222222222', 450.0, '2024-01-10 11:05:00'),
    ('a3333333-3333-4333-8333-333333333333', 'c3333333-3333-4333-8333-333333333333',  50.0, '2024-01-10 11:10:00')
ON CONFLICT (id) DO NOTHING;

-- Transações
INSERT INTO transactions (id, account_id_from, account_id_to, amount, created_at) VALUES
    ('t1111111-1111-4111-8111-111111111111', 'a1111111-1111-4111-8111-111111111111', 'a2222222-2222-4222-8222-222222222222', 200.0, '2024-01-15 14:00:00'),
    ('t2222222-2222-4222-8222-222222222222', 'a2222222-2222-4222-8222-222222222222', 'a3333333-3333-4333-8333-333333333333',  50.0, '2024-01-15 15:00:00')
ON CONFLICT (id) DO NOTHING;
