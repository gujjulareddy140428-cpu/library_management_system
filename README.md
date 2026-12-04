# Library Management System

A Java web application for managing library books, members, book issues, returns, and overdue fines. The project opens in Apache NetBeans.

## Features

- Librarian login and session-based access control
- Dashboard with library counts
- Add, edit, search, and manage books and members
- Issue and return books, track availability and loan history
- Calculate overdue fines at Rs. 5 per day
- SQL schema and sample records

## Technologies

| Component | Technology |
| --- | --- |
| IDE and build | Apache NetBeans and Apache Ant |
| Backend | Java, Jakarta Servlets, JDBC |
| Pages | JSP, HTML, CSS |
| Server | Apache Tomcat 10.1 |
| Database | MySQL-compatible database; local launcher uses XAMPP MariaDB |
| JDBC driver | MySQL Connector/J, included in `web/WEB-INF/lib` |

## Open the project in NetBeans

1. Clone or download this repository.
2. In NetBeans, choose **File > Open Project** and select the folder containing `build.xml` and `nbproject`.
3. Select an installed JDK under the project properties. Java sources target Java 11.
4. Register Apache Tomcat 10.1 under **Tools > Servers** and select it under **Project Properties > Run**.
5. Complete the database/runtime setup below before pressing **F6**.

Application URL: `http://localhost:8080/library/`

Sample application login: **admin / admin123**. These are demonstration credentials from `database/library.sql`.

## Runtime setup

The existing Windows launchers were configured for the original demonstration computer. Local servers, database records, and private NetBeans settings are intentionally excluded from this repository. A fresh clone needs these prerequisites before it can run:

- Install a JDK and set `JAVA_HOME` to its installation folder. The original fallback is `C:\Program Files\Java\jdk-27.0.1.1`.
- Extract Apache Tomcat 10.1.62 into `.runtime/apache-tomcat-10.1.62` (or update `project.ps1` to match your Tomcat directory).
- Install XAMPP MariaDB at `C:\xampp\mysql`, as expected by `project.ps1`.
- Initialize a dedicated MariaDB data directory at `.runtime/mysql-data` and configure `.runtime/mysql.ini` to use that directory, bind to `127.0.0.1`, and listen on port `3306`. The launcher expects local user `root` with an empty password.
- Configure Tomcat to serve the built web application at `/library`. In NetBeans, select the registered server and the `/library` context path.

The NetBeans build hook invokes `project.ps1 -Action Database`. It verifies that the database belongs to this project's data directory and imports `database/library.sql` only when `library_db` is missing. It will refuse a different server already using port 3306. Stop other MySQL/Tomcat instances using the same ports first.

For a separately managed database instead, adapt the `-pre-run-deploy` target in `build.xml` and the connection settings in `src/java/com/library/db/DBConnection.java`, then import the supplied SQL into an empty demonstration database. **The SQL script drops and recreates its tables; do not import it over data you want to keep.**

`README.txt` contains the original computer's run instructions. This is an educational local demonstration; its sample passwords are stored as plain text.

## Project structure

| Path | Purpose |
| --- | --- |
| `src/java/com/library` | Servlets, models, DAOs, authentication filter, database connection |
| `web` | JSP pages, CSS, deployment configuration, JDBC driver |
| `database/library.sql` | Schema and sample data |
| `nbproject` | Shared NetBeans project configuration |
| `build.xml` | Ant build and NetBeans database startup hook |
| `project.ps1` | Local build, start, stop, and database commands |
| `build.bat`, `run.bat`, `stop.bat` | Windows launchers |
