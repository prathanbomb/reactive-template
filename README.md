# Reactive Template - Spring Boot WebFlux Application

A production-ready reactive Spring Boot template with JWT authentication, Redis session management, and PostgreSQL database.

## Features

- ✅ Reactive programming with Spring WebFlux
- ✅ JWT authentication with Redis token storage
- ✅ PostgreSQL with R2DBC for reactive database access
- ✅ Redis for session management and caching
- ✅ Docker Compose setup for local development
- ✅ Flyway database migrations
- ✅ Input validation
- ✅ Global exception handling
- ✅ Actuator endpoints for monitoring
- ✅ Postman collection for API testing

## Technology Stack

- Java 21
- Spring Boot 3.5.4
- Spring WebFlux (Reactive)
- Spring Security with JWT
- Spring Data R2DBC
- PostgreSQL
- Redis
- Flyway
- MapStruct
- Lombok
- Docker & Docker Compose

## Prerequisites

- Java 21+
- Maven 3.8+
- Docker & Docker Compose
- Make (optional, for using Makefile commands)

## Quick Start

### 1. Start Infrastructure

```bash
# Using Make
make up

# Or using Docker Compose directly
docker-compose up -d postgres redis
```

### 2. Run the Application

```bash
# Using Make with Docker profile
make run-app

# Or using Maven directly
./mvnw spring-boot:run -Dspring-boot.run.profiles=docker
```

The application will start on http://localhost:8080

### 3. Test the API

Import the Postman collection from `reactive-template.postman_collection.json` and environment from `reactive-template.postman_environment.json`.

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register a new user
- `POST /api/auth/login` - Login (returns JWT token)
- `POST /api/auth/logout` - Logout current session (invalidates token in Redis)
- `POST /api/auth/logout-all` - Logout all sessions (invalidates all user tokens)

### User
- `GET /api/users/me` - Get current user details (requires authentication)

### Health
- `GET /actuator/health` - Application health check

## Security Features

### JWT Token Management
- Tokens are stored in Redis using JTI (JWT ID) as the key
- Each token has a unique JTI (UUID) for enhanced security
- Supports multiple sessions per user (different devices)
- Token validation checks both JWT signature and Redis storage
- Logout immediately invalidates specific token
- Logout-all invalidates all user sessions
- Configurable token expiration (default: 24 hours)

### Password Security
- Passwords are hashed using BCrypt
- Password validation during login is non-blocking

## Configuration

### Application Profiles

- **default** - H2 in-memory database for testing
- **docker** - PostgreSQL and Redis configuration

### Environment Variables

See `.env.example` for all available environment variables.

Key configurations:
- `JWT_SECRET` - Secret key for JWT signing
- `JWT_EXPIRATION_MS` - Token expiration in milliseconds
- `POSTGRES_*` - PostgreSQL connection settings
- `REDIS_*` - Redis connection settings

## Development

### Project Structure

```
src/
├── main/
│   ├── java/com/example/reactivetemplate/
│   │   ├── config/         # Security, Redis, and app configuration
│   │   ├── controller/     # REST endpoints
│   │   ├── dto/           # Data Transfer Objects
│   │   ├── exception/      # Custom exceptions and handlers
│   │   ├── mapper/        # MapStruct mappers
│   │   ├── model/         # Database entities
│   │   ├── repository/    # R2DBC repositories
│   │   ├── service/       # Business logic
│   │   └── util/          # Utility classes
│   └── resources/
│       ├── db/migration/   # Flyway migrations
│       └── application*.properties
```

### Database Migrations

Flyway migrations are located in `src/main/resources/db/migration/`:
- `V1__Initial_schema.sql` - H2 schema
- `V1__Initial_schema_postgresql.sql` - PostgreSQL schema

### Testing

```bash
# Run tests
./mvnw test

# Run tests with coverage
./mvnw test jacoco:report
```

## Docker Commands

```bash
# Start all services
make up-all

# View logs
make logs

# Connect to PostgreSQL
make postgres-cli

# Connect to Redis
make redis-cli

# Stop all services
make down

# Remove all data
make down-volumes
```

## Production Considerations

1. **Security**
   - Change default passwords and JWT secret
   - Use environment variables for sensitive data
   - Enable HTTPS
   - Configure CORS properly

2. **Performance**
   - Adjust connection pool sizes
   - Configure Redis memory limits
   - Add database indexes as needed
   - Enable response compression

3. **Monitoring**
   - Configure proper logging levels
   - Enable additional Actuator endpoints
   - Set up metrics collection (Prometheus/Grafana)
   - Add distributed tracing

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License.