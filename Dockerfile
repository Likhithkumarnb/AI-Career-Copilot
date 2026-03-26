# Use Maven with JDK 21 for the build stage
FROM maven:3.9.6-eclipse-temurin-21 as builder

WORKDIR /app
COPY pom.xml ./
COPY src ./src/

# Build a release artifact
RUN mvn package -DskipTests

# Use JDK 21 base image for runtime
FROM eclipse-temurin:21

# Environment variables
ENV S3_BUCKET=${S3_BUCKET}
ENV AWS_ACCESS_KEY_ID=${AWS_ACCESS_KEY_ID}
ENV AWS_SECRET_ACCESS_KEY=${AWS_SECRET_ACCESS_KEY}
ENV S3_REGION=${S3_REGION}
ENV MOUNT_POINT='/var/s3'
ENV S3_ACL='private'
ENV IAM_ROLE='none'
ARG S3FS_VERSION=v1.93

VOLUME /var/s3

# Install s3fs and dependencies
RUN apt-get update && \
    apt-get install -y s3fs wget && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

# Copy and set up the entrypoint script
COPY docker-entrypoint.sh /
RUN chmod +x /docker-entrypoint.sh
ENTRYPOINT ["/docker-entrypoint.sh"]

# Optional: JAVA_HOME is often already set
ENV JAVA_HOME=/opt/java/openjdk

# Copy the built JAR from the builder stage
COPY --from=builder /app/target/lenv*.jar /lenv.jar

# Run the JAR
CMD ["java", "-Dliquibase.secureParsing=false", "-Djava.security.egd=file:/dev/./urandom", "-Djava.awt.headless=true", "-jar", "/lenv.jar"]
