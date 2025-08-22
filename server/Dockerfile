FROM eclipse-temurin:21-jdk-jammy AS deps
WORKDIR /build
COPY mvnw .
COPY .mvn/ .mvn/
RUN chmod +x mvnw
RUN --mount=type=bind,source=websocket/pom.xml,target=websocket/pom.xml \
    --mount=type=bind,source=logic/pom.xml,target=logic/pom.xml \
    --mount=type=bind,source=logic-interfaces/pom.xml,target=logic-interfaces/pom.xml \
    --mount=type=bind,source=pom.xml,target=pom.xml \
    --mount=type=cache,target=/root/.m2 \
    ./mvnw dependency:go-offline -DskipTests

FROM deps AS build
COPY . .
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw package -DskipTests && \
    mv websocket/target/*.jar websocket/target/app.jar

FROM build AS extract
RUN java -Djarmode=tools -jar websocket/target/app.jar extract --layers --launcher --destination websocket/target/extracted

FROM eclipse-temurin:21-jdk-jammy AS dev
WORKDIR /app
COPY --from=extract /build/websocket/target/extracted/dependencies/ ./
COPY --from=extract /build/websocket/target/extracted/spring-boot-loader/ ./
COPY --from=extract /build/websocket/target/extracted/snapshot-dependencies/ ./
COPY --from=extract /build/websocket/target/extracted/application/ ./
ENV JAVA_TOOL_OPTIONS="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:8000"
EXPOSE 8080 8000
CMD ["java", "org.springframework.boot.loader.launch.JarLauncher"]

FROM eclipse-temurin:21-jre-jammy AS prod
WORKDIR /app
RUN adduser --disabled-password --uid 10001 appuser
USER appuser
COPY --from=extract /build/websocket/target/extracted/dependencies/ ./
COPY --from=extract /build/websocket/target/extracted/spring-boot-loader/ ./
COPY --from=extract /build/websocket/target/extracted/snapshot-dependencies/ ./
COPY --from=extract /build/websocket/target/extracted/application/ ./
EXPOSE 8080
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
