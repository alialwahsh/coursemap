package coursemap;

import java.util.Map;

public class Course {
    private int id;
    private String code;
    private String name;
    private double credits;
    private String grade;     // null if not taken yet
    private String semester;  // null if not planned yet
    private boolean completed;

    private static final Map<String, Double> GRADE_MAP = Map.ofEntries(
        Map.entry("A+", 4.0),
        Map.entry("A",  3.7),
        Map.entry("B+", 3.3),
        Map.entry("B",  3.0),
        Map.entry("B-", 2.7),
        Map.entry("C+", 2.3),
        Map.entry("C",  2.0),
        Map.entry("C-", 1.7),
        Map.entry("D+", 1.3),
        Map.entry("D",  1.0),
        Map.entry("D-", 0.7),
        Map.entry("F",  0.0)
    );

    public Course(int id, String code, String name, double credits, String grade, String semester, boolean completed) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.grade = grade;
        this.semester = semester;
        this.completed = completed;
    }

    public Course(String code, String name, double credits) {
        this(0, code, name, credits, null, null, false);
    }

    public static double gradeToGPA(String grade) {
        if (grade == null) return 0.0;
        return GRADE_MAP.getOrDefault(grade.trim(), 0.0);
    }

    // getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getCredits() { return credits; }
    public void setCredits(double credits) { this.credits = credits; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    @Override
    public String toString() {
        String status = completed ? "Completed (" + grade + ")" :
                        semester != null ? "Planned (" + semester + ")" : "Not planned";
        return code + " - " + name + " (" + credits + " credits) [" + status + "]";
    }
}
