package coursemap;

import java.util.*;
import java.util.stream.Collectors;

public class CourseMap {
    private final DatabaseManager db;
    private final PrerequisiteGraph graph;
    private final Scanner scanner;
    private Map<String, Course> courseMap; // code -> Course

    public CourseMap() {
        db = new DatabaseManager();
        graph = new PrerequisiteGraph();
        scanner = new Scanner(System.in);
        courseMap = new HashMap<>();
        loadFromDatabase();
    }

    private void loadFromDatabase() {
        List<Course> courses = db.getAllCourses();
        if (courses.isEmpty()) {
            seedSampleData();
            courses = db.getAllCourses();
        }
        // rebuild the graph from the database on startup
        for (Course c : courses) {
            courseMap.put(c.getCode(), c);
            graph.addCourse(c.getCode());
        }
        for (String[] pair : db.getAllPrerequisites()) {
            graph.addPrerequisite(pair[0], pair[1]);
        }
    }

    private void seedSampleData() {
        System.out.println("First run - loading sample CS courses...");
        Course[] samples = {
            new Course("COMP1000", "Intro to CS", 3.0),
            new Course("COMP1400", "Intro to Programming", 3.0),
            new Course("COMP2540", "Data Structures", 3.0),
            new Course("COMP2650", "Computer Architecture", 3.0),
            new Course("COMP3150", "Database Systems", 3.0),
            new Course("COMP3220", "OOP", 3.0),
            new Course("COMP3300", "Operating Systems", 3.0),
            new Course("COMP4200", "Mobile App Dev", 3.0),
            new Course("COMP4990", "Capstone", 6.0),
        };
        for (Course c : samples) db.insertCourse(c);

        // prereqs
        db.insertPrerequisite("COMP1400", "COMP1000");
        db.insertPrerequisite("COMP2540", "COMP1400");
        db.insertPrerequisite("COMP2650", "COMP1400");
        db.insertPrerequisite("COMP3150", "COMP2540");
        db.insertPrerequisite("COMP3220", "COMP2540");
        db.insertPrerequisite("COMP3300", "COMP2540");
        db.insertPrerequisite("COMP3300", "COMP2650");
        db.insertPrerequisite("COMP4200", "COMP3220");
        db.insertPrerequisite("COMP4990", "COMP3150");
        db.insertPrerequisite("COMP4990", "COMP3300");
    }

    public void run() {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1"  -> addCourse();
                case "2"  -> setPrerequisite();
                case "3"  -> viewAllCourses();
                case "4"  -> checkAvailable();
                case "5"  -> suggestedOrder();
                case "6"  -> recordGrade();
                case "7"  -> viewGPA();
                case "8"  -> whatIfGPA();
                case "9"  -> viewBySemester();
                case "10" -> { System.out.println("Bye!"); running = false; }
                default   -> System.out.println("Invalid option, try again.");
            }
        }
    }

    private void printBanner() {
        System.out.println("=============================");
        System.out.println("  CourseMap - Course Planner");
        System.out.println("=============================");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. Add Course");
        System.out.println("2. Set Prerequisite");
        System.out.println("3. View All Courses");
        System.out.println("4. Check Available Courses");
        System.out.println("5. Get Suggested Order");
        System.out.println("6. Record Grade");
        System.out.println("7. View GPA");
        System.out.println("8. What-If GPA Calculator");
        System.out.println("9. View by Semester");
        System.out.println("10. Exit");
        System.out.print("\nChoose an option: ");
    }

    private void addCourse() {
        System.out.print("Course code: ");
        String code = scanner.nextLine().trim().toUpperCase();
        System.out.print("Course name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Credits: ");
        double credits = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Semester (e.g. Fall 2024, or leave blank): ");
        String semester = scanner.nextLine().trim();
        if (semester.isEmpty()) semester = null;

        Course course = new Course(code, name, credits);
        course.setSemester(semester);
        db.insertCourse(course);
        courseMap.put(code, course);
        graph.addCourse(code);
        System.out.println("Added " + code + ".");
    }

    private void setPrerequisite() {
        System.out.print("Course code: ");
        String course = scanner.nextLine().trim().toUpperCase();
        System.out.print("Prerequisite code: ");
        String prereq = scanner.nextLine().trim().toUpperCase();

        if (!courseMap.containsKey(course) || !courseMap.containsKey(prereq)) {
            System.out.println("Both courses must exist first.");
            return;
        }

        graph.addPrerequisite(course, prereq);
        db.insertPrerequisite(course, prereq);

        // check for cycles
        if (graph.hasCycle()) {
            System.out.println("Warning: this creates a circular dependency!");
        } else {
            System.out.println("Set " + prereq + " as prerequisite for " + course + ".");
        }
    }

    private void viewAllCourses() {
        Set<String> completed = getCompletedCodes();
        Set<String> available = new HashSet<>(graph.getAvailableCourses(completed));

        System.out.println("\nAll courses:");
        for (Course c : courseMap.values().stream().sorted(Comparator.comparing(Course::getCode)).toList()) {
            String status;
            if (c.isCompleted()) status = "COMPLETED";
            else if (available.contains(c.getCode())) status = "AVAILABLE";
            else status = "PLANNED";
            System.out.println("  " + c + " {" + status + "}");
        }
    }

    private void checkAvailable() {
        Set<String> completed = getCompletedCodes();
        List<String> available = graph.getAvailableCourses(completed);

        if (available.isEmpty()) {
            System.out.println("\nNo available courses (either all done or prereqs not met).");
            return;
        }
        System.out.println("\nAvailable courses (prerequisites met):");
        for (String code : available) {
            Course c = courseMap.get(code);
            if (c != null) {
                System.out.println("  " + c.getCode() + " - " + c.getName() + " (" + c.getCredits() + " credits)");
            }
        }
    }

    private void suggestedOrder() {
        List<String> order = graph.getSuggestedOrder();
        if (order.isEmpty()) {
            System.out.println("\nNo courses in the system.");
            return;
        }
        System.out.println("\nSuggested course order:");
        for (int i = 0; i < order.size(); i++) {
            String code = order.get(i);
            Course c = courseMap.get(code);
            String name = c != null ? c.getName() : "Unknown";
            System.out.println("  " + (i + 1) + ". " + code + " - " + name);
        }
    }

    private void recordGrade() {
        System.out.print("Course code: ");
        String code = scanner.nextLine().trim().toUpperCase();
        if (!courseMap.containsKey(code)) {
            System.out.println("Course not found.");
            return;
        }
        System.out.print("Grade (A+, A, B+, B, B-, C+, C, C-, D+, D, D-, F): ");
        String grade = scanner.nextLine().trim().toUpperCase();

        db.updateGrade(code, grade);
        Course c = courseMap.get(code);
        c.setGrade(grade);
        c.setCompleted(true);
        System.out.println("Recorded " + grade + " for " + code + ".");
    }

    private void viewGPA() {
        List<Course> all = new ArrayList<>(courseMap.values());
        double gpa = GPACalculator.calculateCumulativeGPA(all);
        long completedCount = all.stream().filter(Course::isCompleted).count();
        System.out.println("\nCompleted courses: " + completedCount);
        System.out.printf("Cumulative GPA: %.2f%n", gpa);
    }

    private void whatIfGPA() {
        List<Course> completed = new ArrayList<>(courseMap.values().stream()
            .filter(Course::isCompleted).toList());
        System.out.print("Target GPA: ");
        double target = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Remaining credits: ");
        double remaining = Double.parseDouble(scanner.nextLine().trim());

        double needed = GPACalculator.whatIfGPA(completed, target, remaining);
        if (needed > 4.0) {
            System.out.printf("You'd need a %.2f GPA in your remaining %.0f credits — not possible (max is 4.0).%n", needed, remaining);
        } else if (needed < 0) {
            System.out.printf("You're already above your target! You could get a 0.0 and still make it.%n");
        } else {
            System.out.printf("You need a %.2f GPA in your remaining %.0f credits to hit %.2f overall.%n", needed, remaining, target);
        }
    }

    private void viewBySemester() {
        Map<String, Semester> semesters = new LinkedHashMap<>();
        String unplanned = "Unplanned";

        for (Course c : courseMap.values().stream().sorted(Comparator.comparing(Course::getCode)).toList()) {
            String sem = c.getSemester() != null ? c.getSemester() : unplanned;
            semesters.computeIfAbsent(sem, Semester::new).addCourse(c);
        }

        System.out.println();
        for (Semester s : semesters.values()) {
            System.out.print(s);
        }
    }

    private Set<String> getCompletedCodes() {
        return courseMap.values().stream()
            .filter(Course::isCompleted)
            .map(Course::getCode)
            .collect(Collectors.toSet());
    }

    public static void main(String[] args) {
        new CourseMap().run();
    }
}
