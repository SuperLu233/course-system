package edu.course.dao;

import edu.course.model.Course;
import edu.course.model.StudentAccount;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;

/** 每次查询独立连接，所有数据库相关代码仅保留在 DAO 层。 */
public class CourseDao {
    public CourseDao() {}

    private Connection connect() throws SQLException {
        String url = System.getenv("COURSE_DB_URL");
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("Database configuration is unavailable");
        }
        Properties properties = new Properties();
        String user = System.getenv("COURSE_DB_USER");
        String password = System.getenv("COURSE_DB_PASSWORD");
        if (user != null) properties.setProperty("user", user);
        if (password != null) properties.setProperty("password", password);
        try {
            // WAR 内显式加载驱动，避免依赖 Tomcat 共享目录的 JAR。
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Database driver is unavailable");
        }
        return DriverManager.getConnection(url, properties);
    }

    public StudentAccount findStudentById(String studentId) {
        if (studentId == null || studentId.isEmpty()) return null;
        String sql = "SELECT student_id, student_name, password FROM students "
                   + "WHERE CAST(student_id AS BINARY) = CAST(? AS BINARY)";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, studentId);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) return null;
                String storedId = results.getString("student_id");
                if (!studentId.equals(storedId)) return null;
                return new StudentAccount(storedId, results.getString("student_name"),
                                          results.getString("password"));
            }
        } catch (SQLException e) {
            // 不传递可能带连接地址、凭证或 SQL 的驱动错误文本。
            throw new IllegalStateException("Database query failed");
        }
    }

    public List<Course> findAllCourses() {
        String sql = "SELECT course_id, course_name, teacher_name, credits, capacity, remaining "
                   + "FROM courses ORDER BY course_id ASC";
        List<Course> courses = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                courses.add(new Course(results.getString("course_id"), results.getString("course_name"),
                    results.getString("teacher_name"), results.getInt("credits"),
                    results.getInt("capacity"), results.getInt("remaining")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database query failed");
        }
        courses.sort(Comparator.comparing(Course::courseId));
        return List.copyOf(courses);
    }
}
