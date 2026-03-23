# CourseMap

A command-line course planner for university students. Tracks prerequisites using a directed graph, suggests valid course orderings with topological sort, calculates GPA, and stores everything in SQLite.

Built this because I got tired of manually checking which courses I could take each semester.

## Features

- **Prerequisite tracking** — directed graph models which courses depend on which
- **Smart suggestions** — topological sort finds a valid order to take all your courses
- **Available courses** — shows what you're eligible to take based on what you've completed
- **GPA calculator** — cumulative and per-semester GPA with weighted credits
- **What-if scenarios** — "what GPA do I need in my remaining credits to graduate with a 3.5?"
- **SQLite persistence** — everything saved to disk, picks up where you left off

## Tech

- Java 17
- SQLite (JDBC)
- Graph algorithms (topological sort via Kahn's algorithm, cycle detection via DFS)
- Prepared statements, try-with-resources

## Build & Run

```
javac -d out src/main/java/coursemap/*.java
java -cp out:lib/sqlite-jdbc.jar coursemap.CourseMap
```

## Example

```
Choose an option: 4

Available courses (prerequisites met):
  COMP2540 - Data Structures (3.0 credits)
  COMP2650 - Computer Architecture (3.0 credits)

Choose an option: 5

Suggested course order:
  1. COMP1000 - Intro to CS
  2. COMP1400 - Intro to Programming
  3. COMP2540 - Data Structures
  4. COMP2650 - Computer Architecture
  5. COMP3150 - Database Systems
  6. COMP3220 - OOP
  7. COMP3300 - Operating Systems
  8. COMP4200 - Mobile App Dev
  9. COMP4990 - Capstone
```
