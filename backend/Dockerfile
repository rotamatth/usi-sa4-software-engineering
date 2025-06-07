FROM ${CI_DEPENDENCY_PROXY_GROUP_IMAGE_PREFIX_SLASH}openjdk:21-slim

WORKDIR /banana

EXPOSE 8080

COPY build/libs/lab02-spring-0.0.1-SNAPSHOT.jar /banana/app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]

