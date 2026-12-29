# Day 7 – Introduction to Microservices

## Exercise 2 – Dependencies Between Modules

- Student Module depends on Department Module to retrieve department information.
- Course Module depends on Department Module to associate courses with departments.
- Marks Module depends on Student Module to retrieve student details.
- Marks Module depends on Course Module to retrieve course information.
- Department Module operates independently.

All modules communicate internally within a single Spring Boot application and use a shared MySQL database.

## Exercise 3 – Monolithic Architecture

The Student Management application follows a monolithic architecture in which Student, Course, Marks and Department modules are integrated into a single Spring Boot application. All modules use Spring Data JPA repositories to access a common MySQL database. The application runs on port 8080 and is deployed as a single unit.

Architecture diagram: screenshots/07-Monolithic-Architecture.png

## Exercise 4 – Monolithic vs Microservices Architecture

| Monolithic Architecture | Microservices Architecture |
|---|---|
| Single integrated application | Multiple independent services |
| Single deployment unit | Independent deployments |
| Usually uses a shared database | Services typically manage their own data |
| Internal method communication | REST API or messaging communication |
| Entire application is scaled | Individual services can be scaled |
| Simpler initial development | More complex initial development |
| Failures may affect the entire application | Failures can be isolated with appropriate design |
| Suitable for smaller applications | Suitable for complex distributed applications |

## Conclusion

The monolithic Student Management application demonstrates how multiple functional modules can operate within a single application. Microservices architecture divides these modules into independently deployable services, improving flexibility and enabling independent scaling while introducing distributed-system complexity.