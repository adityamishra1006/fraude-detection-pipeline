
# Fraud Detection Pipeline

## Project Overview

A microservices-based fraud detection system that analyzes
financial transactions and generates fraud alerts.

## Services

### Transaction Service
Receives and validates financial transactions.

### Fraud Detection Service
Analyzes transactions using deterministic fraud rules
and calculates risk scores.

### Alert Service
Creates and manages fraud alerts.

### Investigation Service
Uses Spring AI and a vector database to help investigators
understand suspicious transactions and retrieve relevant
fraud rules and historical cases.

## Technology Stack

- Java 21
- Spring Boot
- Apache Kafka
- PostgreSQL
- Redis
- Spring AI
- pgvector
- Maven
- Docker

## Core Principle

Fraud decisions are made by deterministic business rules.
AI assists investigators but does not independently
approve or reject financial transactions.
