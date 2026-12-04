# OrderDesk

A Java Swing desktop application for restaurant order, table, billing, and daily sales management backed by MySQL.

## Prerequisites

- **Java JDK 8+** (`java` and `javac` available on `PATH`)
- **MySQL Server** running on `127.0.0.1:3306`
- **MySQL Connector/J** JAR in `lib/mysql-connector-j.jar` or in your local Maven cache (`%USERPROFILE%\.m2\repository\com\mysql\mysql-connector-j\`)

Check your database credentials in [DBConnection.java](src/java/com/orderdesk/DBConnection.java) before running. The database `orderdesk_db`, its tables, and initial sample menu/table records are created automatically on startup.

## How to Run

### Option 1: Using `run.bat` (Recommended)

Double-click `run.bat` or run it from Command Prompt / PowerShell:

```bat
run.bat
```

### Option 2: Compile and Run Manually from Terminal

**Command Prompt (`cmd`):**

```bat
if not exist bin mkdir bin
javac -source 8 -target 8 -cp "%USERPROFILE%\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar" -sourcepath src\java -d bin src\java\com\orderdesk\Main.java
java -cp "bin;%USERPROFILE%\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar" com.orderdesk.Main
```

**PowerShell:**

```powershell
if (!(Test-Path bin)) { New-Item -ItemType Directory -Path bin | Out-Null }
javac -source 8 -target 8 -cp "$env:USERPROFILE\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar" -sourcepath src\java -d bin src\java\com\orderdesk\Main.java
java -cp "bin;$env:USERPROFILE\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar" com.orderdesk.Main
```

*(If you placed the driver in `lib\mysql-connector-j.jar`, replace the Connector/J path above with `lib\mysql-connector-j.jar`.)*

## Features

- **Menu Management:** Add, update, delete, search, and toggle availability of menu items.
- **Table Management:** View free/occupied tables, add new tables, and click any table to start or open its active order.
- **Order Management:** Add or remove items on active table orders with live subtotal calculation.
- **Billing & Payment:** Generate itemized receipts with 5% tax, complete payments (freeing the table), and print bills.
- **Sales Report:** View total sales, completed order count, and a table of paid bills for any selected date.
