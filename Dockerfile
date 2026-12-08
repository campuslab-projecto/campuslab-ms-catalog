
# ==========================================
# CAMPUSLAB - MICROSERVICIO DE CATALOGO
# Java 17 + Spring Boot 3.2.3
# ==========================================

# ETAPA 1: Compilar la aplicación con Maven
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests

# ETAPA 2: Ejecutar la aplicación
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copiar el JAR generado durante la compilación
COPY --from=build /app/target/campuslab-ms-catalog-0.0.1-SNAPSHOT.jar app.jar

# Puerto de Catálogo
EXPOSE 8087

# Iniciar Spring Boot
ENTRYPOINT ["java", "-jar", "app.jar"]
