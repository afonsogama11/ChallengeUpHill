Challenge - Afonso Gama
-----------------------

How to build/run
------------------

Note: A .jar with all the dependencies is already provided in the "target" 
directory.

Build instructions:
- Navigate to  the project's root directory (where pom.xml is 
located).
-  Run mvn clean package to clean old builds and package 
the new version

Run instructions:
-  Navigate to the /target folder or use the path directly.
-  Run the jar which includes all dependencies as asked: java -jar target/ServerUpHill-2.0-jar-with-dependencies.jar

EVOLUTION (SINCE THE INTERVIEW 28-01-26)
-----------------------------------------
-  Use of HashMaps:
   In the previous version, nodes were managed using parallel lists, requiring O(n) linear searches to find indices. 
   In Version 2.0, I implemented a HashMap<String, List<Edge>>. 
   This allows for O(1) constant-time lookups, significantly improving 
   performance as the graph grows.

-  Object-Oriented Design:
   I separated the structure (Graph) from the operations (GraphService). 
   This separation of concerns makes the code more maintainable,testable, and aligned design patterns.

- Javadoc Documentation:
  Every class and method has been fully documented using Javadoc standards.


ARCHITECTURE
------------
- SocketServer.java (Main): Manages incoming connections and delegates commands to the right place.
  It handles the thread logic and inactivity timeouts.

- GraphService.java:It runs the Dijkstra algorithm to calculate shortest paths and the closer than.

- Graph.java: It stores nodes and their connections using the new HashMap structure and ensures 
  all operations are thread-safe (synchronized).

- Edge.java: A simple class representing a weighted 
  link between two points.
