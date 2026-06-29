# ═══════════════════════════════════════════════════════════════
# Community Hero — Multi-Stage Dockerfile
# Stage 1: Build React frontend
# Stage 2: Build Spring Boot backend
# Stage 3: Minimal runtime (distroless)
# ═══════════════════════════════════════════════════════════════

# ─── Stage 1: Frontend Build ──────────────────────────────────
FROM node:20-alpine AS frontend-builder

WORKDIR /app/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --production=false
COPY frontend/ ./
RUN npm run build

# ─── Stage 2: Backend Build ──────────────────────────────────
FROM maven:3.9-eclipse-temurin-21 AS backend-builder

WORKDIR /app/backend
# Cache dependencies first (layer optimization)
COPY backend/pom.xml ./
RUN mvn dependency:go-offline -B

# Copy source and build
COPY backend/src ./src

# Copy frontend build output into Spring Boot static resources
COPY --from=frontend-builder /app/frontend/dist ./src/main/resources/static

RUN mvn package -DskipTests -B && \
    java -Djarmode=layertools -jar target/*.jar extract --destination /app/layers

# ─── Stage 3: Runtime ────────────────────────────────────────
FROM gcr.io/distroless/java21-debian12

LABEL maintainer="Community Hero Team"
LABEL description="Hyperlocal Problem Solver — Civic Tech Platform"

WORKDIR /app

# Copy Spring Boot layers (optimized caching)
COPY --from=backend-builder /app/layers/dependencies/ ./
COPY --from=backend-builder /app/layers/spring-boot-loader/ ./
COPY --from=backend-builder /app/layers/snapshot-dependencies/ ./
COPY --from=backend-builder /app/layers/application/ ./

# Cloud Run uses PORT env variable (default 8080)
ENV PORT=8080
EXPOSE 8080

# JVM tuning for Cloud Run's container memory limits
ENTRYPOINT ["java", \
  "-XX:MaxRAMPercentage=75.0", \
  "-XX:+UseG1GC", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-Dserver.port=${PORT}", \
  "org.springframework.boot.loader.launch.JarLauncher"]
