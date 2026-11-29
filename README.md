# Football Match Planner

## Project Goal
Help football fans balance watching matches with classes and schoolwork by identifying scheduling conflicts.

## MVP Scope
- Manually add, edit, and delete matches and busy periods.
- Detect conflicts between matches and between matches and personal activities.
- Display upcoming matches chronologically with conflict indicators.
- Save and load schedule data from a plain-text file.
- Interact through a terminal menu.

## Future Plans
- Import match schedules from a football API.
- Assign match priorities and suggest which overlapping match to watch.
- Add reminders before selected matches.

## Tech Stack
- Java 25 or later
- java.util: ArrayLists for schedule management
- java.time: Date and time handling
- java.io and java.nio.file: UTF-8 plain-text file storage
- JUnit: Planned for unit testing
- Git and GitHub: Version control

## Project Structure
- src/: Java source code
- tests/: Directory reserved for unit tests
- docs/: Project documentation

## Current Status
The data models, schedule management logic, and file storage have been implemented. The terminal application is not yet complete.

### Completed
- Match.java: Stores team names, kickoff time, and duration, validates input, and calculates the end time.
- BusyPeriod.java: Stores an activity description and its start and end times, with input validation.
- MatchPlanner.java: Supports adding, retrieving, editing, and deleting entries, sorting matches, finding upcoming matches, and detecting conflicts.
- FileStorage.java: Saves and loads both entry types in a UTF-8 plain-text file and reports invalid file contents.

### Scheduling Rules
- Back-to-back entries do not count as conflicts.
- Conflicting entries are allowed so the user can review them.
- Upcoming matches include matches that have not started yet.
- All entries use the same local time zone.

### Storage Format
Schedule files use a version header and tab-separated records. Team names and activity descriptions cannot contain tabs or line breaks.

Saving writes to a temporary file before replacing the destination. A missing file loads as an empty schedule, while malformed existing files produce an error.

### Remaining Work
- Implement Main.java with a terminal menu and input validation.
- Connect the menu to MatchPlanner and FileStorage.
- Load data at startup and support saving before exit.
- Add unit tests and complete end-to-end testing.
- Add compile and run instructions.
- Record the final video walkthrough.
