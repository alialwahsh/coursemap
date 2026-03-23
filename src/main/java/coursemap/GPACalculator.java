package coursemap;

import java.util.List;

public class GPACalculator {

    public static double calculateGPA(List<Course> courses) {
        double totalPoints = 0;
        double totalCredits = 0;
        for (Course c : courses) {
            if (!c.isCompleted() || c.getGrade() == null) continue; // skip courses with no grade
            double gpa = Course.gradeToGPA(c.getGrade());
            totalPoints += gpa * c.getCredits();
            totalCredits += c.getCredits();
        }
        if (totalCredits == 0) return 0.0;
        return totalPoints / totalCredits;
    }

    public static double calculateCumulativeGPA(List<Course> allCourses) {
        return calculateGPA(allCourses);
    }

    // figure out what GPA you need in remaining courses to hit your target
    public static double whatIfGPA(List<Course> completed, double targetGPA, double remainingCredits) {
        double completedPoints = 0;
        double completedCredits = 0;
        for (Course c : completed) {
            if (!c.isCompleted() || c.getGrade() == null) continue;
            completedPoints += Course.gradeToGPA(c.getGrade()) * c.getCredits();
            completedCredits += c.getCredits();
        }
        double totalCredits = completedCredits + remainingCredits;
        double neededPoints = targetGPA * totalCredits - completedPoints;
        if (remainingCredits == 0) return 0.0;
        return neededPoints / remainingCredits;
    }
}
