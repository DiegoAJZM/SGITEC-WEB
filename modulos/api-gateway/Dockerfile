FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY modulos/api-gateway/pom.xml modulos/api-gateway/pom.xml
COPY modulos/api-gateway/src modulos/api-gateway/src
RUN mvn -B -f modulos/api-gateway/pom.xml package -DskipTests
RUN cp modulos/api-gateway/target/api-gateway-3.0.0.jar /app.jar
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/* && mkdir -p /app/archivos_privados && chown -R 10001:10001 /app
COPY --from=build /app.jar /app/app.jar
USER 10001:10001
ENTRYPOINT ["java","-jar","/app/app.jar"]
