# assign the light jdk
FROM eclipse-temurin:17-jdk-jammy

# assign directory inside the docker container for located the jar
WORKDIR /work
COPY target/*.jar app.jar

# build
ENTRYPOINT ["java","-jar","app.jar"]
