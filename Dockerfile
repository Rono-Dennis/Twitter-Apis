
#FROM openjdk:17
FROM eclipse-temurin:17-jre-alpine
ENV TZ=Africa/Nairobi
VOLUME /INTEG/TEST-APIS
EXPOSE 6000
ARG JAR_FILE=target/*.jar
ADD ${JAR_FILE} test-apis.jar
RUN mkdir -p /test-apis
ENTRYPOINT ["java", "-jar", "/test-apis.jar"]










#FROM openjdk:11
#
#ENV KE Africa/Nairobi
#
#WORKDIR /App
#
#LABEL maintainer = "ericmuirurisi@gmail.com"
#
#EXPOSE 8282
#
#ARG JAR_FILE=/target/Integration-service-v2.jar
#
#ADD ${JAR_FILE} Integration-service-v2.jar
#
#RUN mkdir -p /logJicIntegration
#
#ENTRYPOINT ["java","-jar","Integration-service-v2.jar"]
