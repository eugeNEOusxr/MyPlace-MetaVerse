# Multi-stage Dockerfile for DQ Dating Skeleton API
# Optimized for production deployment

# Stage 1: Build the application
FROM gradle:8.5-jdk21 AS builder

WORKDIR /app

# Copy Gradle files
COPY build.gradle.kts settings.gradle.kts ./
COPY gradle.properties ./

# Download dependencies (cached layer)
RUN gradle dependencies --no-daemon

# Copy source code
COPY src ./src

# Build the fat JAR
RUN gradle shadowJar --no-daemon

# Stage 2: Runtime image (smaller, production-ready)
FROM openjdk:21-slim

WORKDIR /app

# Install curl for health checks
RUN apt-get update && \
    apt-get install -y curl && \
    rm -rf /var/lib/apt/lists/*

# Create non-root user for security
RUN useradd -m -u 1000 apiuser && \
    chown -R apiuser:apiuser /app

# Copy built JAR from builder stage
COPY --from=builder /app/build/libs/*-all.jar ./app.jar

# Switch to non-root user
USER apiuser

# Expose API port
EXPOSE 8080

# Health check endpoint
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/health || exit 1

# Environment variables (override at runtime)
ENV JAVA_OPTS="-Xmx2g -Xms512m -XX:+UseG1GC"
ENV PORT=8080

# Run the API server
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
