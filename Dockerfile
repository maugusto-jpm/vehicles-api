FROM alpine:3.19.0 AS build

ENV GIT_SSH_COMMAND="ssh -o UserKnownHostsFile=/dev/null -o StrictHostKeyChecking=no"

RUN apk add --update openjdk17-jdk maven

WORKDIR /app

COPY . /app

RUN mvn clean package --also-make



FROM alpine:3.19.0

RUN apk add --update openjdk17-jdk

WORKDIR /app

COPY --from=build /app/target/vehicles-api.jar vehicles-api.jar

CMD ["java", "-Dspring.profiles.active=prod", "-jar", "vehicles-api.jar"]
