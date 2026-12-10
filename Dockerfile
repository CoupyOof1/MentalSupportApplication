FROM ubuntu:24.04

# Java + JavaFX + the GUI libraries JavaFX needs
RUN apt-get update && apt-get install -y --no-install-recommends \
    openjdk-21-jdk \
    openjfx \
    libgtk-3-0 libgl1 libxtst6 libxrender1 libxi6 libxxf86vm1 \
    fonts-dejavu \
&& rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy source + CSV files (your code uses relative paths like "src/data.csv",
# so the src folder must sit directly under /app)
COPY src ./src

# Compile all Java files
RUN mkdir out && javac \
    --module-path /usr/share/openjfx/lib \
    --add-modules javafx.controls \
    -d out src/*.java

# Run the app
CMD ["java", \
     "--module-path", "/usr/share/openjfx/lib", \
     "--add-modules", "javafx.controls", \
     "-cp", "out", \
     "Main"]