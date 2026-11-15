
CREATE TABLE dbo.members (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    member_no NVARCHAR(30) NOT NULL,
    nik NVARCHAR(16) NOT NULL,
    full_name NVARCHAR(150) NOT NULL,
    birth_place NVARCHAR(100) NOT NULL,
    birth_date DATE NOT NULL,
    gender CHAR(1) NOT NULL,
    phone NVARCHAR(20) NOT NULL,
    email NVARCHAR(150) NULL,
    is_active BIT NOT NULL DEFAULT 1,
    created_by BIGINT NOT NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 NULL,

    CONSTRAINT UQ_members_member_no
        UNIQUE (member_no),

    CONSTRAINT UQ_members_nik
        UNIQUE (nik),

    CONSTRAINT FK_members_created_by
        FOREIGN KEY (created_by)
        REFERENCES dbo.users(id),

    CONSTRAINT CK_members_gender
        CHECK (gender IN ('L', 'P'))
);

CREATE TABLE dbo.member_addresses (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    member_id BIGINT NOT NULL,
    address_type NVARCHAR(20) NOT NULL DEFAULT 'DOMISILI',
    street_address NVARCHAR(500) NOT NULL,
    province NVARCHAR(100) NOT NULL,
    city NVARCHAR(100) NOT NULL,
    district NVARCHAR(100) NOT NULL,
    village NVARCHAR(100) NOT NULL,
    postal_code NVARCHAR(10) NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),

    CONSTRAINT FK_member_addresses_member
        FOREIGN KEY (member_id)
        REFERENCES dbo.members(id),

    CONSTRAINT UQ_member_address_type
        UNIQUE (member_id, address_type),

    CONSTRAINT CK_member_address_type
        CHECK (address_type IN ('KTP', 'DOMISILI'))
);

CREATE INDEX IX_members_full_name
ON dbo.members(full_name);

CREATE INDEX IX_members_is_active
ON dbo.members(is_active);
