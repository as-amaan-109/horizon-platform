FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

COPY ../shared/pom.xml ./shared/pom.xml
COPY ../shared/src ./shared/src
COPY pom.xml .
COPY src ./src

RUN apk add --no-cache maven && \
    mvn clean install -DskipTests -pl shared -am && \
    mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN addgroup -g 1000 -S horizon && \
    adduser -u 1000 -S horizon -G horizon

COPY --from=builder /app/target/*.jar app.jar

USER horizon:horizon

EXPOSE 8080

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]