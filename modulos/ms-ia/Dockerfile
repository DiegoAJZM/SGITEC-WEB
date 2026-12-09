FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY modulos/ms-ia/pom.xml modulos/ms-ia/pom.xml
COPY modulos/ms-ia/src modulos/ms-ia/src
RUN mvn -B -f modulos/ms-ia/pom.xml package -DskipTests
RUN cp modulos/ms-ia/target/ms-ia-3.0.0.jar /app.jar
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/* && mkdir -p /app/archivos_privados && chown -R 10001:10001 /app
COPY --from=build /app.jar /app/app.jar
USER 10001:10001
ENTRYPOINT ["java","-jar","/app/app.jar"]
