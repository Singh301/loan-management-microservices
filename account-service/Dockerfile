FROM eclipse-temurin:21-jre-jammy
RUN addgroup --system --gid 10001 app && adduser --system --uid 10001 --gid 10001 app
WORKDIR /app
COPY account-service/target/account-service-1.0.0-SNAPSHOT.jar app.jar
USER 10001:10001
EXPOSE 8089
ENTRYPOINT ["java","-XX:MaxRAMPercentage=65.0","-XX:+ExitOnOutOfMemoryError","-jar","app.jar"]
