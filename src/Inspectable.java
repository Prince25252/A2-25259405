/**
 * A reusable contract for anything in the park that staff can inspect for
 * safety.
 * <p>
 * This interface is deliberately kept independent of attractions: a ride and
 * a toilet share no common ancestor, but both can honour the same contract.
 * While an inspection is underway the item is closed and cannot be used; once
 * it is finished the inspection outcome and inspector are recorded.
 * </p>
 *
 * @author Zishuo Wang (25259405)
 */
public interface Inspectable {

    /** Closes the item so it cannot be used while the inspection runs. */
    void closeForInspection();

    /** Reopens the item after the inspection has finished. */
    void openAfterInspection();

    /**
     * Records the outcome of an inspection and the staff member who carried it
     * out.
     *
     * @param outcome  inspection result, e.g. "Passed"
     * @param inspector staff member who performed the inspection
     */
    void recordInspectionResult(String outcome, Staff inspector);

    /**
     * Reports whether the item is currently closed.
     *
     * @return {@code true} if closed for inspection
     */
    boolean isClosed();

    /**
     * Returns the recorded inspection outcome, or {@code null} if not yet
     * inspected.
     *
     * @return inspection result
     */
    String getInspectionResult();

    /**
     * Returns the staff member who last inspected the item, or {@code null}.
     *
     * @return inspector
     */
    Staff getInspector();
}
