# ---------- Estágio 1: build do frontend (React/Vite) ----------
FROM node:20-alpine AS frontend
WORKDIR /build
COPY frontend/package*.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ .
RUN npm run build

# ---------- Estágio 2: build do backend (Spring Boot) ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Cache de dependências: só reexecuta se o pom mudar
COPY backend/pom.xml .
RUN mvn -q -B dependency:go-offline

COPY backend/src ./src
# O build do React vira conteúdo estático do jar: o Spring serve a SPA e a API na mesma porta
COPY --from=frontend /build/dist ./src/main/resources/static
RUN mvn -q -B -DskipTests package

# ---------- Estágio 3: runtime ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Roda como usuário sem privilégios
RUN addgroup -S app && adduser -S app -G app
USER app

COPY --from=build /build/target/app.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
