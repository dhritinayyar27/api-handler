FROM public.ecr.aws/docker/library/openjdk:22-ea-17-slim-bookworm
# hadolint ignore=DL3008
RUN apt-get update && apt-get install -y --no-install-recommends libfreetype6 fontconfig && rm -rf /var/lib/apt/lists/*
COPY ./target/*.jar /home/app.jar
ENV JAVA_TOOL_OPTIONS="--enable-native-access=ALL-UNNAMED -Djava.awt.headless=true"
CMD ["java","-jar","/home/app.jar"]
