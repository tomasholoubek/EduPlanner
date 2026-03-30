# EduPlanner

Webová aplikace pro tvorbu a správu školních vzdělávacích plánů.

## Požadavky

- [Docker](https://www.docker.com/) a Docker Compose
- [Node.js](https://nodejs.org/) (pro frontend)

## Spuštění

### Backend

```bash
cd EduPlannerBE
docker-compose up
```

Backend poběží na `http://localhost:8080`.

### Frontend

```bash
cd EduPlannerFE/my-app
npm install
npm start
```

Frontend poběží na `http://localhost:3000`.

## Struktura projektu

```
EduPlannerBE/   – Spring Boot backend (Java 21, MongoDB)
EduPlannerFE/   – React frontend (TypeScript)
```
