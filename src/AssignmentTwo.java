import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Assignment 2 - Theme park attraction and visitor management system.
 * <p>
 * The program starts in an interactive menu. Each menu item demonstrates one of
 * the eight parts required by the brief: people modelling, attractions, waiting
 * line, visit history, operating an attraction, park management, backup/restore
 * and concurrent operation.
 * </p>
 *
 * @author Zishuo Wang (25259405)
 */
public class AssignmentTwo {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static ThemePark park;
    private static final ParkStorage STORAGE = new ParkStorage();
    private static final String BACKUP_FILE = "park_backup.txt";

    public static void main(String[] args) {
        park = buildDemoPark();

        System.out.println("============================================================");
        System.out.println("  PROG2004 Assignment 2 - Theme Park Management System");
        System.out.println("  Author: Zishuo Wang | Student ID: 25259405");
        System.out.println("============================================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            if (choice == -1) {
                System.out.println("\n  Input closed - exiting.");
                running = false;
                break;
            }
            switch (choice) {
                case 1 -> partOnePeople();
                case 2 -> partTwoAttractionsAndInspection();
                case 3 -> partThreeWaitingLine();
                case 4 -> partFourVisitHistory();
                case 5 -> partFiveOperatingAttraction();
                case 6 -> partSixManagingPark();
                case 7 -> partSevenBackupRestore();
                case 8 -> partEightConcurrentRun();
                case 9 -> interactiveAddVisitor();
                case 0 -> {
                    System.out.println("  Goodbye!");
                    running = false;
                }
                default -> System.out.println("  ! Unknown choice, please try again.");
            }
        }
        SCANNER.close();
    }

    /** Prints the main menu. */
    private static void printMenu() {
        System.out.println("\n---------------- Main Menu ----------------");
        System.out.println(" 1. Part 1 - Model staff and visitors");
        System.out.println(" 2. Part 2 - Model rides, shows, toilets and inspection");
        System.out.println(" 3. Part 3 - Manage the waiting line");
        System.out.println(" 4. Part 4 - View the visit history and its orders");
        System.out.println(" 5. Part 5 - Run an attraction cycle");
        System.out.println(" 6. Part 6 - Manage the whole park");
        System.out.println(" 7. Part 7 - Back up and restore the park");
        System.out.println(" 8. Part 8 - Run attractions concurrently");
        System.out.println(" 9. Interactive - Add a visitor to a queue");
        System.out.println(" 0. Exit");
        System.out.println("--------------------------------------------");
    }

    // ------------------------------------------------------------------
    // Part 1 - Modelling the park's people
    // ------------------------------------------------------------------
    private static void partOnePeople() {
        System.out.println("\n[Part 1] People modelling");
        Staff manager = new Staff("1001", "Nora Chen", 34, "Operator");
        Staff engineer = new Staff("1002", "Owen Park", 41, "Engineer");

        List<Visitor> visitors = new ArrayList<>(List.of(
                new Visitor("2001", "Alice", 12, "Child"),
                new Visitor("2002", "Brian", 25, "Adult"),
                new Visitor("2003", "Chloe", 30, "Adult"),
                new Visitor("2004", "Dylan", 8, "Child")));
        Visitor brian = visitors.get(1); // keep a reference before sorting

        System.out.println("  Staff members:");
        System.out.println("    " + manager);
        System.out.println("    " + engineer);

        System.out.println("  Visitors before ordering:");
        visitors.forEach(v -> System.out.println("    " + v));

        visitors.sort(Comparator.naturalOrder()); // Visitor implements Comparable by age
        System.out.println("  Visitors ordered by age:");
        visitors.forEach(v -> System.out.println("    " + v));

        // Equality: same ID means the same person.
        Visitor duplicate = new Visitor("2002", "Brian (returning)", 25, "Adult");
        System.out.println("  Same-ID equality check: " + brian.getName()
                + " equals returning visitor? " + brian.equals(duplicate));
    }

    // ------------------------------------------------------------------
    // Part 2 - Modelling the park's attractions and inspection
    // ------------------------------------------------------------------
    private static void partTwoAttractionsAndInspection() {
        System.out.println("\n[Part 2] Attractions, operators and inspection");
        Staff operator = new Staff("1001", "Nora Chen", 34, "Operator");
        Staff inspector = new Staff("1002", "Owen Park", 41, "Engineer");

        Ride rollerCoaster = new Ride("R401", "Dragon Coaster", 3);
        Show magicShow = new Show("S401", "Magic Show", 4);
        Restroom toilet = new Restroom("T401", "Main Street Toilet");

        rollerCoaster.assignOperator(operator);
        magicShow.assignOperator(operator);
        System.out.println("  " + rollerCoaster);
        System.out.println("  " + magicShow);
        System.out.println("  " + toilet);

        rollerCoaster.removeOperator();
        System.out.println("  After removing operator: " + rollerCoaster.getOperator());

        System.out.println("  Inspecting the ride:");
        inspector.performInspection(rollerCoaster, "Passed - all safety locks OK");
        System.out.println("  Ride closed during check? " + rollerCoaster.isClosed()
                + " | Result: " + rollerCoaster.getInspectionResult());

        System.out.println("  Inspecting the toilet:");
        inspector.performInspection(toilet, "Passed - clean and stocked");
        System.out.println("  Toilet closed during check? " + toilet.isClosed()
                + " | Result: " + toilet.getInspectionResult());
    }

    // ------------------------------------------------------------------
    // Part 3 - The waiting line
    // ------------------------------------------------------------------
    private static void partThreeWaitingLine() {
        System.out.println("\n[Part 3] Waiting line");
        Attraction attraction = chooseAttraction();
        if (attraction == null) {
            return;
        }

        attraction.displayQueue();
        attraction.addToQueue(new Visitor("2101", "Frank", 19, "Adult"));
        attraction.addToQueue(new Visitor("2102", "Grace", 16, "Child"));
        attraction.displayQueue();

        attraction.serveNext();
        System.out.println("  Queue after serving the next visitor:");
        attraction.displayQueue();
    }

    // ------------------------------------------------------------------
    // Part 4 - The visit history
    // ------------------------------------------------------------------
    private static void partFourVisitHistory() {
        System.out.println("\n[Part 4] Visit history");
        Attraction attraction = chooseAttraction();
        if (attraction == null) {
            return;
        }

        // Make sure there is some history to display.
        if (attraction.historyCount() == 0) {
            attraction.addToQueue(new Visitor("2201", "Heidi", 28, "Adult"));
            attraction.addToQueue(new Visitor("2202", "Ivan", 10, "Child"));
            attraction.addToQueue(new Visitor("2203", "Julia", 28, "Adult"));
            attraction.runCycle();
        }

        attraction.displayHistory();
        System.out.println("  Number served: " + attraction.historyCount());

        Visitor sample = attraction.getHistory().isEmpty() ? null : attraction.getHistory().get(0);
        if (sample != null) {
            System.out.println("  Is " + sample.getName() + " already in history? "
                    + attraction.hasServed(sample));
        }
        attraction.displayHistoryByAge();
        attraction.displayHistoryByNameThenAge();
    }

    // ------------------------------------------------------------------
    // Part 5 - Operating an attraction
    // ------------------------------------------------------------------
    private static void partFiveOperatingAttraction() {
        System.out.println("\n[Part 5] Operating an attraction");
        Attraction attraction = chooseAttraction();
        if (attraction == null) {
            return;
        }

        System.out.println("  Before the cycle -> waiting: " + attraction.queueSize()
                + ", served: " + attraction.historyCount()
                + ", cycles: " + attraction.getCyclesRun());
        List<Visitor> served = attraction.runCycle();
        park.recordServed(served);
        System.out.println("  After the cycle  -> waiting: " + attraction.queueSize()
                + ", served: " + attraction.historyCount()
                + ", cycles: " + attraction.getCyclesRun());

        // Edge cases: a ride refusing on an empty queue, and a show running
        // to an empty house.
        System.out.println("  -- Edge case: ride with an empty queue --");
        Ride emptyRide = new Ride("R500", "Silent Coaster", 2);
        emptyRide.assignOperator(new Staff("1001", "Nora Chen", 34, "Operator"));
        emptyRide.runCycle();

        System.out.println("  -- Edge case: ride closed for inspection --");
        Ride closedRide = new Ride("R501", "Locked Coaster", 2);
        closedRide.assignOperator(new Staff("1001", "Nora Chen", 34, "Operator"));
        closedRide.closeForInspection();
        closedRide.runCycle(); // must refuse: closed for inspection
        closedRide.openAfterInspection();

        System.out.println("  -- Edge case: show running to an empty house --");
        Show emptyShow = new Show("S500", "Empty Auditorium Show", 3);
        emptyShow.assignOperator(new Staff("1001", "Nora Chen", 34, "Operator"));
        emptyShow.runCycle();
    }

    // ------------------------------------------------------------------
    // Part 6 - Managing the park
    // ------------------------------------------------------------------
    private static void partSixManagingPark() {
        System.out.println("\n[Part 6] Managing the park");
        park.reportAttractionLoad();

        String id = readLine("  Enter an attraction ID to look up: ");
        Attraction found = park.findById(id);
        if (found == null) {
            System.out.println("  ! No attraction found with ID " + id);
        } else {
            System.out.println("  Looked up: " + found);
        }

        park.reportDistinctVisitors();
    }

    // ------------------------------------------------------------------
    // Part 7 - Backing up and restoring the park
    // ------------------------------------------------------------------
    private static void partSevenBackupRestore() {
        System.out.println("\n[Part 7] Backup and restore");

        STORAGE.save(park, BACKUP_FILE);

        ThemePark restored = STORAGE.load(BACKUP_FILE);
        System.out.println("  Restored attractions:");
        for (Attraction a : restored.getAllAttractions()) {
            Staff op = a.getOperator();
            System.out.println("    - " + a + " | operator: "
                    + (op == null ? "none" : op.getName())
                    + " | queue: " + a.queueSize()
                    + ", history: " + a.historyCount());
        }

        // Graceful handling of a missing file.
        System.out.println("  -- Trying a missing file --");
        STORAGE.load("does_not_exist.txt");

        // Graceful handling of a malformed file.
        System.out.println("  -- Trying a corrupted file --");
        try {
            java.nio.file.Files.writeString(java.nio.file.Paths.get("corrupt_backup.txt"),
                    "ATTR,BrokenLineWithoutEnoughFields\n"
                    + "ATTR,Show,S999,Okay Show,2,0\n"
                    + "QUEUE,S999,not-a-number,Tom,abc,Adult\n");
            STORAGE.load("corrupt_backup.txt");
        } catch (Exception e) {
            System.out.println("  ! Could not create corrupt test file: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Part 8 - Running the park concurrently
    // ------------------------------------------------------------------
    private static void partEightConcurrentRun() {
        System.out.println("\n[Part 8] Concurrent operation");
        List<Attraction> attractions = park.getAllAttractions();
        if (attractions.isEmpty()) {
            System.out.println("  ! No attractions to run.");
            return;
        }

        // Shared park-wide total, updated safely from multiple threads.
        AtomicInteger parkTotal = new AtomicInteger(0);
        ExecutorService pool = Executors.newFixedThreadPool(Math.min(attractions.size(), 4));

        for (Attraction attraction : attractions) {
            pool.submit(() -> {
                List<Visitor> served = attraction.runCycle();
                park.recordServed(served);
                parkTotal.addAndGet(served.size());
            });
        }

        pool.shutdown();
        try {
            // Wait until every attraction has finished its cycle.
            boolean finished = pool.awaitTermination(5, TimeUnit.SECONDS);
            if (!finished) {
                System.out.println("  ! Some tasks did not finish in time.");
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("  ! Concurrent run interrupted: " + e.getMessage());
        }

        System.out.println("  Park-wide visitors served this concurrent run: " + parkTotal.get());
        park.reportDistinctVisitors();
    }

    /** Interactive helper: add a user-entered visitor to a chosen queue. */
    private static void interactiveAddVisitor() {
        System.out.println("\n[Interactive] Add a visitor");
        Attraction attraction = chooseAttraction();
        if (attraction == null) {
            return;
        }
        String id = readLine("  Visitor ID (digits only): ");
        if (id.isEmpty()) {
            System.out.println("  ! Cancelled.");
            return;
        }
        String name = readLine("  Visitor name: ");
        int age = readInt("  Visitor age: ");
        if (age == -1) {
            System.out.println("  ! Cancelled.");
            return;
        }
        String ticket = readLine("  Ticket type (Adult/Child): ");
        try {
            attraction.addToQueue(new Visitor(id, name, age, ticket));
        } catch (IllegalArgumentException e) {
            System.out.println("  ! " + e.getMessage());
        }
        attraction.displayQueue();
    }

    /** Asks the user to choose a registered attraction by ID. */
    private static Attraction chooseAttraction() {
        List<Attraction> all = park.getAllAttractions();
        if (all.isEmpty()) {
            System.out.println("  ! No attractions registered.");
            return null;
        }
        System.out.println("  Registered attractions:");
        for (Attraction a : all) {
            System.out.println("    - " + a.getAttractionId() + "  " + a.getName());
        }
        String id = readLine("  Enter attraction ID: ");
        Attraction found = park.findById(id);
        if (found == null) {
            System.out.println("  ! No attraction found with ID " + id);
        }
        return found;
    }

    /** Builds a demo park with staff, visitors and attractions. */
    private static ThemePark buildDemoPark() {
        ThemePark demo = new ThemePark();

        Staff operator = new Staff("1001", "Nora Chen", 34, "Operator");

        Ride coaster = new Ride("R301", "Dragon Coaster", 3);
        coaster.assignOperator(operator);
        coaster.addToQueue(new Visitor("2001", "Alice", 12, "Child"));
        coaster.addToQueue(new Visitor("2002", "Brian", 25, "Adult"));
        coaster.addToQueue(new Visitor("2003", "Chloe", 30, "Adult"));

        Show show = new Show("S302", "Starlight Show", 4);
        show.assignOperator(operator);
        show.addToQueue(new Visitor("2004", "Dylan", 8, "Child"));

        Ride carousel = new Ride("R303", "Carousel", 2);
        carousel.addToQueue(new Visitor("2005", "Ella", 22, "Adult"));

        demo.register(coaster);
        demo.register(show);
        demo.register(carousel);
        return demo;
    }

    /**
     * Reads an integer, re-prompting on invalid input.
     *
     * @return the entered number, or -1 if the input stream has closed (EOF).
     */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(SCANNER.nextLine().trim());
            } catch (NoSuchElementException e) {
                return -1; // stream closed / EOF
            } catch (NumberFormatException e) {
                System.out.println("  ! Please enter a whole number.");
            }
        }
    }

    /** Reads a trimmed line of text; returns an empty string on EOF. */
    private static String readLine(String prompt) {
        System.out.print(prompt);
        try {
            return SCANNER.nextLine().trim();
        } catch (NoSuchElementException e) {
            return "";
        }
    }
}
