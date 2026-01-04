# ============================================
# Stage 1: Build
# ============================================
FROM eclipse-temurin:21-jdk-jammy AS builder

# Install TeX Live (choose one option based on your needs)
# Option 1: Full TeX Live (4-5 GB, very slow) - uncomment if you need all packages
# RUN apt-get update && apt-get install -y texlive-full && rm -rf /var/lib/apt/lists/*

# Option 2: Basic TeX Live (much smaller and faster) - recommended for most use cases
RUN apt-get update && apt-get install -y \
    texlive-latex-base \
    texlive-fonts-recommended \
    texlive-latex-extra \
    texlive-lang-czechslovak \
    && rm -rf /var/lib/apt/lists/*

# Option 3: No TeX Live (smallest and fastest) - uncomment if you don't need LaTeX in runtime
# RUN apt-get update && apt-get clean && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy Maven wrapper and pom.xml first for better layer caching
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw

# Download dependencies (this layer will be cached if pom.xml doesn't change)
RUN ./mvnw dependency:go-offline -B

# Copy source code and build
COPY src/ src/
RUN ./mvnw clean package -DskipTests -B

# ============================================
# Stage 2: Runtime
# ============================================
FROM eclipse-temurin:21-jre-jammy

# Install TeX Live in runtime if needed (use same option as in builder stage)
# Option 1: Full TeX Live
# RUN apt-get update && apt-get install -y texlive-full && rm -rf /var/lib/apt/lists/*

# Option 2: Basic TeX Live (recommended)
RUN apt-get update && apt-get install -y \
    texlive-latex-base \
    texlive-fonts-recommended \
    texlive-latex-extra \
    texlive-lang-czechslovak \
    curl \
    && rm -rf /var/lib/apt/lists/*

# Option 3: No TeX Live
# RUN apt-get update && apt-get clean && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy only the JAR file from builder stage
COPY --from=builder /app/target/*.jar app.jar

# Create non-root user for security
RUN useradd -r -u 1001 -g root appuser && \
    chown -R appuser:root /app
USER appuser

# Expose application port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]