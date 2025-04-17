# HMS

POC using Spring Boot, postgres.

swagger - http://localhost:8080/swagger-ui/index.html 

- To run Unit tests run "./gradlew test" or "./gradlew test --tests com.hms.poc.service.mapper.PatientEntityMapperTest" to run specific test.
- To generate JavaDoc reference for the application run "./gradlew javadoc". The documentations are generated under "docs/javadoc" folder. Start viewing from index.html
- To run integration tests "./gradlew integrationTest" or "./gradlew integrationTest --tests "com.hms.poc.PatientManagementIntegrationTest"

## Development Setup using Gradle

Uses containerised postgres database from spring boot. Prevents external database setup and configuration.
Application requires docker desktop to be running in the system.

In IntelliJ IDEA:
- Open Run > Edit Configurations.
- Click the + button and select Gradle.
- Set the following options:

Name: Run Spring Boot
Gradle project: Select your project.
Tasks: Enter "clean build test bootRun -Pprofile=dev".

## Build and Deployment using docker containers for non-dev envs.
### build and push to local docker registry

#### setup local registry
docker run -d -p 5000:5000 --name registry registry:2

#### build and push image to local registry 

The following will build latest image, tag to a version and push to the registry with a version tag.
- ./gradlew clean build -Pprofile=prod
- docker-compose down
- docker-compose --profile prod build
- docker tag hms-app localhost:5000/hms-app:v2
- docker push localhost:5000/hms-app:v2

### deployment
- update APP_VERSION in .env.prod to required version (v2)
- docker-compose --profile prod --env-file environment/.env.prod up 

The last step pulls the required version of docker image from the registry and starts the application

## Jenkins

Start by -

java -jar jenkins.war --enable-future-java

## Test with Authentication

- Install Keycloak locally using docker.
```
docker run -p 8082:8080 \
  -e KEYCLOAK_ADMIN=admin \
  -e KEYCLOAK_ADMIN_PASSWORD=admin \
  quay.io/keycloak/keycloak:24.0.1 start-dev
```
accessible via http://localhost:8082
- configure realm (HMS).
- configure the client service (hms-sample-client).
- use the client code in https://github.com/ShobanaNK/hms-sample-client to generate the jwt token.
- use the generated token in the API requests via postman/swagger.