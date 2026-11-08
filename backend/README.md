# Link 
1. h2-console: http://localhost:8080/h2-console
2. swagger-ui: http://localhost:8080/swagger-ui.html
3. 

// Access h2 database with 

1. localhost:8080/h2-console
2. Setup application.properties: 
#########################################
# H2 Database Configuration
spring.datasource.url=jdbc:h2:file:./data/testdb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.show-sql=true
#########################################
3. Copy and paste Database JDBC URL : jdbc:h2:file:./data/testdb

## Database environment variables

The backend loads database settings from `backend/.env` when started with the backend directory as its working directory. Copy `.env.example` to `.env` and set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. The local `.env` file is ignored by Git.

Alternatively, define these variables in the process environment or your IDE run configuration. For example, from the `backend` directory:

```powershell
Copy-Item .env.example .env
.\mvnw spring-boot:run
```

## JWT environment variables

The application reads its JWT signing key from `JWT_SECRET`. Set this variable before starting the backend; it must contain at least 32 UTF-8 bytes for HS256. `JWT_EXPIRATION` is optional and is expressed in milliseconds (default: `900000`, or 15 minutes).

In PowerShell, generate a random key and start the backend in the same terminal:

```powershell
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$secretBytes = New-Object byte[] 32
$rng.GetBytes($secretBytes)
$env:JWT_SECRET = [Convert]::ToBase64String($secretBytes)
$rng.Dispose()
$env:JWT_EXPIRATION = "900000"
.\mvnw spring-boot:run
```

For an IDE run configuration or deployment, add `JWT_SECRET` and optionally `JWT_EXPIRATION` to that process's environment variables. Keep the signing key out of source control and use the same key across application instances that need to validate each other's tokens.

# Guide to use RestClient

1. Creaet .http file 
2. Write the endpoint 
3. Click Ctrl + Alt + R / right click -> Send Request
