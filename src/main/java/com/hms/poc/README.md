Folder Structure
    -  controller: Handles requests and generate responses. Invokes Service.
    -  service:  Domain/Business logic. Uses repository to get data, perform business operations and returns model objects.
    -  model: contains business entities mapped to database objects and DTOs for data transfer between layers and API response.
    -  repository: For interaction with Database.