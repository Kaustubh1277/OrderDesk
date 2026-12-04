# OrderDesk

## Run without Maven

1. Install a JDK and ensure `java` and `javac` are available on `PATH`.
2. Start the MySQL server and check the connection settings in `src/java/com/orderdesk/DBConnection.java`.
3. Run `run.bat` from File Explorer or a terminal.

The launcher compiles the Java sources with `javac` and starts the application
directly. It looks for MySQL Connector/J in `lib/mysql-connector-j.jar`, then
in the local Maven dependency cache; Maven itself is not run. If the driver is
not found, place the Connector/J JAR in the project's `lib` folder with the
name `mysql-connector-j.jar`.
