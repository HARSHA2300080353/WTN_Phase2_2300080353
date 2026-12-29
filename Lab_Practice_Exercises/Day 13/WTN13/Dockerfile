FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp clean verify
FROM eclipse-temurin:21-jre-jammy
WORKDIR /lab
COPY --from=build /src/registry/target/registry.jar /lab/
COPY --from=build /src/gateway/target/gateway.jar /lab/
COPY --from=build /src/students/target/students.jar /lab/
COPY --from=build /src/courses/target/courses.jar /lab/
COPY --from=build /src/marks/target/marks.jar /lab/
USER 10001
