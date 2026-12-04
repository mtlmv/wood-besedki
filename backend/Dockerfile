FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY backend/pom.xml ./
COPY backend/src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/*.jar app.jar
RUN groupadd --system --gid 10001 app && useradd --system --uid 10001 --gid app --no-create-home app && mkdir -p /app/data /app/uploads && chown -R app:app /app/data /app/uploads
USER app
EXPOSE 8080
CMD ["java","-XX:MaxRAMPercentage=75.0","-jar","/app/app.jar"]
