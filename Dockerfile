# ---------------------------------------------------------------------
# MiniMusic RCRDS - imagen unica: frontend Angular + API Spring Boot.
# El build de Angular se copia a /static del backend, asi que el API y
# la interfaz se sirven desde la misma URL (sin CORS).
# ---------------------------------------------------------------------

# 1) Frontend Angular
FROM node:24-alpine AS frontend
WORKDIR /app
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npx ng build --configuration production

# 2) Backend Spring Boot (Java 25)
FROM maven:3.9-eclipse-temurin-25 AS backend
WORKDIR /app
COPY backend/pom.xml ./
RUN mvn -q -B dependency:go-offline
COPY backend/src ./src
COPY --from=frontend /app/dist/frontend/browser ./src/main/resources/static
RUN mvn -q -B -DskipTests package

# 3) Imagen final, solo con el JRE
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=backend /app/target/minimusic.jar app.jar
USER app
# Render (y similares) indican el puerto en la variable PORT
ENV PORT=8080
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
