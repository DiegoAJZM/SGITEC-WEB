FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY modulos/sgitec-comun/pom.xml modulos/sgitec-comun/pom.xml
COPY modulos/sgitec-comun/src modulos/sgitec-comun/src
RUN mvn -B -f modulos/sgitec-comun/pom.xml install -DskipTests
COPY modulos/ms-incidencias/pom.xml modulos/ms-incidencias/pom.xml
COPY modulos/ms-incidencias/src modulos/ms-incidencias/src
RUN mvn -B -f modulos/ms-incidencias/pom.xml package -DskipTests
RUN cp modulos/ms-incidencias/target/ms-incidencias-3.0.0.jar /app.jar
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/* && mkdir -p /app/archivos_privados && chown -R 10001:10001 /app
COPY --from=build /app.jar /app/app.jar
USER 10001:10001
ENTRYPOINT ["java","-jar","/app/app.jar"]
