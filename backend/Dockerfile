FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
ENV FILE_STORAGE_PATH=/data/filemanager/files
ENV FILE_TEMP_PATH=/data/filemanager/temp
RUN mkdir -p /data/filemanager/files /data/filemanager/temp
COPY --from=build /app/target/filemanager-pro-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
