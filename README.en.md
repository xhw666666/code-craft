# AI Code Generator

This is an AI-based code generation system capable of generating website code from user-provided prompts and deploying applications. The system includes comprehensive features such as user management, application management, and conversation history tracking.

## Features

### User Features
- User registration, login, and logout
- Create, edit, and delete personal applications
- Interact with AI to generate website code
- View and manage personal conversation history
- Deploy generated applications

### Administrator Features
- Manage all users
- Manage all applications
- Manage all conversation history
- View system health status

## Technical Architecture

The system adopts a microservices architecture. The primary technology stack includes:
- Spring Boot as the backend framework
- MyBatis Plus as the ORM framework
- MySQL as the database
- Redis as the caching solution
- Vue.js as the frontend framework
- Knife4j as the API documentation tool

## Module Description

### Application Management Module
Provides functions for creating, reading, updating, and deleting applications. Supports regular users managing their own applications and administrators managing all applications.

### Conversation History Module
Records user interactions with the AI. Supports paginated querying and management by application.

### Code Generation Module
Integrates AI models to generate website code based on user prompts. Supports generating single-file and multi-file HTML code.

### Deployment Module
Deploys the generated code as accessible websites and provides access links.

## API Documentation
The system uses Knife4j to generate API documentation. The access URL is `/doc.html`.

## Development Environment Setup

### Backend
- Java 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+

### Frontend
- Node.js 18+
- npm 8+

## Contribution Guide
Contributions are welcome! Please follow these steps:
1. Fork the project
2. Create a new branch
3. Commit your changes
4. Create a Pull Request

## License
This project is licensed under the MIT License.