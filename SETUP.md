# Backend Development Setup Guide..

Welcome to the Personal Finance backend! This guide will help you get started with development.

### Prerequisites

Before you begin, ensure you have the following installed:
- **Java 17+** (OpenJDK or Oracle JDK)
- **Maven 3.6+** or **Gradle** (depending on project configuration)
- **Docker** and **Docker Compose**
- **Git**
- **IDE**

## Initial Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd backend
```

### 2. Verify Branch Structure

This project uses a three-branch workflow:
- **`dev`** - Development branch for integration testing
- **`staging`** - Pre-production testing environment
- **`prod`** - Production-ready code

```bash
# View all branches
git branch -a

# Switch to dev branch (default working branch)
git checkout dev
git pull origin dev
```

### 3. Docker Setup

The project includes a Dockerfile for containerization. To build and run the application:

```bash
# Build the Docker image
docker build -t backend-app .

# Run the container (adjust port as needed)
docker run -p 8080:8080 backend-app
```

For development with Docker Compose (if available):
```bash
docker-compose up --build
```

### 4. Local Development Setup

#### Option A: Run with Maven
```bash
# Install dependencies
mvn clean install

# Run the application
mvn spring-boot:run
```

#### Option B: Run with Gradle
```bash
# Install dependencies
./gradlew build

# Run the application
./gradlew bootRun
```

## Development Workflow

### 1. Feature Development

Always create feature branches from the `dev` branch:

```bash
# Switch to dev and get latest changes
git checkout dev
git pull origin dev

# Create your feature branch
git checkout -b feature/your-feature-name

# Example: git checkout -b feature/user-authentication
```

### 2. Working on Your Feature

```bash
# Make your changes and commit regularly
git add .
git commit -m "feat: add user authentication endpoint"

**Commit message conventions:**

- `feat:` - New features
- `fix:` - Bug fixes
- `docs:` - Documentation changes
- `style:` - Code style changes
- `refactor:` - Code refactoring
- `test:` - Adding or updating tests

# Push your feature branch
git push origin feature/your-feature-name
```

### 3. Creating a Pull Request

1. **Push your feature branch** to the remote repository
2. **Create a Pull Request** targeting the `dev` branch
3. **Add a descriptive title** and detailed description
4. **Request review** from team members
5. **Ensure all tests pass** and Docker build succeeds

### 4. Pull Request Guidelines

Your PR should include:
- Clear description of changes
- Any breaking changes noted
- Tests for new functionality
- Updated documentation if needed

### 5. After PR Approval

```bash
# Switch back to dev branch
git checkout dev

# Pull the latest changes (including your merged feature)
git pull origin dev

# Delete your local feature branch (optional)
git branch -d feature/your-feature-name

# Delete remote feature branch (optional)
git push origin --delete feature/your-feature-name
```

## Branch Deployment Flow

```
feature/branch → dev → staging → prod
```

- **`dev`**: Integration testing and development
- **`staging`**: Pre-production testing with production-like data
- **`prod`**: Production deployment

## Docker Development Tips

### Building for Different Environments

```bash
# Development build
docker build -t backend-app:dev .

# Staging build
docker build -t backend-app:staging .

# Production build
docker build -t backend-app:prod .
```

### Running with Environment Variables

```bash
# Example with environment variables
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=dev \
  -e DATABASE_URL=jdbc:postgresql://localhost:5432/devdb \
  backend-app:dev
```

## Common Commands

```bash
# Check application status
curl http://localhost:8080/actuator/health

# View application logs
docker logs <container-id>

# Access running container
docker exec -it <container-id> /bin/bash

# Stop all containers
docker-compose down
```

## Troubleshooting

### Port Already in Use
```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>
```

### Docker Issues
```bash
# Clean up Docker resources
docker system prune -a

# Rebuild without cache
docker build --no-cache -t backend-app .
```

### Git Issues
```bash
# Reset local changes
git reset --hard HEAD

# Clean untracked files
git clean -fd
```

## Best Practices

1. **Always work on feature branches** - Never commit directly to `dev`, `staging`, or `prod`
2. **Write meaningful commit messages** - Use conventional commit format
3. **Test your changes** - Ensure tests pass before creating PR
4. **Keep PRs small** - Easier to review and merge
5. **Update documentation** - Keep README and docs current
6. **Use Docker for consistency** - Ensures same environment across team

## Getting Help

- **Technical Issues**: Create an issue in the repository
- **DevOps Questions**: Contact the DevOps team
- **Code Reviews**: Tag relevant team members in PRs

## Environment Configuration

Make sure to configure your local environment variables:

```bash
# Example .env file (create locally, don't commit)
SPRING_PROFILES_ACTIVE=dev
DATABASE_URL=jdbc:postgresql://localhost:5432/backend_dev
JWT_SECRET=your-jwt-secret-key
```

---

Happy coding! 🚀

For questions or issues with this setup, please reach out to the DevOps team or create an issue in the repository.
