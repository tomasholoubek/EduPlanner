# Použij eclipse-temurin 21 jako základní obraz
FROM eclipse-temurin:21-jdk-jammy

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
