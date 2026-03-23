package coursemap;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:coursemap.db";

    public DatabaseManager() {
        initializeDatabase();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS courses (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    code TEXT UNIQUE,
                    name TEXT,
                    credits REAL,
                    grade TEXT,
                    semester TEXT,
                    completed INTEGER
                )
            """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS prerequisites (
                    course_code TEXT,
                    prereq_code TEXT,
                    PRIMARY KEY (course_code, prereq_code)
                )
            """);
        } catch (SQLException e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
        }
    }

    public void insertCourse(Course course) {
        String sql = "INSERT OR REPLACE INTO courses (code, name, credits, grade, semester, completed) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getCode());
            ps.setString(2, course.getName());
            ps.setDouble(3, course.getCredits());
            ps.setString(4, course.getGrade());
            ps.setString(5, course.getSemester());
            ps.setInt(6, course.isCompleted() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to insert course: " + e.getMessage());
        }
    }

    public void insertPrerequisite(String courseCode, String prereqCode) {
        String sql = "INSERT OR IGNORE INTO prerequisites (course_code, prereq_code) VALUES (?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            ps.setString(2, prereqCode);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to insert prerequisite: " + e.getMessage());
        }
    }

    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT id, code, name, credits, grade, semester, completed FROM courses ORDER BY code";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                courses.add(new Course(
                    rs.getInt("id"),
                    rs.getString("code"),
                    rs.getString("name"),
                    rs.getDouble("credits"),
                    rs.getString("grade"),
                    rs.getString("semester"),
                    rs.getInt("completed") == 1
                ));
            }
        } catch (SQLException e) {
            System.err.println("Failed to get courses: " + e.getMessage());
        }
        return courses;
    }

    public List<Course> getCompletedCourses() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT id, code, name, credits, grade, semester, completed FROM courses WHERE completed = 1 ORDER BY code";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                courses.add(new Course(
                    rs.getInt("id"),
                    rs.getString("code"),
                    rs.getString("name"),
                    rs.getDouble("credits"),
                    rs.getString("grade"),
                    rs.getString("semester"),
                    true
                ));
            }
        } catch (SQLException e) {
            System.err.println("Failed to get completed courses: " + e.getMessage());
        }
        return courses;
    }

    // returns pairs of [courseCode, prereqCode]
    public List<String[]> getAllPrerequisites() {
        List<String[]> prereqs = new ArrayList<>();
        String sql = "SELECT course_code, prereq_code FROM prerequisites";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                prereqs.add(new String[]{rs.getString("course_code"), rs.getString("prereq_code")});
            }
        } catch (SQLException e) {
            System.err.println("Failed to get prerequisites: " + e.getMessage());
        }
        return prereqs;
    }

    public void updateGrade(String code, String grade) {
        String sql = "UPDATE courses SET grade = ?, completed = 1 WHERE code = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, grade);
            ps.setString(2, code);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to update grade: " + e.getMessage());
        }
    }

    public void deleteCourse(String code) {
        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM courses WHERE code = ?")) {
                ps.setString(1, code);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM prerequisites WHERE course_code = ? OR prereq_code = ?")) {
                ps.setString(1, code);
                ps.setString(2, code);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("Failed to delete course: " + e.getMessage());
        }
    }
}
