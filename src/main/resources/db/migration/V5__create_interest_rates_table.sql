CREATE TABLE interest_rates (
    id           BIGINT IDENTITY(1,1) PRIMARY KEY,
    code         NVARCHAR(50)  NOT NULL,
    name         NVARCHAR(100) NOT NULL,
    rate         DECIMAL(5,2)  NOT NULL,
    description  NVARCHAR(MAX),
    active       BIT           NOT NULL CONSTRAINT DF_interest_rates_active DEFAULT 1,
    created_at   DATETIME2     NOT NULL CONSTRAINT DF_interest_rates_created_at DEFAULT SYSDATETIME(),
    updated_at   DATETIME2,

    CONSTRAINT UQ_interest_rates_code UNIQUE (code),
    CONSTRAINT CK_interest_rates_rate CHECK (rate >= 0 AND rate <= 100)
);

CREATE INDEX idx_interest_rates_active ON interest_rates(active);