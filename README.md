# HMS

POC using Spring Boot, postgres.

swagger - http://localhost:8080/swagger-ui/index.html 

- To run Unit tests run "./gradlew test"
- To generate JavaDoc reference for the application run "./gradlew javadoc". The documentations are generated under "docs/javadoc" folder. Start viewing from index.html

In IntelliJ IDEA:
- Open Run > Edit Configurations.
- Click the + button and select Gradle.
- Set the following options:

Name: Run Spring Boot
Gradle project: Select your project.
Tasks: Enter "clean build test bootRun -Pprofile=dev".


./gradlew clean build test bootRun -Pprofile=dev

poc-0.0.1-SNAPSHOT