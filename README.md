# Task Manager — Java Full Stack Project

A live working full-stack task manager built with **Java** on the backend and HTML/CSS/JavaScript on the frontend.

## Features
- REST API: `GET /api/tasks`, `POST /api/tasks`, `PUT /api/tasks/{id}`, `DELETE /api/tasks/{id}`
- Health check: `GET /api/health`
- Web UI to add, view and delete tasks
- In-memory data store with thread-safe concurrent map
- CORS enabled for frontend integration

## Tech Stack
Java 17, Java HTTP Server, REST API, JSON, HTML, CSS, JavaScript

## Run Locally
```bash
javac -d out src/main/java/com/krishna/taskmanager/Main.java
java -cp out com.krishna.taskmanager.Main
```
Open http://localhost:8080

## What I Learned
Building REST endpoints in Java, handling HTTP methods, JSON request/response handling, and connecting a frontend to a Java backend.
