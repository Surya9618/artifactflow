FROM docker.io/library/node:20-alpine AS frontend-build
WORKDIR /app

COPY package*.json ./
RUN npm ci

COPY index.html ./
COPY vite.config.js ./
COPY public ./public
COPY src ./src
RUN npm run build

FROM docker.io/library/maven:3.9.9-eclipse-temurin-11 AS backend-build
WORKDIR /build

COPY backend/pom.xml backend/pom.xml
RUN mvn -f backend/pom.xml -B dependency:go-offline

COPY backend backend
COPY --from=frontend-build /app/dist backend/src/main/resources/static
RUN mvn -f backend/pom.xml -B clean package -DskipTests

FROM docker.io/library/eclipse-temurin:11-jre-jammy AS runtime
WORKDIR /opt/app

ENV PORT=7000

COPY --from=backend-build /build/backend/target/package-import-backend-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 7000

ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar /opt/app/app.jar"]