# JVM image. Build first with: ./mvnw package
FROM registry.access.redhat.com/hi/openjdk:latest-runtime

COPY --chown=65532:65532 target/quarkus-app/lib/ /deployments/lib/
COPY --chown=65532:65532 target/quarkus-app/*.jar /deployments/
COPY --chown=65532:65532 target/quarkus-app/app/ /deployments/app/
COPY --chown=65532:65532 target/quarkus-app/quarkus/ /deployments/quarkus/

ENV JAVA_TOOL_OPTIONS="-Dquarkus.http.host=0.0.0.0 -Djava.util.logging.manager=org.jboss.logmanager.LogManager -XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError"
WORKDIR /deployments
EXPOSE 8080
USER 65532
ENTRYPOINT ["java", "-jar", "/deployments/quarkus-run.jar"]
