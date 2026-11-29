import java.time.DateTimeException;
import java.time.LocalDateTime;

public class Match {
    private final String teamOne;
    private final String teamTwo;
    private final LocalDateTime kickoff;
    private final int durationMinutes;
    private final int priority;

    public Match(String teamOne, String teamTwo, LocalDateTime kickoff,
            int durationMinutes) {
        this(teamOne, teamTwo, kickoff, durationMinutes, 1);
    }

    public Match(String teamOne, String teamTwo, LocalDateTime kickoff,
            int durationMinutes, int priority) {
        if (teamOne == null || teamOne.isBlank()) {
            throw new IllegalArgumentException("First team name is required.");
        }
        if (teamTwo == null || teamTwo.isBlank()) {
            throw new IllegalArgumentException("Second team name is required.");
        }
        if (kickoff == null) {
            throw new IllegalArgumentException("Kickoff date and time are required.");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Match duration must be greater than zero.");
        }
        if (priority != 1 && priority != 2) {
            throw new IllegalArgumentException("Priority must be 1 (low) or 2 (high).");
        }

        try {
            kickoff.plusMinutes(durationMinutes);
        } catch (DateTimeException exception) {
            throw new IllegalArgumentException(
                    "Match end time is outside the supported date range.", exception);
        }

        this.teamOne = teamOne.strip();
        this.teamTwo = teamTwo.strip();
        this.kickoff = kickoff;
        this.durationMinutes = durationMinutes;
        this.priority = priority;
    }

    public String getTeamOne() {
        return teamOne;
    }

    public String getTeamTwo() {
        return teamTwo;
    }

    public LocalDateTime getKickoff() {
        return kickoff;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public int getPriority() {
        return priority;
    }

    public LocalDateTime getEndTime() {
        return kickoff.plusMinutes(durationMinutes);
    }
}