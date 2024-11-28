# HMS

POC using Spring Boot, postgres.

swagger - http://localhost:8080/swagger-ui/index.html 

- To run Unit tests run "./gradlew test"
- To generate JavaDoc reference for the application run "./gradlew javadoc". The documentations are generated under "docs/javadoc" folder. Start viewing from index.html

In IntelliJ IDEA:
Go to Run > Edit Configurations.
Select your application and add --spring.profiles.active=dev in the Program arguments field. This would use the embedded postgres using docker.