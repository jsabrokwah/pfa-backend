# 💰 Personal Finance Tracker

## Table of Contents
- [About](#about)
- [Features](#features)
- [Architecture Overview](#architecture-overview)
- [Schema Structure](#schema-structure)
- [Technologies Used](#technologies-used)
- [Getting Started](#getting-started)
    - [Prerequisites](#prerequisites)
    - [Installation](#installation)
    - [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Key Implementation Details](#key-implementation-details)
- [Contributing](#contributing)
- [License](#license)
- [Contact](#contact)

## About

This project is a robust Personal Finance Tracker backend application built with Spring Boot. It provides a comprehensive set of APIs to help users manage their income, expenses, recurring bills, budgets, and savings goals (pots). The application focuses on accurate financial tracking, user authentication, and powerful data analysis capabilities.

### Purpose
To empower individuals to gain better control over their finances by offering tools for:

- Recording and categorizing transactions
- Tracking recurring bills and projecting future expenses
- Setting and monitoring budgets
- Managing savings goals


## Features

Here's a list of key features supported by the application's API:

### User Management
- Secure user registration, login, and profile management

### Transaction Tracking
- Record income and expense transactions
- Categorize transactions
- Mark transactions as recurring with specified frequencies (daily, weekly, monthly, annually, etc.)
- Attach transaction images to S3


### Recurring Bills & Projections
- Automatically project upcoming recurring bill instances
- Get summaries of paid recurring bills, total upcoming bills, and bills due soon

### Budget Management
- Create and manage budgets for different categories
- Track spending against budget limits
- Associate color tags with budgets for visual categorization

### Savings Pots (Goals)
- Create and track savings goals (e.g., for a new gadget, vacation)
- Add funds from the main balance to a pot
- Monitor progress towards the target amount
- Automatic pot completion status
- Idempotent fund addition to prevent double-counting

### Additional Features
- **Data Security**: Secure user authentication and authorization (role-based, ownership-based)
- **API Filtering & Pagination**: Robust filtering, sorting, and pagination for transactions and other data

## Architecture Overview

The application follows a layered, n-tier architecture, typical for Spring Boot applications. It's primarily a backend service designed to manage personal finance data, likely consumed by a separate frontend (web or mobile).

- **Presentation/API Layer (Controllers)**: Handles incoming HTTP requests, maps them to service methods, and returns HTTP responses
- **Service Layer (Services)**: Contains the core business logic. Services orchestrate operations, interact with repositories, perform data validation, and apply business rules
- **Persistence/Data Access Layer (Repositories)**: Handles interactions with the database using Spring Data JPA
- **Domain/Entity Layer (Entities)**: Represents the data structure of the application and maps directly to database tables

## Schema Structure

Key tables and their relationships include:

- **users**: Stores user authentication, profile, and current balance
- **categories**: Defines transaction categories (both system-defined and user-customized)
- **color_tags**: Stores predefined color codes and labels for visual tagging
- **transactions**: Records all income and expense transactions, including recurring templates, linked to users and categories
- **budgets**: Manages budget limits per category for each user, tracking max_spending and total_spent
- **pots**: Tracks user-defined savings goals with target and current amounts

### Key Relationships
- **One-to-Many**: User to Transaction, User to Budget, User to Pot
- **Many-to-One**: Transaction to Category, Budget to Category, Budget to ColorTag

## Technologies Used

- **Backend Framework**: Spring Boot 3.x
- **Programming Language**: Java 17+
- **ORM/Persistence**: Spring Data JPA with Hibernate
- **Database**: PostgreSQL (recommended, configurable for others)
- **Cloud Storage**: AWS S3 (for transaction images and user profiles)
- **Dependency Injection**: Spring Framework's IoC Container
- **Boilerplate Reduction**: Lombok
- **Security**: Spring Security (Authentication, Authorization, JWT)
- **API Documentation**: SpringDoc OpenAPI (Swagger UI)
- **Data Types**: java.time (LocalDate, LocalDateTime), java.math.BigDecimal


## Getting Started

Follow these instructions to get a copy of the project up and running on your local machine for development and testing purposes.

### Prerequisites

- Java Development Kit (JDK) 17 or higher
- Maven (for dependency management and building)
- Git (for version control)
- A PostgreSQL database instance
- AWS Account with S3 bucket configured (for image uploads)

### Installation

1. **Clone the repository:**
   ```bash
   git clone <repository_url_here>
   cd personal-finance-tracker
   ```

2. **Configure Database and AWS S3 Connection:**
   Navigate to `src/main/resources/application.properties` (or `application.yml`) and update the following details:

   ```properties
   # Database Configuration
   spring.datasource.url=jdbc:postgresql://localhost:5432/personal_finance_db
   spring.datasource.username=your_db_username
   spring.datasource.password=your_db_password
   spring.jpa.hibernate.ddl-auto=none

   # AWS S3 Configuration
   cloud.aws.region.static=your-aws-region
   # e.g., us-east-1, eu-west-2
   cloud.aws.credentials.access-key=YOUR_AWS_ACCESS_KEY_ID
   cloud.aws.credentials.secret-key=YOUR_AWS_SECRET_ACCESS_KEY
   cloud.aws.s3.bucket-name=your-s3-bucket-name
   ```

   > **Note**: Replace placeholders with your actual database and AWS S3 credentials. Ensure the `personal_finance_db` database exists or create it. Your S3 bucket needs appropriate permissions (e.g., public read if you're using direct URLs, or configure IAM roles for production).

3. **Build the project:**
   ```bash
   mvn clean install
   ```

### Running the Application

After building, you can run the application using Maven:

```bash
mvn spring-boot:run
```

The application will typically start on `http://localhost:8080` (or the port configured in `application.properties`). Flyway will automatically apply any pending database migrations on startup.

## API Documentation

Once the application is running, you can access the interactive API documentation (Swagger UI) at:

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI 3 JSON**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

This documentation provides details on all available endpoints, request/response formats, and allows you to test the APIs directly.

## Key Implementation Details

- **Idempotent Operations**: Implemented mechanisms to prevent duplicate record creation for transactions and fund additions to pots, crucial for handling client-side retries or double-submissions

- **Dynamic Querying**: Leverages Spring Data JPA Specifications for building flexible and reusable database queries based on various filtering criteria

- **Precision for Financial Data**: All monetary values are managed using `java.math.BigDecimal` to ensure accuracy and avoid floating-point arithmetic errors

- **Recurring Bill Projection**: Sophisticated logic to dynamically calculate and project future occurrences of recurring bills, providing insights into upcoming financial commitments

- **Automated Auditing**: Utilizes JPA lifecycle callbacks (`@PrePersist`, `@PreUpdate`) to automatically manage `createdAt` and `updatedAt` timestamps for data auditing

- **Fine-Grained Authorization**: Employs Spring Security's `@PreAuthorize` with custom services to enforce resource ownership, ensuring users can only access or modify their own data

- **External File Storage**: Integrates with AWS S3 for storing transaction images, offloading static file serving from the application server
