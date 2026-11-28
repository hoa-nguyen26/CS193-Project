import java.time.LocalDateTime;

public class BusyPeriod {
    private final String description;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;

    public BusyPeriod(String description, LocalDateTime startTime,
                      LocalDateTime endTime) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Activity description is required.");
        }
        if (startTime == null) {
            throw new IllegalArgumentException("Start date and time are required.");
        }
        if (endTime == null) {
            throw new IllegalArgumentException("End date and time are required.");
        }
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("End time must be after start time.");
        }

        this.description = description.strip();
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }
}