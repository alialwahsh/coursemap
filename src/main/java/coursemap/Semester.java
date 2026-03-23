package coursemap;

import java.util.ArrayList;
import java.util.List;

public class Semester {
    private final String name;
    private final List<Course> courses;

    public Semester(String name) {
        this.name = name;
        this.courses = new ArrayList<>();
    }

    public String getName() { return name; }
    public List<Course> getCourses() { return courses; }

    public void addCourse(Course course) {
        courses.add(course);
    }

    public double getTotalCredits() {
        return courses.stream().mapToDouble(Course::getCredits).sum();
    }

    public double getSemesterGPA() {
        return GPACalculator.calculateGPA(courses);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("--- ").append(name).append(" ---\n");
        sb.append("Credits: ").append(getTotalCredits());
        double gpa = getSemesterGPA();
        if (gpa > 0) sb.append(" | GPA: ").append(String.format("%.2f", gpa));
        sb.append("\n");
        for (Course c : courses) {
            sb.append("  ").append(c).append("\n");
        }
        return sb.toString();
    }
}
