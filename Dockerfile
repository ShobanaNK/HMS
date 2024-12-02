FROM openjdk:23.0.1-jdk-slim
WORKDIR /app
COPY ./build/libs/poc-0.0.1-SNAPSHOT.jar /app
EXPOSE 8080
CMD ["java", "-jar", "poc-0.0.1-SNAPSHOT.jar"]