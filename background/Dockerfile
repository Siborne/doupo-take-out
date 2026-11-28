FROM maven:3.8.8-eclipse-temurin-11 AS build
WORKDIR /build

COPY . .
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -s docker/maven-settings.xml -Dmaven.test.skip=true clean package

FROM eclipse-temurin:11-jre
WORKDIR /app

ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-Xms256m -Xmx512m"

COPY --from=build /build/doupo-server/target/*.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -Duser.timezone=Asia/Shanghai -jar /app/app.jar"]
