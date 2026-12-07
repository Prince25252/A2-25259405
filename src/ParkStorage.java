import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Backs the park up to a plain text file and restores it on restart.
 * <p>
 * One record is stored per line, comma-separated. The code tolerates a missing
 * file, an unreadable file and malformed lines: a bad line is reported and
 * skipped rather than crashing the whole restore. Resources are closed with
 * try-with-resources so they are always released.
 * </p>
 *
 * @author Zishuo Wang (25259405)
 */
public class ParkStorage {

    /**
     * Writes every attraction, its operator, waiting queue and history to the
     * given file.
     *
     * @param park     the park to back up
     * @param filePath destination file path
     */
    public void save(ThemePark park, String filePath) {
        Path path = Paths.get(filePath);
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            for (Attraction attraction : park.getAllAttractions()) {
                Staff operator = attraction.getOperator();
                String operatorField = operator == null ? "-"
                        : operator.getId() + "," + clean(operator.getName()) + ","
                          + operator.getAge() + "," + clean(operator.getRole());

                writer.write("ATTR," + attraction.getClass().getSimpleName() + ","
                        + attraction.getAttractionId() + "," + clean(attraction.getName()) + ","
                        + attraction.getCapacityPerCycle() + "," + attraction.getCyclesRun() + ","
                        + operatorField);
                writer.newLine();

                for (Visitor v : attraction.getWaitingQueue()) {
                    writer.write("QUEUE," + attraction.getAttractionId() + "," + v.getId() + ","
                            + clean(v.getName()) + "," + v.getAge() + "," + clean(v.getTicketType()));
                    writer.newLine();
                }
                for (Visitor v : attraction.getHistory()) {
                    writer.write("HIST," + attraction.getAttractionId() + "," + v.getId() + ","
                            + clean(v.getName()) + "," + v.getAge() + "," + clean(v.getTicketType()));
                    writer.newLine();
                }
            }
            System.out.println("  > Backup saved to " + path.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("  ! Could not write backup file: " + e.getMessage());
        }
    }

    /**
     * Restores a park from the given file. A fresh, empty park is returned even
     * if the file is missing or unreadable; malformed lines are skipped.
     *
     * @param filePath source backup file
     * @return the restored park (may be empty on failure)
     */
    public ThemePark load(String filePath) {
        ThemePark park = new ThemePark();
        Path path = Paths.get(filePath);

        if (!Files.exists(path)) {
            System.out.println("  ! Backup file not found: " + path.toAbsolutePath());
            return park;
        }

        Map<String, Attraction> byId = new HashMap<>();
        int badLines = 0;

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    String[] parts = line.split(",");
                    String recordType = parts[0];
                    switch (recordType) {
                        case "ATTR" -> readAttraction(parts, park, byId);
                        case "QUEUE" -> readVisitor(parts, byId, true);
                        case "HIST" -> readVisitor(parts, byId, false);
                        default -> throw new IllegalArgumentException("unknown record type: " + recordType);
                    }
                } catch (RuntimeException e) {
                    badLines++;
                    System.out.println("  ! Skipping malformed line: " + line + " (" + e.getMessage() + ")");
                }
            }
            System.out.println("  > Backup restored from " + path.toAbsolutePath()
                    + (badLines > 0 ? ". Skipped " + badLines + " bad line(s)." : "."));
        } catch (IOException e) {
            System.out.println("  ! Could not read backup file: " + e.getMessage());
        }
        return park;
    }

    /**
     * Reads an ATTR record and rebuilds the attraction plus its operator.
     */
    private void readAttraction(String[] parts, ThemePark park, Map<String, Attraction> byId) {
        // ATTR,<kind>,<id>,<name>,<capacity>,<cycles>,<opId or ->,<opName>,<opAge>,<opRole>
        if (parts.length < 6) {
            throw new IllegalArgumentException("not enough ATTR fields");
        }
        String kind = parts[1];
        String id = parts[2];
        String name = parts[3];
        int capacity = Integer.parseInt(parts[4]);
        int cycles = Integer.parseInt(parts[5]);

        Attraction attraction = switch (kind) {
            case "Ride" -> new Ride(id, name, capacity);
            case "Show" -> new Show(id, name, capacity);
            default -> throw new IllegalArgumentException("unknown attraction kind: " + kind);
        };
        attraction.restoreCycles(cycles);

        if (parts.length >= 10 && !parts[6].equals("-")) {
            Staff operator = new Staff(parts[6], parts[7], Integer.parseInt(parts[8]), parts[9]);
            attraction.assignOperator(operator);
        }

        park.register(attraction);
        byId.put(id, attraction);
    }

    /**
     * Reads a QUEUE or HIST visitor record and attaches it to the attraction.
     */
    private void readVisitor(String[] parts, Map<String, Attraction> byId, boolean queue) {
        // QUEUE/HIST,<attrId>,<visitorId>,<name>,<age>,<ticket>
        if (parts.length < 6) {
            throw new IllegalArgumentException("not enough visitor fields");
        }
        String attrId = parts[1];
        Attraction attraction = byId.get(attrId);
        if (attraction == null) {
            throw new IllegalArgumentException("attraction " + attrId + " not found");
        }
        Visitor visitor = new Visitor(parts[2], parts[3], Integer.parseInt(parts[4]), parts[5]);
        if (queue) {
            attraction.restoreQueue(visitor);
        } else {
            attraction.restoreHistory(visitor);
        }
    }

    /** Removes commas and leading/trailing spaces so the line stays parseable. */
    private String clean(String value) {
        return value == null ? "" : value.replace(",", " ").trim();
    }
}
