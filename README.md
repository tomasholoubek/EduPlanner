# EduPlanner

Webová aplikace pro tvorbu a správu školních vzdělávacích plánů (tématických plánů). Umožňuje učitelům sestavovat tématické plány pro jednotlivé předměty a ročníky, řediteli schvalovat nebo zamítat navržené plány a správci spravovat uživatele a předměty. Aplikace podporuje verzování plánů a jejich porovnávání napříč školními roky.

## Požadavky

- [Docker](https://www.docker.com/) a Docker Compose (pro backend)
- [Node.js](https://nodejs.org/) 18 nebo novější (pro frontend)

## Spuštění

### Backend (Docker Compose)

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

## Přihlašovací údaje testovacích účtů

Všechny účty používají stejné heslo: **`password`**

| Uživatelské jméno | Heslo      | Role       | Jméno                    |
|-------------------|------------|------------|--------------------------|
| `admin`           | `password` | Správce    | Ing. Jan Novák           |
| `headmaster`      | `password` | Ředitel    | Mgr. Marie Horáková      |
| `teacher`         | `password` | Učitel     | Mgr. Petra Svobodová     |
| `teacher2`        | `password` | Učitel     | Mgr. Tomáš Dvořák        |
| `teacher3`        | `password` | Učitel     | Mgr. Lenka Procházková   |
| `teacher4`        | `password` | Učitel     | Ing. Martin Krejčí       |

## Stav dat po spuštění

Po spuštění aplikace jsou v databázi automaticky načtena ukázková data:

**Předměty:** Český jazyk, Dějepis, Zeměpis, Tělocvik, Biologie, Matematika

**Školní rok 2024/2025** – plány jsou kompletně připraveny a schváleny. Slouží jako referenční data pro porovnávání verzí.

**Školní rok 2025/2026** – plány jsou ve stavu rozpracováno (DRAFT) nebo čeká na schválení (PENDING). Tento rok je aktivním pracovním rokem aplikace.

## Struktura projektu

```
EduPlannerBE/   – Spring Boot backend (Java 21, MongoDB)
EduPlannerFE/   – React frontend (TypeScript)
```
