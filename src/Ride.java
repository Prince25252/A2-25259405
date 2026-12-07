/**
 * A ride, such as a roller coaster or carousel.
 * <p>
 * A ride only runs when it has an operator, at least one visitor waiting, and
 * it is not closed for inspection. Rides are also {@link Inspectable}: staff
 * can close them for a technical safety check and reopen them afterwards.
 * </p>
 *
 * @author Zishuo Wang (25259405)
 */
public class Ride extends Attraction implements Inspectable {

    /** Outcome of the last inspection, e.g. "Passed". */
    private String inspectionResult;

    /** Staff member who last inspected the ride. */
    private Staff inspector;

    /**
     * Constructs a ride.
     *
     * @param attractionId     unique ID
     * @param name             ride name
     * @param capacityPerCycle riders admitted per cycle
     */
    public Ride(String attractionId, String name, int capacityPerCycle) {
        super(attractionId, name, capacityPerCycle);
    }

    @Override
    protected String whyCannotRun() {
        if (getOperator() == null) {
            return "no operator assigned";
        }
        if (closedForInspection) {
            return "closed for inspection";
        }
        if (queueSize() == 0) {
            return "waiting line is empty";
        }
        return null;
    }

    @Override
    public void closeForInspection() {
        closedForInspection = true;
        System.out.println("  > " + getName() + " is now CLOSED for inspection.");
    }

    @Override
    public void openAfterInspection() {
        closedForInspection = false;
        System.out.println("  > " + getName() + " has reopened after inspection.");
    }

    @Override
    public void recordInspectionResult(String outcome, Staff inspector) {
        this.inspectionResult = outcome;
        this.inspector = inspector;
        System.out.println("  > Inspection recorded for " + getName() + ": \"" + outcome
                + "\" by " + inspector.getName() + ".");
    }

    @Override
    public boolean isClosed() {
        return closedForInspection;
    }

    @Override
    public String getInspectionResult() {
        return inspectionResult;
    }

    @Override
    public Staff getInspector() {
        return inspector;
    }
}
