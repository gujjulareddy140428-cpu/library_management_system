Library desk
============

Run on this computer
--------------------
Double-click run.bat in this folder, or Run_Project.bat in the parent folder.
It starts the project database, compiles Java, starts Tomcat, and opens:
http://localhost:8080/library/

Username: admin
Password: admin123

To stop the project, double-click stop.bat.
To compile without starting servers, double-click build.bat.
The deployable application is dist\library.war.

Configured tools
----------------
Java: C:\Program Files\Java\jdk-27.0.1.1 (already installed).
You can override this by setting JAVA_HOME to another compatible JDK.
Tomcat: .runtime\apache-tomcat-10.1.62 (installed locally for this project).
Database engine: C:\xampp\mysql\bin (existing MariaDB 10.4.32 installation).
Database data: .runtime\mysql-data, separate from XAMPP's default data folder.
Java sources compile with --release 11; no JDK downgrade is needed.

Tomcat listens on 127.0.0.1:8080 and the database on 127.0.0.1:3306.
Keep XAMPP's separate MySQL and Tomcat stopped while using these launchers.
Apache and phpMyAdmin are not required to run the application.
If phpMyAdmin connects to localhost:3306 while this project is running,
it will see this project's database rather than XAMPP's default data folder.

The launcher imports database\library.sql only if library_db does not exist.
Subsequent starts preserve the books, members, and loans you have entered.
Do not manually re-import library.sql over existing data: it drops tables.
Keep .runtime\mysql-data when moving or backing up your project.

NetBeans
--------
Open this folder (the one containing build.xml and nbproject) as a project.
Tomcat 10.1.62 is registered as Apache Tomcat or TomEE (1) on this computer.
Right-click the library project and choose Set as Main Project, then press F6.
Alternatively, right-click library and choose Run.
The -pre-run-deploy target starts and checks the project database automatically;
NetBeans compiles and deploys the Java web application to the registered Tomcat.
The standalone run.bat is not required when using NetBeans.

If NetBeans requests Tomcat Manager authentication, enter the server username
admin and the password you chose when registering Tomcat. This server password
is separate from the Library application's admin / admin123 login.
Use one Tomcat instance at a time. XAMPP's bundled Tomcat 8 is incompatible.
For another computer, register .runtime\apache-tomcat-10.1.62 under Tools > Servers
and select it in library > Properties > Run before running the project.

Troubleshooting
---------------
If a port is already occupied, stop the other server and run run.bat again.
The launcher refuses to import into or stop another MySQL data directory.
Startup details are in .runtime\tomcat-stderr.log and .runtime\mysql-error.log.
All servers run as ordinary user processes; no Windows service is installed.

Late books are fined Rs. 5 per day.
