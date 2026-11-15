
CREATE TABLE dbo.cash_accounts (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    cashier_user_id BIGINT NOT NULL,
    balance DECIMAL(19,2) NOT NULL
        CONSTRAINT DF_cash_accounts_balance DEFAULT 0,
    is_active BIT NOT NULL
        CONSTRAINT DF_cash_accounts_active DEFAULT 1,
    created_at DATETIME2(0) NOT NULL
        CONSTRAINT DF_cash_accounts_created DEFAULT SYSUTCDATETIME(),

    CONSTRAINT UQ_cash_accounts_cashier
        UNIQUE (cashier_user_id),

    CONSTRAINT FK_cash_accounts_cashier
        FOREIGN KEY (cashier_user_id)
        REFERENCES dbo.users(id),

    CONSTRAINT CK_cash_accounts_balance
        CHECK (balance >= 0)
);

CREATE TABLE dbo.cash_transactions (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    cash_account_id BIGINT NOT NULL,
    transaction_type NVARCHAR(30) NOT NULL,
    direction CHAR(3) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    balance_before DECIMAL(19,2) NOT NULL,
    balance_after DECIMAL(19,2) NOT NULL,
    reference_no NVARCHAR(50) NULL,
    description NVARCHAR(500) NULL,
    performed_by BIGINT NOT NULL,
    created_at DATETIME2(0) NOT NULL
        CONSTRAINT DF_cash_transactions_created DEFAULT SYSUTCDATETIME(),

    CONSTRAINT FK_cash_transactions_account
        FOREIGN KEY (cash_account_id)
        REFERENCES dbo.cash_accounts(id),

    CONSTRAINT FK_cash_transactions_user
        FOREIGN KEY (performed_by)
        REFERENCES dbo.users(id),

    CONSTRAINT CK_cash_transactions_direction
        CHECK (direction IN ('IN', 'OUT')),

    CONSTRAINT CK_cash_transactions_amount
        CHECK (amount > 0),

    CONSTRAINT CK_cash_transactions_balance
        CHECK (balance_before >= 0 AND balance_after >= 0)
);

CREATE INDEX IX_cash_transactions_account_created
ON dbo.cash_transactions (cash_account_id, created_at DESC);
