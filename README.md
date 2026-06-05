🧠 AI Quiz Generator — Microservices Architecture

An intelligent quiz generation platform powered by Grok AI, built with Spring Boot Microservices, containerized with Docker, and orchestrated with Kubernetes.


📌 Table of Contents

Overview
Architecture
Microservices
Tech Stack
Getting Started
Docker Setup
Kubernetes Deployment
API Endpoints
Project Structure
Contributing


📖 Overview
The AI Quiz Generator is a microservices-based application that uses the Grok AI model to automatically generate quiz questions based on categories. Users can create categories, generate AI-powered questions, and take quizzes — all through a scalable, distributed backend.

🏗️ Architecture
                        ┌─────────────────┐
                        │   API Gateway   │  :8080
                        │  (Port 8080)    │
                        └────────┬────────┘
                                 │
              ┌──────────────────┼──────────────────┐
              │                  │                  │
   ┌──────────▼──────┐  ┌────────▼───────┐  ┌──────▼──────────────┐
   │ Category Service│  │  Quiz Service  │  │ Question Generator  │
   │   (PostgreSQL)  │  │  (PostgreSQL)  │  │   (MongoDB + Grok)  │
   └─────────────────┘  └────────────────┘  └─────────────────────┘
              │                  │                  │
              └──────────────────┼──────────────────┘
                                 │
                        ┌────────▼────────┐
                        │ Service Registry│
                        │    (Eureka)     │
                        └─────────────────┘
                                 │
                        ┌────────▼────────┐
                        │  Config Server  │
                        └─────────────────┘

🔧 Microservices
ServiceDescriptionPortDatabaseAPI GatewayRoutes all incoming requests8080—Service RegistryEureka server for service discovery8761—Config ServerCentralized config management8888—Category ServiceManage quiz categories8081PostgreSQLQuiz ServiceHandle quiz creation & attempts8082PostgreSQLQuestion GeneratorAI-powered question generation via Grok8083MongoDB

🛠️ Tech Stack
LayerTechnologyLanguageJava 21FrameworkSpring Boot 3.xAI ModelGrok AI (xAI)Service DiscoverySpring Cloud EurekaAPI GatewaySpring Cloud GatewayConfigSpring Cloud Config ServerDatabasesPostgreSQL, MongoDBContainerizationDocker, Docker ComposeOrchestrationKubernetesBuild ToolMaven

🚀 Getting Started
Prerequisites

Java 21+
Maven 3.8+
Docker & Docker Compose
kubectl (for Kubernetes)
Grok API Key

Clone the Repository
bashgit clone https://github.com/your-username/ai-quiz-generator.git
cd ai-quiz-generator
Build All Services
bash# Build each service
cd config-server && mvn clean package -DskipTests && cd ..
cd service-registry && mvn clean package -DskipTests && cd ..
cd api-gateway && mvn clean package -DskipTests && cd ..
cd category-service && mvn clean package -DskipTests && cd ..
cd quiz-service && mvn clean package -DskipTests && cd ..
cd question-generator && mvn clean package -DskipTests && cd ..
