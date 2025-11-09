# Build war
FROM maven:3.8.7-eclipse-temurin-19-alpine as build
COPY src /home/app/src
COPY pom.xml /home/app
RUN mvn -f /home/app/pom.xml clean package

# Start docker
FROM amazoncorretto:21-alpine
#ADD target/*.jar application.jar
COPY --from=build /home/app/target/*.jar application.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "application.jar"]
