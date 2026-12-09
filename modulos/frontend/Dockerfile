FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY modulos/frontend/pom.xml modulos/frontend/pom.xml
COPY modulos/frontend/src modulos/frontend/src
RUN mvn -B -f modulos/frontend/pom.xml package -DskipTests
RUN cp modulos/frontend/target/frontend-3.0.0.jar /app.jar
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/* && mkdir -p /app/archivos_privados && chown -R 10001:10001 /app
COPY --from=build /app.jar /app/app.jar
USER 10001:10001
ENTRYPOINT ["java","-jar","/app/app.jar"]
