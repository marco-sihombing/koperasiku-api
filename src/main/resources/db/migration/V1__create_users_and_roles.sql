
-- ==========================================
-- V1: CREATE USERS AND ROLES
-- ==========================================

CREATE TABLE dbo.roles (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    code NVARCHAR(30) NOT NULL,
    name NVARCHAR(100) NOT NULL,
    created_at DATETIME2 NOT NULL
        DEFAULT SYSUTCDATETIME(),

    CONSTRAINT UQ_roles_code UNIQUE (code)
);

-- ==========================================
-- USERS
-- ==========================================

CREATE TABLE dbo.users (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(80) NOT NULL,
    password_hash NVARCHAR(255) NOT NULL,
    full_name NVARCHAR(150) NOT NULL,
    is_active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL
        DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 NULL,

    CONSTRAINT UQ_users_username UNIQUE (username)
);

-- ==========================================
-- USER ROLES
-- ==========================================

CREATE TABLE dbo.user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,

    CONSTRAINT PK_user_roles
        PRIMARY KEY (user_id, role_id),

    CONSTRAINT FK_user_roles_users
        FOREIGN KEY (user_id)
        REFERENCES dbo.users(id),

    CONSTRAINT FK_user_roles_roles
        FOREIGN KEY (role_id)
        REFERENCES dbo.roles(id)
);

-- ==========================================
-- INITIAL ROLE DATA
-- ==========================================

INSERT INTO dbo.roles (code, name)
VALUES
    ('ADMIN', 'Administrator'),
    ('KASIR', 'Kasir'),
    ('PEGAWAI', 'Pegawai');
