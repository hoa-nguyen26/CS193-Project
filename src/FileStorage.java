import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class FileStorage {
    private static final String HEADER = "FOOTBALL_MATCH_PLANNER_V1";

    private FileStorage() {
    }

    public static void save(MatchPlanner planner, String filename) throws IOException {
        if (planner == null) {
            throw new IllegalArgumentException("Planner cannot be null.");
        }

        Path destination = getPath(filename).toAbsolutePath();
        Path directory = destination.getParent();
        if (directory == null) {
            throw new IOException("The schedule path must identify a file.");
        }

        ArrayList<Match> matches = planner.getMatches();
        ArrayList<BusyPeriod> busyPeriods = planner.getBusyPeriods();

        // Validate the same entries that will be written before creating the temporary
        // file.
        for (Match match : matches) {
            validateText(match.getTeamOne(), "First team name");
            validateText(match.getTeamTwo(), "Second team name");
        }
        for (BusyPeriod period : busyPeriods) {
            validateText(period.getDescription(), "Busy period description");
        }

        Path temporaryFile = Files.createTempFile(directory, "football-schedule-", ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temporaryFile, StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();

            for (Match match : matches) {
                writer.write("M\t" + match.getTeamOne()
                        + "\t" + match.getTeamTwo()
                        + "\t" + match.getKickoff().toString()
                        + "\t" + match.getDurationMinutes()
                        + "\t" + match.getPriority());
                writer.newLine();
            }

            for (BusyPeriod period : busyPeriods) {
                writer.write("B\t" + period.getDescription()
                        + "\t" + period.getStartTime().toString()
                        + "\t" + period.getEndTime().toString());
                writer.newLine();
            }
        }

        Files.move(temporaryFile, destination, StandardCopyOption.REPLACE_EXISTING);
    }

    public static MatchPlanner load(String filename) throws IOException {
        Path path = getPath(filename);
        BufferedReader reader;

        // Only a missing file at open time counts as an empty schedule.
        try {
            reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
        } catch (NoSuchFileException exception) {
            return new MatchPlanner();
        }

        try (BufferedReader input = reader) {
            if (!HEADER.equals(input.readLine())) {
                throw new IOException("Line 1: Expected header " + HEADER + ".");
            }

            MatchPlanner planner = new MatchPlanner();
            int lineNumber = 2;
            String line;

            while ((line = input.readLine()) != null) {
                readRecord(planner, line, lineNumber);
                lineNumber++;
            }

            return planner;
        }
    }

    private static Path getPath(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("Filename cannot be null or blank.");
        }
        return Path.of(filename);
    }

    private static void validateText(String text, String fieldName) throws IOException {
        if (text.indexOf('\t') >= 0 || text.indexOf('\r') >= 0 || text.indexOf('\n') >= 0) {
            throw new IOException(fieldName + " cannot contain tabs or line breaks.");
        }
    }

    private static void readRecord(MatchPlanner planner, String line, int lineNumber)
            throws IOException {
        // Keep empty trailing fields so they can be validated.
        String[] fields = line.split("\t", -1);
        String errorPrefix = "Line " + lineNumber + ": ";

        try {
            if (fields[0].equals("M")) {
                if (fields.length != 5 && fields.length != 6) {
                    throw new IOException(errorPrefix + "Match records require 5 or 6 fields.");
                }

                LocalDateTime kickoff = LocalDateTime.parse(fields[3]);
                int durationMinutes = Integer.parseInt(fields[4]);

                // Older schedules have no priority field, so use low priority.
                int priority = 1;
                if (fields.length == 6) {
                    try {
                        priority = Integer.parseInt(fields[5]);
                    } catch (NumberFormatException exception) {
                        throw new IOException(
                                errorPrefix + "Match priority must be an integer.", exception);
                    }
                }

                planner.addMatch(new Match(fields[1], fields[2], kickoff, durationMinutes, priority));
            } else if (fields[0].equals("B")) {
                if (fields.length != 4) {
                    throw new IOException(errorPrefix + "Busy period records require 4 fields.");
                }

                LocalDateTime startTime = LocalDateTime.parse(fields[2]);
                LocalDateTime endTime = LocalDateTime.parse(fields[3]);
                planner.addBusyPeriod(new BusyPeriod(fields[1], startTime, endTime));
            } else {
                throw new IOException(errorPrefix + "Expected record type M or B.");
            }
        } catch (DateTimeException exception) {
            throw new IOException(errorPrefix + "Invalid date or time. "
                    + exception.getMessage(), exception);
        } catch (NumberFormatException exception) {
            throw new IOException(errorPrefix + "Match duration must be an integer.", exception);
        } catch (IllegalArgumentException exception) {
            throw new IOException(errorPrefix + "Invalid record data. "
                    + exception.getMessage(), exception);
        }
    }
}