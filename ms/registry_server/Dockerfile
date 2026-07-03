FROM eclipse-temurin:21-jdk-alpine

VOLUME /tmp

# Copia el archivo .jar generado por Spring Boot
# app.jar será el nombre dentro del contenedor
COPY target/registry_server-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]