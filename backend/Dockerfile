FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY lecture-common/pom.xml lecture-common/
# Copy all module pom.xml files
COPY lecture-gateway/pom.xml lecture-gateway/
COPY lecture-auth/pom.xml lecture-auth/
COPY lecture-user/pom.xml lecture-user/
COPY lecture-lecture/pom.xml lecture-lecture/
COPY lecture-expert/pom.xml lecture-expert/
COPY lecture-enrollment/pom.xml lecture-enrollment/
COPY lecture-review/pom.xml lecture-review/
COPY lecture-statistics/pom.xml lecture-statistics/
COPY lecture-notification/pom.xml lecture-notification/
RUN apk add --no-cache maven && mvn dependency:go-offline -B
COPY . .
RUN mvn clean package -pl ${MODULE} -am -DskipTests -B

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
ARG MODULE
COPY --from=builder /app/${MODULE}/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
