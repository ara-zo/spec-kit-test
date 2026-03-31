# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Spring Boot 4.0.5 web application written in Kotlin, using Gradle (Kotlin DSL) as the build system. Java 17 toolchain. Package: `com.example.speckittest`.

## Build & Development Commands

```bash
# Build
./gradlew build

# Run the application
./gradlew bootRun

# Run all tests
./gradlew test

# Run a single test class
./gradlew test --tests "com.example.speckittest.SpecKitTestApplicationTests"

# Run a single test method
./gradlew test --tests "com.example.speckittest.SpecKitTestApplicationTests.contextLoads"

# Clean build
./gradlew clean build
```

## Tech Stack

- **Kotlin 2.2.21** with Spring plugin (`kotlin("plugin.spring")`)
- **Spring Boot 4.0.5** with WebMVC starter
- **Jackson Kotlin module** for JSON serialization
- **JUnit 5** for testing via `spring-boot-starter-webmvc-test`
- **Gradle 9.4.1** wrapper

## Spec-Kit Integration

This project uses [Spec-Kit](https://github.com/specify) for specification-driven development. Custom Claude Code commands are in `.claude/commands/speckit.*.md` for workflows like `/speckit.specify`, `/speckit.plan`, `/speckit.implement`, `/speckit.tasks`, etc. The `.specify/` directory contains templates, scripts, and project memory for Spec-Kit workflows.

## Active Technologies
- Kotlin 2.2.21 (JDK 17 toolchain) + Spring Boot 4.0.5, Spring WebMVC, Spring Data JPA, Thymeleaf, Jackson Kotlin Module (001-pomodoro-timer)
- H2 Database (인메모리 모드, 파일 모드 전환 가능) (001-pomodoro-timer)

## Recent Changes
- 001-pomodoro-timer: Added Kotlin 2.2.21 (JDK 17 toolchain) + Spring Boot 4.0.5, Spring WebMVC, Spring Data JPA, Thymeleaf, Jackson Kotlin Module
