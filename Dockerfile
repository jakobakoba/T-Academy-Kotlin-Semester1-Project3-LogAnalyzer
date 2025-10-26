ARG RUNTIME_IMAGE=gradle:9.0-jdk24

FROM ${RUNTIME_IMAGE} as jdk

WORKDIR /app
USER nobody
COPY build/libs/hw-3-log-analyzer-1.0.jar .

ENTRYPOINT ["java", "-jar", "hw-3-log-analyzer-1.0.jar"]
