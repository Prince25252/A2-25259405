# PROG2004 Assignment 2 - Theme Park Management System

**Author:** Zishuo Wang
**Student ID:** 25259405

## Overview

An object-oriented Java system that models a theme park's staff, visitors,
rides, shows and toilets. The program starts in an interactive text menu;
each menu item demonstrates one part of the assessment.

## Project structure

| File | Responsibility |
|------|----------------|
| `Person.java` | Abstract base: validated numeric ID, name, age |
| `Staff.java` | Park staff with a role; carries out inspections |
| `Visitor.java` | Visitor; `Comparable` by age; equality by ID |
| `Inspectable.java` | Interface for anything staff can inspect |
| `Attraction.java` | Abstract common state/machinery: queue, history, operator, cycles |
| `Ride.java` | Ride: runs only with operator, queue non-empty, not closed |
| `Show.java` | Show: runs with an operator even to an empty house |
| `Restroom.java` | Toilet: inspectable facility that is not an attraction |
| `ThemePark.java` | HashMap of attractions; HashSet of distinct visitors |
| `ParkStorage.java` | CSV backup/restore with missing-file and corrupt-line handling |
| `AssignmentTwo.java` | Main menu and demonstration of Parts 1-8 |

## How to run

### In VS Code (recommended)
1. Install the **Extension Pack for Java** extension.
2. Open this folder in VS Code.
3. Open `src/AssignmentTwo.java` and click **Run** above the `main` method.

### Command line
```
javac -d out src/*.java
java -cp out AssignmentTwo
```
> On Windows PowerShell, if `*.java` is not expanded, list the files
> explicitly or use the VS Code Run button.

## Demonstrated features

- Part 1: staff/visitor modelling, age ordering, same-ID equality
- Part 2: rides, shows, toilets; assign/remove operator; inspection workflow
- Part 3: FIFO waiting line (LinkedList)
- Part 4: visit history (ArrayList), contains, count, two sort orders
- Part 5: cycle operation, refusal reasons, empty-house show
- Part 6: park lookup by ID (HashMap), distinct visitor count (HashSet)
- Part 7: save/restore to a text file; graceful missing/corrupt-file handling
- Part 8: concurrent cycles via a thread pool and an AtomicInteger park total
