# syntax=docker/dockerfile:1

# Etapa 1: compila la aplicación y separa el jar en capas
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
# Las pruebas necesitan Docker, así que se ejecutan fuera de la imagen
RUN --mount=type=cache,target=/root/.m2 mvn -B -q package -Dmaven.test.skip=true
RUN java -Djarmode=tools -jar target/*.jar extract --layers --launcher --destination extracted

# Etapa 2: imagen final, solo con el JRE y un usuario sin privilegios
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /workspace/extracted/dependencies/ ./
COPY --from=build /workspace/extracted/spring-boot-loader/ ./
COPY --from=build /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/extracted/application/ ./
USER app
EXPOSE 8080
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
HEALTHCHECK --interval=10s --timeout=3s --start-period=60s --retries=5 \
	CMD wget -q -O /dev/null http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
