# EduPlanner – Frontend

React aplikace (TypeScript).

## Požadavky

- [Node.js](https://nodejs.org/)
- Běžící backend na `http://localhost:8080`

## Spuštění

Před spuštěním musí běžet backend na `http://localhost:8080`.

```bash
npm install
```

Vygenerujte API klienta ze schématu backendu:

```bash
npx openapi-generator-cli generate \
  -i http://localhost:8080/api/v3/api-docs \
  -g typescript-fetch \
  -o src/api
```

```bash
npm start
```

Aplikace poběží na `http://localhost:3000`.

## Build

```bash
npm run build
```
