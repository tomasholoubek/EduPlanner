# EduPlanner – Backend

Spring Boot aplikace s MongoDB a JWT autentizací.

## Požadavky

- [Docker](https://www.docker.com/) a Docker Compose

## Spuštění

```bash
docker-compose up
```

Spustí MongoDB i aplikaci. Backend poběží na `http://localhost:8080`.

Swagger UI je dostupné na `http://localhost:8080/swagger-ui.html`.

## Vývoj (bez Dockeru)

Pokud chcete spouštět aplikaci přímo (např. z IDE), spusťte nejdřív pouze MongoDB:

```bash
docker-compose up mongodb -d
```

Pak upravte `application.yaml` — změňte MongoDB URI z `mongodb` na `localhost`:

```yaml
spring.data.mongodb.uri: mongodb://rootuser:rootpass@localhost:27017/eduplanner?authSource=admin
```

Spuštění aplikace:

```bash
./mvnw spring-boot:run
```

## Požadavky pro vývoj

- Java 21
- Maven (nebo použij přiložený `./mvnw`)
