/**
 * A toilet / restroom facility.
 * <p>
 * A restroom is <em>not</em> an attraction, but it must still be inspected
 * for safety, so it implements the same {@link Inspectable} contract as a
 * ride. This demonstrates that an interface can share a reusable contract
 * between otherwise unrelated types.
 * </p>
 *
 * @author Zishuo Wang (25259405)
 */
public class Restroom implements Inspectable {

    /** Unique facility identifier. */
    private final String facilityId;

    /** Display name. */
    private final String name;

    /** Whether the restroom is currently closed. */
    private boolean closed;

    /** Last recorded inspection outcome. */
    private String inspectionResult;

    /** Staff member who last inspected it. */
    private Staff inspector;

    /**
     * Constructs a restroom.
     *
     * @param facilityId unique ID
     * @param name        display name
     */
    public Restroom(String facilityId, String name) {
        this.facilityId = facilityId;
        this.name = name;
        this.closed = false;
    }

    /** @return facility ID */
    public String getFacilityId() {
        return facilityId;
    }

    /** @return facility name */
    public String getName() {
        return name;
    }

    @Override
    public void closeForInspection() {
        closed = true;
        System.out.println("  > " + name + " is now CLOSED for inspection.");
    }

    @Override
    public void openAfterInspection() {
        closed = false;
        System.out.println("  > " + name + " has reopened after inspection.");
    }

    @Override
    public void recordInspectionResult(String outcome, Staff inspector) {
        this.inspectionResult = outcome;
        this.inspector = inspector;
        System.out.println("  > Inspection recorded for " + name + ": \"" + outcome
                + "\" by " + inspector.getName() + ".");
    }

    @Override
    public boolean isClosed() {
        return closed;
    }

    @Override
    public String getInspectionResult() {
        return inspectionResult;
    }

    @Override
    public Staff getInspector() {
        return inspector;
    }

    @Override
    public String toString() {
        return "Restroom [" + facilityId + "] " + name + (closed ? " (closed)" : " (open)");
    }
}
