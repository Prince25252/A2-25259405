/**
 * Represents a generic person in the theme park.
 * <p>
 * A person is identified by a numeric-only ID, a name and an age. Fields are
 * kept private and only changed through validated setters, so an object can
 * never be put into an invalid state from outside the class.
 * </p>
 *
 * @author Zishuo Wang (25259405)
 */
public abstract class Person {

    /** Numeric-only identifier, immutable once created. */
    private final String id;

    /** Full name of the person. */
    private String name;

    /** Age in years, validated to be within a sensible range. */
    private int age;

    /**
     * Constructs a person after validating the supplied details.
     *
     * @param id   numeric-only identifier
     * @param name full name
     * @param age  age in years (0-120)
     * @throws IllegalArgumentException if any field is invalid
     */
    protected Person(String id, String name, int age) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("ID must contain digits only: '" + id + "'");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank.");
        }
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Age must be between 0 and 120: " + age);
        }
        this.id = id;
        this.name = name.trim();
        this.age = age;
    }

    /**
     * Returns the immutable numeric ID.
     *
     * @return the person's ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the person's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the person's age.
     *
     * @return the age
     */
    public int getAge() {
        return age;
    }

    /**
     * Updates the name after validating it is not blank.
     *
     * @param name new name
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank.");
        }
        this.name = name.trim();
    }

    /**
     * Updates the age after validating the range.
     *
     * @param age new age in years
     */
    public void setAge(int age) {
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Age must be between 0 and 120: " + age);
        }
        this.age = age;
    }

    /**
     * Returns a readable single-line summary of the person.
     *
     * @return human-readable details
     */
    @Override
    public String toString() {
        return "[" + id + "] " + name + ", age " + age;
    }
}
