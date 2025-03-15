# Použij OpenJDK jako základní obraz
FROM openjdk:23-jdk-slim

# Aktualizace a instalace TeX Live
RUN apt-get update && apt-get install -y texlive-full

# Nastavení pracovního adresáře
WORKDIR /app

# Zkopírování projektu
COPY . .

# Udělení spustitelnosti Maven wrapperu
RUN chmod +x mvnw

# Build a spuštění aplikace
CMD ["./mvnw", "spring-boot:run"]
