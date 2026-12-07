import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

/**
 * Abstract base for every attraction in the park (a ride or a show).
 * <p>
 * All attractions share the same machinery: a unique ID, a name, a waiting
 * line, a served history, an operator, a batch size per cycle and a cycle
 * counter. The shared state and behaviour live here once, while each concrete
 * subclass supplies its own rule for whether a cycle may run through
 * {@link #whyCannotRun()}.
 * </p>
 *
 * @author Zishuo Wang (25259405)
 */
public abstract class Attraction {

    /** Unique attraction identifier used for fast lookup in the park. */
    private final String attractionId;

    /** Display name of the attraction. */
    private final String name;

    /** Maximum number of visitors admitted in a single cycle. */
    private final int capacityPerCycle;

    /** Staff member currently operating the attraction; may be {@code null}. */
    private Staff operator;

    /** FIFO waiting line: the first visitor to join is served first. */
    private final LinkedList<Visitor> waitingQueue = new LinkedList<>();

    /** Everyone already served, kept in the order they were served. */
    private final ArrayList<Visitor> history = new ArrayList<>();

    /** Number of cycles completed during the day. */
    private int cyclesRun;

    /** Whether the attraction is currently closed for an inspection. */
    protected boolean closedForInspection;

    /**
     * Constructs an attraction.
     *
     * @param attractionId     unique identifier
     * @param name             display name
     * @param capacityPerCycle visitors admitted per cycle
     */
    protected Attraction(String attractionId, String name, int capacityPerCycle) {
        if (attractionId == null || attractionId.isBlank()) {
            throw new IllegalArgumentException("Attraction ID must not be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Attraction name must not be blank.");
        }
        if (capacityPerCycle <= 0) {
            throw new IllegalArgumentException("Capacity per cycle must be positive.");
        }
        this.attractionId = attractionId.trim();
        this.name = name.trim();
        this.capacityPerCycle = capacityPerCycle;
        this.cyclesRun = 0;
        this.closedForInspection = false;
    }

    /**
     * Assigns the operator.
     *
     * @param staff the staff member to operate the attraction
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("Operator cannot be null.");
        }
        this.operator = staff;
        System.out.println("  > " + name + " assigned to operator " + staff.getName() + ".");
    }

    /** Removes the current operator. */
    public void removeOperator() {
        if (operator != null) {
            System.out.println("  > Operator " + operator.getName() + " removed from " + name + ".");
        }
        this.operator = null;
    }

    /**
     * Adds a visitor to the end of the waiting line.
     *
     * @param visitor the joining visitor
     */
    public void addToQueue(Visitor visitor) {
        if (visitor == null) {
            System.out.println("  ! Cannot add a null visitor to the line.");
            return;
        }
        waitingQueue.add(visitor);
        System.out.println("  > " + visitor.getName() + " joined the line for " + name
                + " (queue size: " + waitingQueue.size() + ").");
    }

    /**
     * Removes and returns the visitor at the front of the line.
     *
     * @return the next visitor, or {@code null} if the line is empty
     */
    public Visitor serveNext() {
        Visitor next = waitingQueue.poll();
        if (next == null) {
            System.out.println("  ! " + name + " has no one waiting to serve.");
        } else {
            System.out.println("  > " + next.getName() + " is next to be served at " + name + ".");
        }
        return next;
    }

    /** Prints all waiting visitors in arrival order. */
    public void displayQueue() {
        System.out.println("  Waiting line for " + name + " (" + waitingQueue.size() + "):");
        if (waitingQueue.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingQueue) {
            System.out.println("    " + position + ". " + visitor);
            position++;
        }
    }

    /**
     * Checks whether a visitor already appears in the served history.
     *
     * @param visitor the visitor to look for
     * @return {@code true} if already served here
     */
    public boolean hasServed(Visitor visitor) {
        return history.contains(visitor);
    }

    /**
     * Returns how many visitors have been served here (repeat visits count).
     *
     * @return history size
     */
    public int historyCount() {
        return history.size();
    }

    /** Prints the whole served history in service order. */
    public void displayHistory() {
        System.out.println("  Visit history for " + name + " (" + history.size() + " served):");
        if (history.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        for (Visitor visitor : history) {
            System.out.println("    - " + visitor);
        }
    }

    /** Prints the history ordered by age (natural ordering of Visitor). */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(history);
        Collections.sort(sorted);
        System.out.println("  History of " + name + " ordered by age:");
        if (sorted.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        for (Visitor visitor : sorted) {
            System.out.println("    - " + visitor);
        }
    }

    /** Prints the history ordered by name, then by age for tied names. */
    public void displayHistoryByNameThenAge() {
        List<Visitor> sorted = new ArrayList<>(history);
        sorted.sort(Comparator.comparing(Visitor::getName)
                .thenComparingInt(Visitor::getAge));
        System.out.println("  History of " + name + " ordered by name, then age:");
        if (sorted.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        for (Visitor visitor : sorted) {
            System.out.println("    - " + visitor);
        }
    }

    /**
     * Runs one cycle. This is a template method: the shared machinery (taking
     * visitors from the front of the line, moving them into history, counting
     * the cycle) lives here, while the go/no-go rule is supplied by the
     * subclass through {@link #whyCannotRun()}.
     *
     * @return the visitors served in this cycle (empty if it refused to run)
     */
    public List<Visitor> runCycle() {
        List<Visitor> served = new ArrayList<>();
        String reason = whyCannotRun();
        if (reason != null) {
            System.out.println("  ! " + name + " did NOT run: " + reason + ".");
            return served;
        }

        int toServe = Math.min(capacityPerCycle, waitingQueue.size());
        for (int i = 0; i < toServe; i++) {
            Visitor visitor = waitingQueue.poll();
            if (visitor == null) {
                break;
            }
            history.add(visitor);
            served.add(visitor);
        }
        cyclesRun++;
        System.out.println("  > " + name + " completed cycle #" + cyclesRun
                + ", served " + served.size() + " visitor(s): " + served);
        return served;
    }

    /**
     * Subclass-specific rule: returns a human-readable reason the cycle cannot
     * run, or {@code null} when it is allowed to run.
     *
     * @return refusal reason, or {@code null} if permitted
     */
    protected abstract String whyCannotRun();

    /** @return unique attraction ID */
    public String getAttractionId() {
        return attractionId;
    }

    /** @return attraction name */
    public String getName() {
        return name;
    }

    /** @return visitors admitted per cycle */
    public int getCapacityPerCycle() {
        return capacityPerCycle;
    }

    /** @return current operator, may be {@code null} */
    public Staff getOperator() {
        return operator;
    }

    /** @return number of cycles completed */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /** @return current waiting line size */
    public int queueSize() {
        return waitingQueue.size();
    }

    /** @return copy of the waiting line, in arrival order */
    public List<Visitor> getWaitingQueue() {
        return new ArrayList<>(waitingQueue);
    }

    /** @return copy of the served history */
    public List<Visitor> getHistory() {
        return new ArrayList<>(history);
    }

    /**
     * Restores a history entry while loading a backup.
     *
     * @param visitor visitor to append
     */
    public void restoreHistory(Visitor visitor) {
        history.add(visitor);
    }

    /**
     * Restores a queue entry while loading a backup.
     *
     * @param visitor visitor to append
     */
    public void restoreQueue(Visitor visitor) {
        waitingQueue.add(visitor);
    }

    /**
     * Sets the cycle counter directly while restoring a backup.
     *
     * @param cycles number of cycles
     */
    public void restoreCycles(int cycles) {
        this.cyclesRun = cycles;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " [" + attractionId + "] " + name
                + " | capacity/cycle: " + capacityPerCycle
                + " | waiting: " + waitingQueue.size()
                + " | served: " + history.size()
                + " | cycles: " + cyclesRun;
    }
}
