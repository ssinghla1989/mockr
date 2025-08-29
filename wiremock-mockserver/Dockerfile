FROM eclipse-temurin:17-jre as runtime

WORKDIR /app

ARG JAR_FILE=target/wiremock-mockserver-1.0.0.jar
COPY ${JAR_FILE} app.jar

EXPOSE 8080
ENV MOCK_PORT=8080

ENTRYPOINT ["java","-jar","/app/app.jar"]


