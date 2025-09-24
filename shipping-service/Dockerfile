FROM maven:3.9.9-amazoncorretto-17 AS build
WORKDIR /workspace
COPY . .
RUN mvn -q -e -DskipTests -pl shipping-service -am clean package

FROM amazoncorretto:17-alpine
WORKDIR /app
COPY --from=build /workspace/shipping-service/target/*.jar app.jar
ENV JAVA_OPTS=""
EXPOSE 8080
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar app.jar"]
