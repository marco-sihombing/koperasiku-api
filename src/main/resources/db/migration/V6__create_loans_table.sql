CREATE TABLE loans (
    id                    BIGINT IDENTITY(1,1) PRIMARY KEY,
    loan_no               NVARCHAR(50)   NOT NULL,
    member_id             BIGINT         NOT NULL,
    interest_rate_id      BIGINT         NOT NULL,
    interest_rate_value   DECIMAL(5,2)   NOT NULL,
    principal_amount      DECIMAL(15,2)  NOT NULL,
    total_interest        DECIMAL(15,2)  NOT NULL,
    total_amount          DECIMAL(15,2)  NOT NULL,
    installment_count     INT            NOT NULL,
    installment_amount    DECIMAL(15,2)  NOT NULL,
    status                NVARCHAR(20)   NOT NULL CONSTRAINT DF_loans_status DEFAULT 'ACTIVE',
    created_by            BIGINT         NOT NULL,
    created_at            DATETIME2      NOT NULL CONSTRAINT DF_loans_created_at DEFAULT SYSDATETIME(),
    updated_at            DATETIME2,

    CONSTRAINT UQ_loans_loan_no UNIQUE (loan_no),
    CONSTRAINT FK_loans_member FOREIGN KEY (member_id) REFERENCES members(id),
    CONSTRAINT FK_loans_interest_rate FOREIGN KEY (interest_rate_id) REFERENCES interest_rates(id),
    CONSTRAINT FK_loans_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT CK_loans_principal CHECK (principal_amount > 0),
    CONSTRAINT CK_loans_installment_count CHECK (installment_count > 0),
    CONSTRAINT CK_loans_status CHECK (status IN ('ACTIVE', 'PAID_OFF'))
);

CREATE INDEX idx_loans_member_id        ON loans(member_id);
CREATE INDEX idx_loans_status           ON loans(status);
CREATE INDEX idx_loans_interest_rate_id ON loans(interest_rate_id);