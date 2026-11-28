import java.time.DateTimeException;
import java.time.LocalDateTime;

public class Match {
    private final String teamOne;
    private final String teamTwo;
    private final LocalDateTime kickoff;
    private final int durationMinutes;

    public Match(String teamOne, String teamTwo, LocalDateTime kickoff, int durationMinutes) {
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

        try {
            kickoff.plusMinutes(durationMinutes);
        } catch (DateTimeException exception) {
            throw new IllegalArgumentException("Match end time is outside the supported date range.", exception);
        }

        this.teamOne = teamOne.strip();
        this.teamTwo = teamTwo.strip();
        this.kickoff = kickoff;
        this.durationMinutes = durationMinutes;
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

    public LocalDateTime getEndTime() {
        return kickoff.plusMinutes(durationMinutes);
    }
}