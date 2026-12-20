# O Maven compila com Java 21. O cache mantém downloads entre tentativas.
FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src src
# A suíte completa roda no Jenkins. Aqui queremos somente o JAR.
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests package

# A imagem final contém apenas o Java de execução e a aplicação.
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /build/target/*.jar app.jar
# O processo roda com um usuário sem privilégios.
USER 10001:10001
# O consumidor inicia a conexão com Kafka e dispensa porta HTTP.
ENTRYPOINT ["java", "-jar", "app.jar"]
