## Recipe management System

Application for managing recipes.

### Description
The application allows users to manage the recipes.  allows users adding, updating, removing and
fetching recipes.
users can filter based on:

1. vegeterian or other dishes
2. amount of servings
3. ingrediant
4. Text search within the instructions


API documentation
swagger UI - (http://localhost:8080/swagger-ui/index.html)


### Dependencies

* Spring Boot
* Spring Web
* Spring Data JPA
* Project Lombok
* JUnit
* swaggwr
* Flyway
* PostgreSQL

## points considered for this implementation:

* controller, service, repository layer separate
* validations,
* separation of consern,
* SOLID design pattern,
* API version control (started with V1)
* Exception handling
* returning proper response parameters
* separate CRUD operations
* profiling - dev and prod
* proper logging error messages which can be configured in splunk/`dynatrace
* all error messages in same place - easy to change later
## points to improve:
* implement Oauth authetication
* laod property file from spring cloud config
* databse secrets from key vault config
* docker file uasge for AKS friendly

<br/>
<br/>