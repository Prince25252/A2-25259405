import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * Manages the whole collection of attractions in the park.
 * <p>
 * Attractions are held in a {@link HashMap} keyed by attraction ID, so any
 * attraction can be retrieved in a single step. The distinct visitors admitted
 * across the day are held in a {@link HashSet}: the same person attending
 * several attractions or several cycles is counted only once.
 * </p>
 *
 * @author Zishuo Wang (25259405)
 */
public class ThemePark {

    /** Attractions by unique ID for O(1) lookup. */
    private final HashMap<String, Attraction> attractions = new HashMap<>();

    /** Distinct visitors admitted park-wide, duplicates removed by ID. */
    private final HashSet<Visitor> admittedVisitors = new HashSet<>();

    /**
     * Registers an attraction in the park.
     *
     * @param attraction the attraction to add
     */
    public void register(Attraction attraction) {
        if (attraction == null) {
            System.out.println("  ! Cannot register a null attraction.");
            return;
        }
        attractions.put(attraction.getAttractionId(), attraction);
        System.out.println("  > Registered " + attraction);
    }

    /**
     * Finds an attraction directly by its identifier.
     *
     * @param attractionId the ID to look up
     * @return the matching attraction, or {@code null} if none
     */
    public Attraction findById(String attractionId) {
        return attractions.get(attractionId);
    }

    /**
     * Records visitors served park-wide, keeping only distinct people.
     *
     * @param served visitors served in a cycle
     */
    public void recordServed(Iterable<Visitor> served) {
        for (Visitor visitor : served) {
            admittedVisitors.add(visitor);
        }
    }

    /**
     * Counts "seats" served at one attraction: repeat visits count again.
     *
     * @param attractionId attraction ID
     * @return number of entries in that attraction's history
     */
    public int seatsServed(String attractionId) {
        Attraction attraction = attractions.get(attractionId);
        return attraction == null ? 0 : attraction.historyCount();
    }

    /**
     * Returns the number of distinct visitors admitted across the whole park.
     *
     * @return distinct visitor count
     */
    public int distinctVisitorCount() {
        return admittedVisitors.size();
    }

    /**
     * Returns all registered attractions.
     *
     * @return list of attractions
     */
    public List<Attraction> getAllAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /** Prints a summary of seats served at every attraction. */
    public void reportAttractionLoad() {
        System.out.println("  Per-attraction seats served:");
        if (attractions.isEmpty()) {
            System.out.println("    (no attractions registered)");
            return;
        }
        for (Map.Entry<String, Attraction> entry : attractions.entrySet()) {
            Attraction a = entry.getValue();
            System.out.println("    - " + a.getAttractionId() + " " + a.getName()
                    + ": " + a.historyCount() + " seat(s), " + a.getCyclesRun() + " cycle(s)");
        }
    }

    /** Prints the park-wide distinct visitor tally. */
    public void reportDistinctVisitors() {
        System.out.println("  Distinct visitors admitted across the park: "
                + admittedVisitors.size());
    }
}
