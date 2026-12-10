Execution Instructions:
To run this program you must sign into lectura.

This program is dependent on JDBC to interact with the database, and its classpath must be specified
during execution. You may use your own classpath for JDBC but lectura has an accessible classpath.

Once you have logged in and have access to the files, you may compile Program4.java as

javac Program4.java

you may then run the program with

java -cp .:/usr/lib/oracle/19.8/client64/lib/ojdbc8.jar Prog4.java <username> <password>

where username and password are optional arguments, if not supplied they will default to known accepted credentials. 

The execution line is also using lectura's version of JDBC, you may supply your own if needed.

Once the program has begun you will be able to repeatedly select any of the functionalities. 






Workload Distribution:
Justin Falcon - Conceptual Design, Final ER Diagram, Normalization Analysis, Query Description, Working java skeleton, and half the functionalities.
Joe Grimes -  Table creation script, making sample data, half the functionalities, documentation.
Collaborative:  Entity-Relationship design, Trigger configuration
