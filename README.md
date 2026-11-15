# Koperasiku API

RESTful API for a cooperative management system built with **Java, Spring Boot, and Microsoft SQL Server**.

Koperasiku API is a backend application designed to support cooperative operations, including user management, authentication, cashier cash management, and member registration. The application uses role-based access control to separate administrative, cashier, and employee operations.

## Features

### Authentication & Authorization
- User login using username and password.
- JWT-based authentication.
- Role-based access control.
- Password hashing using BCrypt.
- Stateless authentication with Spring Security.

### User Management
- Admin-managed user accounts.
- User and role management.
- Support for three roles:
  - `ADMIN`
  - `KASIR`
  - `PEGAWAI`

### Cash Management
- Cash account management for cashiers.
- Admin can transfer operational funds to cashier accounts.
- Cashier can view their own cash balance.
- Cash transaction history.
- Cash transaction records include transaction type, amount, and balance before and after the transaction.

### Member Management
- Employee can register new cooperative members.
- View member data and member details.
- Update member information.
- Deactivate member accounts.
- Store member identity and address information.
- Admin can view member data.

> **Note:** Features are under active development. The available endpoints and implementation may change as the project evolves.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.0.9 | Backend framework |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database access and ORM |
| Microsoft SQL Server | Relational database |
| Flyway | Database schema migration |
| JWT (JJWT) | Token-based authentication |
| BCrypt | Password hashing |
| Maven | Dependency and build management |
| Swagger / OpenAPI | API documentation |

## Project Structure

```text
└── koperasiku-api
    └── .mvn
    └── .vscode
    └── src
        └── main
            └── java
                └── com
                    └── example
                        └── koperasiku_api
                            └── admin
                                └── dto
                                    ├── AdminUserResponse.java
                                    ├── CreateRoleRequest.java
                                    ├── CreateUserRequest.java
                                    ├── RoleResponse.java
                                └── service
                                    ├── AdminManagementService.java
                                ├── AdminManagementController.java
                            └── auth
                                └── dto
                                    ├── LoginRequest.java
                                    ├── LoginResponse.java
                                ├── AuthController.java
                            └── cash
                                └── dto
                                    ├── CashAccountResponse.java
                                    ├── CashTransactionResponse.java
                                    ├── CashTransferRequest.java
                                    ├── CashTransferResponse.java
                                └── repository
                                    ├── CashAccountRepository.java
                                    ├── CashTransactionRepository.java
                                └── service
                                    ├── CashFinanceService.java
                                ├── CashAccount.java
                                ├── CashFinanceController.java
                                ├── CashTransaction.java
                            └── config
                                ├── OpenApiConfig.java
                                ├── PasswordHashGenerator.java
                                ├── SecurityConfig.java
                            └── member
                                └── dto
                                    ├── MemberRequest.java
                                    ├── MemberResponse.java
                                └── repository
                                    ├── MemberRepository.java
                                └── service
                                    ├── MemberService.java
                                ├── Member.java
                                ├── MemberAddress.java
                                ├── MemberController.java
                            └── security
                                ├── CustomUserDetailsService.java
                                ├── JwtAuthenticationFilter.java
                                ├── JwtService.java
                            └── user
                                └── repository
                                    ├── RoleRepository.java
                                    ├── UserRepository.java
                                    ├── UserRoleRepository.java
                                ├── Role.java
                                ├── User.java
                                ├── UserRole.java
                                ├── UserRoleId.java
                            ├── KoperasikuApiApplication.java
            └── resources
                └── db
                    └── migration
                        ├── V1__create_users_and_roles.sql
                        ├── V2__create_cash_accounts_and_transactions.sql
                        ├── V3__create_members_and_member_addresses.sql
                        ├── V4__create_members_and_member_addresses.sql
                └── static
                └── templates
                ├── application.properties
                ├── application.yml
        └── test
            └── java
                └── com
                    └── example
                        └── koperasiku_api
                            ├── KoperasikuApiApplicationTests.java
    └── target
        └── generated-sources
            └── annotations
        └── generated-test-sources
            └── test-annotations
        └── maven-status
            └── maven-compiler-plugin
                └── compile
                    └── default-compile
                        ├── createdFiles.lst
                        ├── inputFiles.lst
                └── testCompile
                    └── default-testCompile
                        ├── createdFiles.lst
                        ├── inputFiles.lst
        └── test-classes
            └── com
                └── example
                    └── koperasiku_api
                        ├── KoperasikuApiApplicationTests.class
    ├── .gitattributes
    ├── .gitignore
    ├── HELP.md
    ├── mvnw
    ├── mvnw.cmd
    └── pom.xml
```

## Requirements

Make sure the following tools are installed:

- JDK 21
- Microsoft SQL Server
- Docker Desktop (if running SQL Server in Docker)
- Git

Maven Wrapper is included, so a separate Maven installation is not required.

## Database Setup

This project uses **Microsoft SQL Server** as its database.

The default local database connection is configured for:

| Configuration | Value |
|---|---|
| Database | `koperasiku` |
| Host | `localhost` |
| Port | `1433` |
| Database engine | Microsoft SQL Server |

Make sure the SQL Server instance is running and the `koperasiku` database has been created before starting the application.

### Database Migration

Flyway manages database schema migrations automatically when the application starts.

Migration files are located in:

```text
src/main/resources/db/migration/
```

The migration scripts currently cover:

- Users and roles.
- Cash accounts and cash transactions.
- Members and member addresses.

Do not modify migration scripts that have already been applied to a database. Create a new versioned migration for subsequent schema changes.

## Environment Configuration

The application uses environment variables for database credentials and JWT configuration.

Set the variables in **Windows Command Prompt (CMD)** before starting the application:

```cmd
set "DB_USERNAME=sa"
set "DB_PASSWORD=YOUR_SQL_SERVER_PASSWORD"
set "APP_JWT_SECRET=YOUR_BASE64_JWT_SECRET"
```

Replace the example values with your own configuration.

**Important:**
- `DB_USERNAME` is your SQL Server username.
- `DB_PASSWORD` is your SQL Server password.
- `APP_JWT_SECRET` is a Base64-encoded JWT signing secret. It must decode to at least 32 bytes for the configured HMAC signing algorithm.
- Never commit actual credentials or JWT secrets to GitHub.
- Set the environment variables in the same terminal session used to run the application.

The application configuration reads these variables through `application.yml`.

## Run the Application

Clone the repository:

```bash
git clone https://github.com/YOUR_USERNAME/koperasiku-api.git
```

Navigate to the project directory:

```cmd
cd koperasiku-api
```

Set the required environment variables as described above, then run:

```cmd
mvnw.cmd clean spring-boot:run
```

The application will start using the configured SQL Server database.

## API Documentation

If Swagger UI is enabled in the application, open:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

Use the login endpoint to obtain a JWT access token, then authorize protected endpoints using the Bearer token in Swagger UI.

## API Endpoints

The following endpoints are currently implemented:

### Authentication

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/api/auth/login` | Authenticate user and obtain JWT | Public |

### User Management

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/api/admin/users` | Create user | ADMIN |
| GET | `/api/admin/users` | Retrieve users | ADMIN |

Additional user-management endpoints depend on the current controller implementation.

### Cash Management

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/admin/cash-accounts` | View cashier cash accounts | ADMIN |
| POST | `/api/admin/cash-transfers` | Transfer operational funds | ADMIN |
| GET | `/api/cashier/my-balance` | View own cash balance | KASIR |
| GET | `/api/cashier/my-transactions` | View own transaction history | KASIR |

### Member Management

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/api/employee/members` | Register a member | PEGAWAI |
| GET | `/api/employee/members` | Retrieve members | PEGAWAI |
| GET | `/api/employee/members/{id}` | Retrieve member details | PEGAWAI |
| PUT | `/api/employee/members/{id}` | Update member information | PEGAWAI |
| PATCH | `/api/employee/members/{id}/deactivate` | Deactivate a member | PEGAWAI |
| GET | `/api/admin/members` | Retrieve members | ADMIN |
| GET | `/api/admin/members/{id}` | Retrieve member details | ADMIN |

> Endpoint availability and authorization should be verified against the latest controller and security configuration.

## Security

The application implements several security mechanisms:

- JWT authentication.
- Role-based endpoint authorization.
- BCrypt password hashing.
- Stateless session management.
- Environment-based configuration for sensitive credentials.

There is no public user registration endpoint. User accounts are managed by administrators.
