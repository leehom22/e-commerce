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

# Guide to use RestClient

1. Creaet .http file 
2. Write the endpoint 
3. Click Ctrl + Alt + R / right click -> Send Request
