FROM openjdk:23
WORKDIR /app
COPY ./build/libs/poc-0.0.1-SNAPSHOT.jar /app
EXPOSE 8080:8080
ENTRYPOINT ["java", "-Xms512m", "-Xmx1024m", "-jar", "poc-0.0.1-SNAPSHOT.jar"]