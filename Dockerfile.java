FROM openjdk:8

WORKDIR /app

COPY ./java/* /app/

RUN javac Main.java

ENTRYPOINT ["java", "Main"]


