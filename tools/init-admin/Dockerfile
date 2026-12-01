FROM maven:3.8.8-eclipse-temurin-11 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:11-jre

WORKDIR /app

COPY --from=build /app/target/init-admin.jar /app/init-admin.jar

ENTRYPOINT ["java", "-jar", "/app/init-admin.jar"]
