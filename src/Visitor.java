/**
 * A visitor who joins attraction queues and takes part in attractions.
 * <p>
 * Visitors can be ordered by age directly through {@link Comparable}. Two
 * visitors are considered the same person when they share the same numeric ID;
 * this equality is used by collections such as {@code HashSet} and
 * {@code ArrayList.contains} so a returning visitor is never counted twice.
 * </p>
 *
 * @author Zishuo Wang (25259405)
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Ticket type, e.g. "Adult" or "Child". */
    private final String ticketType;

    /**
     * Constructs a visitor.
     *
     * @param id         numeric-only visitor ID
     * @param name       visitor name
     * @param age        age in years
     * @param ticketType ticket type such as "Adult" or "Child"
     */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        if (ticketType == null || ticketType.isBlank()) {
            throw new IllegalArgumentException("Ticket type must not be blank.");
        }
        this.ticketType = ticketType.trim();
    }

    /**
     * Returns the ticket type.
     *
     * @return ticket type
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Orders visitors by age (ascending). Required so the visit history can be
     * displayed in age order using the visitor's own natural ordering.
     *
     * @param other the visitor to compare against
     * @return negative, zero or positive as this visitor is younger, the same
     *         age, or older than the other
     */
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(this.getAge(), other.getAge());
    }

    /**
     * Two visitors are equal when they have the same ID.
     *
     * @param obj the object to compare
     * @return {@code true} if both are visitors with the same ID
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Visitor other)) {
            return false;
        }
        return this.getId().equals(other.getId());
    }

    /**
     * Hash code is based on the same field as {@link #equals}, namely the ID.
     *
     * @return hash code
     */
    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    @Override
    public String toString() {
        return super.toString() + " (" + ticketType + ")";
    }
}
