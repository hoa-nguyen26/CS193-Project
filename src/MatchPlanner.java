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
        validateNumber(number, matches.size());
        return matches.get(number - 1);
    }

    public BusyPeriod getBusyPeriod(int number) {
        validateNumber(number, busyPeriods.size());
        return busyPeriods.get(number - 1);
    }

    public void updateMatch(int number, Match replacement) {
        validateNumber(number, matches.size());

        if (replacement == null) {
            throw new IllegalArgumentException("Match cannot be null.");
        }

        matches.set(number - 1, replacement);
    }
     private void validateNumber(int number, int size) {
        if (number < 1 || number > size) {
            throw new IllegalArgumentException("Entry number does not exist.");
        }
    }
}