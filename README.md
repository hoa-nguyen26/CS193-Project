# Football Match Planner

A Java terminal application that helps football fans organize matches around classes, studying, and other activities.

## The Problem

Football matches can overlap with classes, schoolwork, personal activities, or other matches. Football Match Planner helps users organize these schedules, identify conflicts, and keep track of upcoming matches.

## MVP Scope

- Manually add, edit, delete, and list matches and busy periods.
- Detect conflicts between matches and between matches and personal activities.
- Display upcoming matches chronologically with conflict information.
- Save and load schedule data from a plain-text file.
- Interact through a terminal menu.

## How It Works

The program loads the saved schedule at startup and displays a repeating terminal menu. Users enter matches and busy periods, then view, edit, or delete entries and check for conflicts.

- `Main.java` handles terminal input, menu choices, validation messages, and displayed results.
- `Match.java` represents a match with two teams, a kickoff time, and an estimated duration.
- `BusyPeriod.java` represents a personal activity with a description, start time, and end time.
- `MatchPlanner.java` manages entries in separate ArrayLists, sorts matches, finds upcoming matches, and detects conflicts.
- `FileStorage.java` reads and writes schedule data.
![Football Match Planner System Diagram](System%20Diagram.png)

### Scheduling Rules

- All entries use the same local time zone.
- Back-to-back entries do not count as conflicts.
- Conflicting entries are allowed so users can review and adjust them.
- Upcoming matches include matches whose kickoff is at or after the current time.
- Entry numbers refer to positions in the original lists and may change after deletion.

## Tech Stack

- **Language:** Java 25 or later
- **Terminal output:** `java.lang.IO`
- **Collections and input:** `java.util.ArrayList` and `java.util.Scanner`
- **Date and time:** `java.time` and `java.time.format`
- **File storage:** `java.io` and `java.nio.file`
- **Data format:** UTF-8 plain text with tab-separated records
- **Version control:** Git and GitHub

The application uses the Java standard library and does not require external libraries to compile or run. JUnit is planned for tests and is not required to run the application.

## Setup and Run

### Requirements

1. Install a Java Development Kit (JDK), version 25 or later.
2. Install Git.
3. Ensure the Java and Git commands are available in your terminal.

Open a new terminal and verify:

```text
java -version
javac -version
git --version
```

Both `java` and `javac` must report version 25 or later.

### Clone the Repository

```text
git clone https://github.com/hoa-nguyen26/CS193-Project.git
cd CS193-Project
```

### Compile

From the repository root, run:

```text
javac -d out src/*.java
```

### Start the Application

```text
java -cp out Main
```

These commands can be run in the VS Code terminal. Keep the terminal in the repository root so the program consistently uses the same schedule file.

After changing source code, compile again before restarting the application.

## Using the Application

The menu provides these options:

```text
1. Add a match
2. Add a busy period
3. List all matches
4. List all busy periods
5. Edit a match
6. Edit a busy period
7. Delete a match
8. Delete a busy period
9. View upcoming matches
10. View match conflicts
11. Save schedule
12. Save and exit
```

Enter dates and times in this format:

```text
yyyy-MM-dd HH:mm
```

For example:

```text
2026-12-01 14:30
```
When adding or editing a match, enter 1 for Low priority or 2 for High priority. To see a recommendation, choose option 10 and select a match that overlaps another match. The planner recommends the match with higher priority or reports a tie if both have the same priority.

Match duration must be a positive integer. A busy period must end after it starts. Team names and activity descriptions cannot be blank or contain tabs or line breaks.

### Example: Add and List a Match


In an empty schedule, choose option `1` and enter:

```text
First team: Arsenal
Second team: Chelsea
Kickoff (yyyy-MM-dd HH:mm): 2026-12-01 14:30
Duration in minutes: 120
Priority (1 = Low, 2 = High): 1
```

Expected result:

```text
Match added.
  No conflicts
```

Choose option `3` to list the match:

```text
1. Arsenal vs Chelsea | Kickoff: 2026-12-01 14:30 | End: 2026-12-01 16:30 | Duration: 120 minutes
```

### Example: Detect a Conflict

Choose option `2` and add:

```text
Activity description: Study session
Start time (yyyy-MM-dd HH:mm): 2026-12-01 15:00
End time (yyyy-MM-dd HH:mm): 2026-12-01 16:00
```

Then choose option `10` and select match `1`.

Expected conflict output:

```text
Conflicts for match 1:
  Conflict: Busy period 1: Study session
```

For option `9`, use future dates when testing upcoming matches.

## Saving and Loading

The program stores data in `schedule.txt`, relative to the terminal's working directory.

- Data loads automatically at startup.
- If the file does not exist, the program starts with an empty schedule.
- Option `11` saves the current schedule and returns to the menu.
- Option `12` saves and exits.
- Changes are not automatically saved after every add, edit, or delete.
- If saving fails, the program reports the error and allows another attempt.
- If an existing file is malformed, the program reports the error and stops without replacing it.

The file starts with the header `FOOTBALL_MATCH_PLANNER_V1`, followed by tab-separated match and busy-period records. Saving writes to a temporary file before replacing the destination.

To check persistence, add an entry, choose option `12`, restart the program, and list the entries again.

## Project Structure

- `src/Match.java`: Match data and validation
- `src/BusyPeriod.java`: Personal activity data and validation
- `src/MatchPlanner.java`: Schedule management and conflict detection
- `src/FileStorage.java`: Plain-text persistence
- `src/Main.java`: Terminal application
- `tests/`: Directory reserved for unit tests
- `docs/`: Project documentation
- `System Diagram.png`: System diagram
- `Eisenhower Matrix.pdf`: Project priorities
- `out/`: Generated compiled classes

## Roadmap

- [x] Define the project goal and MVP.
- [x] Create the Eisenhower Matrix and initial system diagram.
- [x] Set up the GitHub repository and basic folder structure.
- [x] Implement Match and BusyPeriod with validation.
- [x] Implement adding, editing, deleting, and listing entries.
- [x] Implement chronological sorting and upcoming matches.
- [x] Implement conflict detection.
- [x] Implement plain-text saving and loading.
- [x] Implement the terminal menu and connect the application components.
- [x] Complete manual end-to-end testing.
- [x] Update the system diagram to match the final implementation.
- [x] Implement an additional Schedule-quadrant feature on a separate branch and merge it into main.
- [x] Verify setup instructions using a fresh clone.
- [x] Record the video walkthrough and add its link.

## Future Plans

- Import match schedules from a football API.
- Assign match priorities and suggest which overlapping match to watch.
- Add reminders before selected matches.

## Demo

Video walkthrough link will be added after recording.
