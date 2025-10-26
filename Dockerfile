FROM openjdk:21-jdk-slim

WORKDIR /app

RUN mkdir -p /app/security
COPY build/libs/inquiry-service-0.0.1-SNAPSHOT.jar app.jar
COPY src/main/resources/security/keystore.p12 /app/security/keystore.p12
COPY src/main/resources/security/truststore.jks /app/security/truststore.jks

#TLS
EXPOSE 18443

ENTRYPOINT ["java", "-jar", "app.jar"]


