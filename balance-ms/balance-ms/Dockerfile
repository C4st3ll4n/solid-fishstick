FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src
COPY aot-jar.properties openapi.properties ./

RUN mvn -B -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /app/target/balance-ms-0.0.2.jar app.jar

EXPOSE 3003

CMD ["java", "-jar", "app.jar"]
