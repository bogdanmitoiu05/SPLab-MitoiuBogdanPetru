# Stage 1: Build the Angular frontend
#FROM node:22-alpine AS frontend-build
#WORKDIR /app/frontend
#
#COPY Frontend/package*.json ./
#RUN npm install
#COPY Frontend/ ./
#RUN npm run build -- --configuration=production

# Stage 2: Build the Spring Boot backend
FROM mcr.microsoft.com/openjdk/jdk:25-ubuntu AS backend-build
WORKDIR /app/backend
COPY gradlew .
COPY gradle ./gradle
COPY build.gradle settings.gradle ./
COPY src ./src
#COPY --from=frontend-build /app/frontend/dist/EduQuiz/browser ./src/main/resources/static/
RUN chmod +x gradlew && ./gradlew clean bootJar --no-daemon

# Stage 3: Run the combined application
FROM mcr.microsoft.com/openjdk/jdk:25-distroless
WORKDIR /app
COPY --from=backend-build /app/backend/build/libs/*.jar app.jar
EXPOSE 8080
CMD ["-jar", "app.jar"]