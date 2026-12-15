# Library Management System

A Java console application for the Advanced Software Design course project.

## Repository
https://github.com/jebrilabed/library-management-system-asd

## Windows scripts
`compile.bat` compiles the sources into the `out` folder, and `run.bat` starts the application (it compiles first if `out` is missing).
`test.bat` runs the 14 tests with Maven, or with a `junit-platform-console-standalone` jar placed in the project folder if Maven is not installed.

## Requirements
- JDK 17 or newer
- Maven 3.9 or newer (only needed for the tests and the jar)

## Build, test and run
    mvn package
    java -jar target/library-system-1.0.jar

Without Maven:

    javac -d out $(find src/main -name "*.java")
    java -cp out library.App

On Windows PowerShell:

    javac -d out (Get-ChildItem -Recurse src/main -Filter *.java).FullName
    java -cp out library.App

## Run the tests
With Maven: `mvn test`

Without Maven (macOS or Linux): download `junit-platform-console-standalone` (a single jar)
from Maven Central into the project folder, then:

    JUNIT=$(ls junit-platform-console-standalone*.jar)
    javac -d out-test -cp "$JUNIT" $(find src -name "*.java")
    java -jar "$JUNIT" execute -cp out-test --scan-classpath

Expected: 14 tests successful, 0 failed.


## Try it
Members: M1 Sara (student), M2 Omar (regular), M3 Lina (regular, payment always fails).
Items: B1, B2, B3 (books), D1 (DVD), G1 (magazine).

1. Log in as M2, borrow B1, log out.
2. Log in as M1, reserve B1, log out.
3. As librarian, advance the date 16 days.
4. Log in as M2, return B1, then pay the fine.
5. Log in as M1, read your messages, then borrow B1.

Data is kept in memory and is lost on exit.

## Where the patterns are
| Pattern | Package | Main classes |
| --- | --- | --- |
| Strategy | strategy | FineStrategy and three rules |
| Observer | observer | LibraryEventPublisher and three observers |
| Command | command | LibraryCommand, CommandHistory, four commands |
| Decorator | decorator | LoanPlan, LoanPlanDecorator, three add-ons |
| Adapter | adapter | PaymentProcessor, LegacyPayAdapter, LegacyPayGateway |
