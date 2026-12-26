# Build stage
FROM maven:3.10.3-eclipse-temurin-21 AS build

COPY src /home/app/src
COPY pom.xml /home/app

COPY docker /home/app/docker

RUN mvn -f /home/app/pom.xml clean package

# Package stage
FROM eclipse-temurin:21.0.13.1_2-jre-alpine-3.24

LABEL org.opencontainers.image.authors="ILM <ilm@omnitrust.com>"

# Pick up Alpine security fixes published after the base image was built.
# A per-run value stops the build cache replaying an upgrade layer made before those fixes existed.
ARG APK_UPGRADE_RUN
RUN apk --no-cache upgrade

# add non root user keystore-entity-provider
RUN addgroup --system --gid 10001 keystore-entity-provider \
 && adduser --system --home /opt/keystore-entity-provider --uid 10001 --ingroup keystore-entity-provider keystore-entity-provider

COPY --from=build /home/app/docker /
COPY --from=build /home/app/target/*.jar /opt/keystore-entity-provider/app.jar

WORKDIR /opt/keystore-entity-provider
# this should be improved, user should defined known_hosts and it will be read-only
RUN mkdir .ssh && touch .ssh/known_hosts && chown keystore-entity-provider: .ssh/known_hosts && chmod 600 .ssh/known_hosts

ENV JDBC_URL=
ENV JDBC_USERNAME=
ENV JDBC_PASSWORD=
ENV DB_SCHEMA=keystore
ENV PORT=8080
ENV JAVA_OPTS=

USER 10001

ENTRYPOINT ["/opt/keystore-entity-provider/entry.sh"]
