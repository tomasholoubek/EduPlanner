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

## Základní průchod aplikací

### Krok 1 – Přihlášení jako učitel

1. Otevřít `http://localhost:3000`
2. Přihlásit se jako `teacher` / `password`

### Krok 2 – Úprava tématického plánu

1. V levém menu kliknout na **Plány**
2. Vybrat plán (např. Český jazyk, I. ročník, školní rok 2025/2026)
3. V seznamu verzí kliknout na ikonu tužky u verze ve stavu **Rozpracováno**
4. Upravit obsah plánu (témata, poznámky) a uložit

### Krok 3 – Odeslání ke schválení

1. Na stejné stránce verzí kliknout na ikonu odeslání (šipka) u upravené verze
2. Potvrdit odeslání – verze přejde do stavu **Čeká na schválení**

### Krok 4 – Přihlášení jako ředitel a schválení

1. Odhlásit se (ikona v levém dolním rohu nebo položka **Odhlásit se**)
2. Přihlásit se jako `headmaster` / `password`
3. V levém menu kliknout na **Ke schválení**
4. Najít odeslaný plán a kliknout na ikonu zaškrtnutí – plán je schválen

### Krok 5 – Kurikulum a vygenerování výukového plánu

1. V levém menu kliknout na **Kurikulum**
2. Vybrat školní rok **2025/2026**
3. Zobrazí se přehled všech předmětů a ročníků se stavem schválení
4. Kliknout na **Vygenerovat výukový plán** – stáhne se .tex soubor s kompletním výukovým plánem pro daný rok

> **Tip:** Školní rok 2024/2025 má všechny plány schváleny – lze ho použít pro vygenerování .tex i bez předchozích kroků a pro porovnání verzí.

## Struktura projektu

```
EduPlannerBE/   – Spring Boot backend (Java 21, MongoDB)
EduPlannerFE/   – React frontend (TypeScript)
```
