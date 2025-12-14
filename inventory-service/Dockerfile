# Usar Java 17 como imagen base
FROM openjdk:17-jdk-slim

# Información del mantenedor
LABEL maintainer="pharmacy-system"
LABEL description="Inventory Service - Sistema de Gestión de Farmacias"

# Directorio de trabajo
WORKDIR /app

# Copiar archivos Maven
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn

# Descargar dependencias
RUN ./mvnw dependency:go-offline -B

# Copiar código fuente
COPY src ./src

# Construir la aplicación
RUN ./mvnw clean package -DskipTests

# Exponer puerto
EXPOSE 8082

# Comando para ejecutar la aplicación
CMD ["java", "-jar", "target/inventory-service-0.0.1-SNAPSHOT.jar"]
