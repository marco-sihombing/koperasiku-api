CREATE TABLE loan_installments (
    id                  BIGINT IDENTITY(1,1) PRIMARY KEY,
    loan_id             BIGINT        NOT NULL,
    installment_number  INT           NOT NULL,
    amount              DECIMAL(15,2) NOT NULL,
    due_date            DATE          NOT NULL,
    paid_at             DATETIME2,
    status              NVARCHAR(20)  NOT NULL CONSTRAINT DF_loan_installments_status DEFAULT 'PENDING',
    created_at          DATETIME2     NOT NULL CONSTRAINT DF_loan_installments_created_at DEFAULT SYSDATETIME(),
    updated_at          DATETIME2,

    CONSTRAINT FK_loan_installments_loan FOREIGN KEY (loan_id)
        REFERENCES loans(id) ON DELETE CASCADE,
    CONSTRAINT UQ_loan_installments_no UNIQUE (loan_id, installment_number),
    CONSTRAINT CK_loan_installments_amount CHECK (amount > 0),
    CONSTRAINT CK_loan_installments_status CHECK (status IN ('PENDING', 'PAID'))
);

CREATE INDEX idx_loan_installments_loan_id ON loan_installments(loan_id);
CREATE INDEX idx_loan_installments_status  ON loan_installments(status);