./mvnw package -Dcheckstyle.skip=true -DskipTests=true -Djacoco.skip=true

java -jar app/target/app-1.0-SNAPSHOT-jar-with-dependencies.jar --engine aoc --problem $1