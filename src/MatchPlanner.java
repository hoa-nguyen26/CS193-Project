import java.time.LocalDateTime;
import java.util.ArrayList;

public class MatchPlanner {
    private final ArrayList<Match> matches;
    private final ArrayList<BusyPeriod> busyPeriods;

    public MatchPlanner() {
        matches = new ArrayList<>();
        busyPeriods = new ArrayList<>();
    }

    public void addMatch(Match match) {
        if (match == null) {
            throw new IllegalArgumentException("Match cannot be null.");
        }
        matches.add(match);
    }

    public void addBusyPeriod(BusyPeriod busyPeriod) {
        if (busyPeriod == null) {
            throw new IllegalArgumentException("Busy period cannot be null.");
        }
        busyPeriods.add(busyPeriod);
    }

    public ArrayList<Match> getMatches() {
        return new ArrayList<>(matches);
    }

    public ArrayList<BusyPeriod> getBusyPeriods() {
        return new ArrayList<>(busyPeriods);
    }

    public Match getMatch(int number) {
        return matches.get(toIndex(number, matches.size()));
    }

    public BusyPeriod getBusyPeriod(int number) {
        return busyPeriods.get(toIndex(number, busyPeriods.size()));
    }

    public void updateMatch(int number, Match replacement) {
        if (replacement == null) {
            throw new IllegalArgumentException("Replacement match cannot be null.");
        }
        matches.set(toIndex(number, matches.size()), replacement);
    }

    public void updateBusyPeriod(int number, BusyPeriod replacement) {
        if (replacement == null) {
            throw new IllegalArgumentException("Replacement busy period cannot be null.");
        }
        busyPeriods.set(toIndex(number, busyPeriods.size()), replacement);
    }

    public void deleteMatch(int number) {
        matches.remove(toIndex(number, matches.size()));
    }

    public void deleteBusyPeriod(int number) {
        busyPeriods.remove(toIndex(number, busyPeriods.size()));
    }

    public ArrayList<Match> getSortedMatches() {
        ArrayList<Match> sortedMatches = getMatches();

        for (int i = 1; i < sortedMatches.size(); i++) {
            Match current = sortedMatches.get(i);
            int previousIndex = i - 1;

            // Shift later kickoffs right to make room for the current match.
            while (previousIndex >= 0
                    && sortedMatches.get(previousIndex).getKickoff()
                            .isAfter(current.getKickoff())) {
                sortedMatches.set(previousIndex + 1, sortedMatches.get(previousIndex));
                previousIndex--;
            }

            sortedMatches.set(previousIndex + 1, current);
        }

        return sortedMatches;
    }

    public ArrayList<Match> getUpcomingMatches(LocalDateTime now) {
        if (now == null) {
            throw new IllegalArgumentException("Current time cannot be null.");
        }

        ArrayList<Match> upcomingMatches = new ArrayList<>();
        for (Match match : getSortedMatches()) {
            if (!match.getKickoff().isBefore(now)) {
                upcomingMatches.add(match);
            }
        }
        return upcomingMatches;
    }

    public ArrayList<String> getConflicts(Match match) {
        if (match == null) {
            throw new IllegalArgumentException("Match cannot be null.");
        }

        ArrayList<String> conflicts = new ArrayList<>();
        LocalDateTime kickoff = match.getKickoff();
        LocalDateTime endTime = match.getEndTime();

        for (int i = 0; i < matches.size(); i++) {
            Match other = matches.get(i);

            // Skip the same object so a stored match cannot conflict with itself.
            if (other == match) {
                continue;
            }

            if (overlaps(kickoff, endTime, other.getKickoff(), other.getEndTime())) {
                String recommendation;

                if (match.getPriority() > other.getPriority()) {
                    recommendation = "Watch " + match.getTeamOne()
                            + " vs " + match.getTeamTwo() + ".";
                } else if (other.getPriority() > match.getPriority()) {
                    recommendation = "Watch " + other.getTeamOne()
                            + " vs " + other.getTeamTwo() + ".";
                } else {
                    recommendation = "Both matches have the same priority.";
                }

                conflicts.add("Match " + (i + 1) + ": "
                        + other.getTeamOne() + " vs " + other.getTeamTwo()
                        + " | Recommendation: " + recommendation);
            }
        }

        for (int i = 0; i < busyPeriods.size(); i++) {
            BusyPeriod period = busyPeriods.get(i);

            if (overlaps(kickoff, endTime, period.getStartTime(), period.getEndTime())) {
                conflicts.add("Busy period " + (i + 1) + ": " + period.getDescription());
            }
        }

        return conflicts;
    }

    public boolean hasConflict(Match match) {
        return !getConflicts(match).isEmpty();
    }

    private static boolean overlaps(LocalDateTime startOne, LocalDateTime endOne,
            LocalDateTime startTwo, LocalDateTime endTwo) {
        // Strict comparisons let one entry start exactly when another ends.
        return startOne.isBefore(endTwo) && startTwo.isBefore(endOne);
    }

    private static int toIndex(int number, int size) {
        if (number < 1 || number > size) {
            throw new IllegalArgumentException("Entry number out of range: " + number);
        }

        // Entry numbers start at 1, while ArrayList indexes start at 0.
        return number - 1;
    }
}