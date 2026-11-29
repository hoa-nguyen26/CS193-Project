import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;
public class Main {
    private static final String SCHEDULE_FILE = "schedule.txt";
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);
    public static void main(String[] args) {
        IO.println("Football Match Planner");
        IO.println("Schedule file: " + SCHEDULE_FILE
                + " (relative to the working directory).");

        MatchPlanner planner;
        try {
            planner = FileStorage.load(SCHEDULE_FILE);
        } catch (IOException exception) {
            IO.println("Could not load " + SCHEDULE_FILE + ": "
                    + exception.getMessage());
            return;
        }
        try (Scanner scanner = new Scanner(System.in)) {
            runMenu(scanner, planner);
        } catch (NoSuchElementException exception) {
            // nextLine throws at EOF, including during an unfinished edit.
            IO.println("\nInput ended. Saving the schedule before exit.");
            saveSchedule(planner);
        }
    }
    private static void runMenu(Scanner scanner, MatchPlanner planner) {
        while (true) {
            IO.println("\n1. Add a match"
                    + "\n2. Add a busy period"
                    + "\n3. List all matches"
                    + "\n4. List all busy periods"
                    + "\n5. Edit a match"
                    + "\n6. Edit a busy period"
                    + "\n7. Delete a match"
                    + "\n8. Delete a busy period"
                    + "\n9. View upcoming matches"
                    + "\n10. View match conflicts"
                    + "\n11. Save schedule"
                    + "\n12. Save and exit");
            int choice = readInteger(scanner, "Choose an option: ");
            try {
                switch (choice) {
                    case 1:
                    case 5:
                        addOrEditMatch(scanner, planner, choice == 5);
                        break;
                    case 2:
                    case 6:
                        addOrEditBusyPeriod(scanner, planner, choice == 6);
                        break;
                    case 3:
                        listMatches(planner.getMatches());
                        break;
                    case 4:
                        listBusyPeriods(planner.getBusyPeriods());
                        break;
                    case 7:
                    case 8:
                        deleteEntry(scanner, planner, choice == 7);
                        break;
                    case 9:
                        showUpcomingMatches(planner);
                        break;
                    case 10:
                        int number = selectEntry(scanner, planner, true);
                        if (number > 0) {
                            showConflicts(planner, planner.getMatch(number));
                        }
                        break;
                    case 11:
                    case 12:
                        boolean saved = saveSchedule(planner);
                        if (choice == 12 && saved) {
                            return;
                        }
                        break;
                    default:
                        IO.println("Choose a menu option from 1 to 12.");
                }
            } catch (IllegalArgumentException | DateTimeException exception) {
                IO.println("Invalid schedule entry: " + exception.getMessage());
            }
        }
    }
    private static void addOrEditMatch(Scanner scanner, MatchPlanner planner,
            boolean editing) {
        int number = editing ? selectEntry(scanner, planner, true) : 0;
        if (editing && number == 0) {
            return;
        }
        String teamOne = readText(scanner, "First team: ");
        String teamTwo = readText(scanner, "Second team: ");
        LocalDateTime kickoff = readDateTime(scanner, "Kickoff");
        int duration = readInteger(scanner, "Duration in minutes: ");
        int priority = readInteger(scanner, "Priority (1 = Low, 2 = High): ");
        while (priority != 1 && priority != 2) {
            IO.println("Please enter 1 or 2.");
            priority = readInteger(scanner, "Priority (1 = Low, 2 = High): ");
        }

        Match match = new Match(teamOne, teamTwo, kickoff, duration, priority);

        if (editing) {
            planner.updateMatch(number, match);
            IO.println("Match updated.");
        } else {
            planner.addMatch(match);
            IO.println("Match added.");
        }

        showConflicts(planner, match);
    }
    private static void addOrEditBusyPeriod(Scanner scanner, MatchPlanner planner,
            boolean editing) {
        int number = editing ? selectEntry(scanner, planner, false) : 0;
        if (editing && number == 0) {
            return;
        }
        String description = readText(scanner, "Activity description: ");
        LocalDateTime startTime = readDateTime(scanner, "Start time");
        LocalDateTime endTime = readDateTime(scanner, "End time");
        BusyPeriod period = new BusyPeriod(description, startTime, endTime);

        if (editing) {
            planner.updateBusyPeriod(number, period);
            IO.println("Busy period updated.");
        } else {
            planner.addBusyPeriod(period);
            IO.println("Busy period added.");
        }

        for (Match match : planner.getMatches()) {
            if (planner.hasConflict(match)) {
                IO.println("Warning: The schedule contains match conflicts."
                        + " Use option 10 for details.");
                break;
            }
        }
    }
    private static void deleteEntry(Scanner scanner, MatchPlanner planner, boolean isMatch) {
        int number = selectEntry(scanner, planner, isMatch);
        if (number == 0) {
            return;
        }

        String entryType = isMatch ? "match" : "busy period";
        while (true) {
            IO.print("Delete " + entryType + " " + number + "? (yes/no): ");
            String answer = scanner.nextLine().strip();

            if (answer.equalsIgnoreCase("yes") || answer.equalsIgnoreCase("y")) {
                if (isMatch) {
                    planner.deleteMatch(number);
                } else {
                    planner.deleteBusyPeriod(number);
                }
                IO.println("Entry deleted.");
                return;
            }
            if (answer.equalsIgnoreCase("no") || answer.equalsIgnoreCase("n")) {
                IO.println("Deletion canceled.");
                return;
            }
            IO.println("Enter yes or no.");
        }
    }
    private static int selectEntry(Scanner scanner, MatchPlanner planner, boolean isMatch) {
        int count;
        if (isMatch) {
            ArrayList<Match> matches = planner.getMatches();
            listMatches(matches);
            count = matches.size();
        } else {
            ArrayList<BusyPeriod> periods = planner.getBusyPeriods();
            listBusyPeriods(periods);
            count = periods.size();
        }

        while (count > 0) {
            int number = readInteger(scanner, "Entry number (1-" + count + "): ");
            if (number >= 1 && number <= count) {
                return number;
            }
            IO.println("Choose a number from the list.");
        }

        return 0; // There were no entries to select.
    }
    private static void listMatches(ArrayList<Match> matches) {
        if (matches.isEmpty()) {
            IO.println("No matches in the schedule.");
        }

        for (int i = 0; i < matches.size(); i++) {
            IO.print((i + 1) + ". ");
            printMatch(matches.get(i));
        }
    }
    private static void printMatch(Match match) {
        IO.println(match.getTeamOne() + " vs " + match.getTeamTwo()
                + " | Kickoff: " + match.getKickoff().format(DATE_TIME_FORMAT)
                + " | End: " + match.getEndTime().format(DATE_TIME_FORMAT)
                + " | Duration: " + match.getDurationMinutes() + " minutes");
    }
    private static void listBusyPeriods(ArrayList<BusyPeriod> periods) {
        if (periods.isEmpty()) {
            IO.println("No busy periods in the schedule.");
        }

        for (int i = 0; i < periods.size(); i++) {
            BusyPeriod period = periods.get(i);
            IO.println((i + 1) + ". " + period.getDescription()
                    + " | Start: " + period.getStartTime().format(DATE_TIME_FORMAT)
                    + " | End: " + period.getEndTime().format(DATE_TIME_FORMAT));
        }
    }
    private static void showUpcomingMatches(MatchPlanner planner) {
        ArrayList<Match> upcoming = planner.getUpcomingMatches(LocalDateTime.now());
        if (upcoming.isEmpty()) {
            IO.println("No upcoming matches.");
        }
        for (Match match : upcoming) {
            printMatch(match);
            showConflicts(planner, match);
        }
    }
    private static void showConflicts(MatchPlanner planner, Match match) {
        ArrayList<String> conflicts = planner.getConflicts(match);
        if (conflicts.isEmpty()) {
            IO.println("  No conflicts");
        }
        for (String conflict : conflicts) {
            IO.println("  Conflict: " + conflict);
        }
    }
    private static String readText(Scanner scanner, String prompt) {
        while (true) {
            IO.print(prompt);
            String text = scanner.nextLine();
            if (!text.isBlank() && !text.contains("\t")) {
                return text.strip();
            }
            IO.println("Enter nonblank text without tabs.");
        }
    }
    private static LocalDateTime readDateTime(Scanner scanner, String label) {
        while (true) {
            IO.print(label + " (yyyy-MM-dd HH:mm): ");
            try {
                return LocalDateTime.parse(scanner.nextLine().strip(), DATE_TIME_FORMAT);
            } catch (DateTimeParseException exception) {
                IO.println("Enter a valid date and time, such as 2026-12-01 14:30.");
            }
        }
    }
    private static int readInteger(Scanner scanner, String prompt) {
        while (true) {
            IO.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().strip());
            } catch (NumberFormatException exception) {
                IO.println("Enter a whole number within the supported integer range.");
            }
        }
    }
    private static boolean saveSchedule(MatchPlanner planner) {
        try {
            FileStorage.save(planner, SCHEDULE_FILE);
            IO.println("Schedule saved to " + SCHEDULE_FILE + ".");
            return true;
        } catch (IOException exception) {
            IO.println("Could not save " + SCHEDULE_FILE + ": "
                    + exception.getMessage());
            return false;
        }
    }
}