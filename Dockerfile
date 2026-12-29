FROM maven:3.9.11-eclipse-temurin-21

WORKDIR /app

COPY . .

RUN mvn clean package -DskipTests

CMD ["java", "-Dorg.jboss.logging.provider=slf4j", "-Dorg.slf4j.simpleLogger.defaultLogLevel=error", "-Dorg.slf4j.simpleLogger.log.org.hibernate=error", "-Dorg.slf4j.simpleLogger.log.org.mongodb.driver=error", "-jar", "target/BolaoDaCopaMundo-1.0-SNAPSHOT.jar"]
