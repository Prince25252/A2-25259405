/**
 * A live performance show.
 * <p>
 * Unlike a ride, a show goes ahead even to an empty house: it only needs an
 * operator. An empty performance still counts as a completed cycle. Shows are
 * <em>not</em> inspectable, because they are simply performers on a stage.
 * </p>
 *
 * @author Zishuo Wang (25259405)
 */
public class Show extends Attraction {

    /**
     * Constructs a show.
     *
     * @param attractionId     unique ID
     * @param name             show name
     * @param capacityPerCycle audience admitted per performance
     */
    public Show(String attractionId, String name, int capacityPerCycle) {
        super(attractionId, name, capacityPerCycle);
    }

    @Override
    protected String whyCannotRun() {
        if (getOperator() == null) {
            return "no operator assigned";
        }
        // A show performs whether or not anyone is waiting.
        return null;
    }
}
