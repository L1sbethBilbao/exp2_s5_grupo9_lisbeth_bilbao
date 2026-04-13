# Backend Spring Boot (compila con Maven dentro de la imagen).
FROM maven:3.9.9-eclipse-temurin-17-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN apk add --no-cache iptables su-exec \
  && addgroup -S spring && adduser -S spring -G spring
COPY docker/backend-entrypoint.sh /entrypoint.sh
# Windows/OneDrive often stores CRLF; kernel then looks for /bin/sh\r
RUN sed -i 's/\r$//' /entrypoint.sh && chmod +x /entrypoint.sh
COPY --from=build /app/target/*.jar /app/app.jar
RUN chown spring:spring /app/app.jar
EXPOSE 8180
ENTRYPOINT ["/entrypoint.sh"]
