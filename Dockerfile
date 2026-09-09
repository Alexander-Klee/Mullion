# Build stage
FROM gradle:jdk25-alpine AS build
WORKDIR /app
COPY . .
RUN gradle clean shadowJar --no-daemon

# Runtime stage
FROM gradle:jdk25-alpine
WORKDIR /app
COPY --from=build /app/build/libs/Mullion-all.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]