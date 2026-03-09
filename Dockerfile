FROM eclipse-temurin:21-jdk-alpine
VOLUME /tmp
EXPOSE 8080
COPY target/cinemas-0.1.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
