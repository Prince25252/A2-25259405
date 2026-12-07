/**
 * A member of park staff who operates attractions and carries out inspections.
 * <p>
 * In addition to the common person details, a staff member has a job role.
 * The {@link #performInspection(Inspectable, String)} method shows how one
 * shared contract ({@link Inspectable}) can be applied to unrelated types such
 * as a ride or a toilet.
 * </p>
 *
 * @author Zishuo Wang (25259405)
 */
public class Staff extends Person {

    /** Job role, e.g. "Operator" or "Engineer". */
    private String role;

    /**
     * Constructs a staff member.
     *
     * @param id   numeric-only staff ID
     * @param name staff name
     * @param age  age in years
     * @param role job role
     */
    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Role must not be blank.");
        }
        this.role = role.trim();
    }

    /**
     * Returns the job role.
     *
     * @return the role
     */
    public String getRole() {
        return role;
    }

    /**
     * Updates the job role.
     *
     * @param role new role
     */
    public void setRole(String role) {
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Role must not be blank.");
        }
        this.role = role.trim();
    }

    /**
     * Carries out an inspection on anything that implements
     * {@link Inspectable}: the item is closed, the outcome is recorded
     * against this staff member, and the item is reopened afterwards.
     *
     * @param item    the inspectable ride, toilet or facility
     * @param outcome the recorded inspection result, e.g. "Passed"
     */
    public void performInspection(Inspectable item, String outcome) {
        System.out.println("  > Staff " + this + " begins inspection.");
        item.closeForInspection();
        item.recordInspectionResult(outcome, this);
        item.openAfterInspection();
        System.out.println("  > Inspection finished, item is back in service.");
    }

    @Override
    public String toString() {
        return super.toString() + " (Staff, role: " + role + ")";
    }
}
