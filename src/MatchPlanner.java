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
}