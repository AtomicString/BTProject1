FROM eclipse-temurin:21.0.7_6-jre
LABEL authors="Adikesavan Dhayalan"

ADD https://raw.githubusercontent.com/vishnubob/wait-for-it/master/wait-for-it.sh /home/wait-for-it
RUN chmod +x /home/wait-for-it
COPY ./target/BTProject1-1.0-SNAPSHOT-jar-with-dependencies.jar /home/btproject.jar

