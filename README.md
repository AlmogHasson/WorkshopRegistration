# Workshop Registration

## Install the course JARs

Use JDK 25 and Apache Maven. The course API JARs are in the repository's `lib` folder.

- `model-2.0.jar`
- `logic-2.0.jar`

Use the instructor-provided `workshop-tester-3.0.jar` for Exercise 3. In PowerShell, open the repository root and adjust `$testerJar` if you saved the file outside Downloads. Install the JARs in Maven's local repository once per computer.

```powershell
mvn install:install-file "-Dfile=lib/model-2.0.jar" "-DgroupId=patmal.workshops" "-DartifactId=model" "-Dversion=2.0" "-Dpackaging=jar" "-DgeneratePom=true"

mvn install:install-file "-Dfile=lib/logic-2.0.jar" "-DgroupId=patmal.workshops" "-DartifactId=logic" "-Dversion=2.0" "-Dpackaging=jar" "-DgeneratePom=true"

$testerJar = "$env:USERPROFILE/Downloads/workshop-tester-3.0.jar"
mvn install:install-file "-Dfile=$testerJar" "-DgroupId=patmal.workshops" "-DartifactId=workshop-tester" "-Dversion=3.0" "-Dpackaging=jar" "-DgeneratePom=true"
```

## Build and verify

```powershell
mvn clean install
```

Maven runs tester 3.0 against `app/target/workshop-cli.jar` during `verify`. A successful test run prints `RESULT: ALL OK`. A failing check fails the build.

Run the CLI demo with the sample CSV to write the three JSON exports.

```powershell
java -jar app/target/workshop-cli.jar app/src/main/resources/students.csv
```
