package edu.course.controller;

import edu.course.model.Course;
import edu.course.model.Student;
import java.util.List;
import java.util.stream.Collectors;

/** 仅供 Controller 使用的固定结构 JSON 序列化。 */
final class Json {
    private Json() {}

    static String quote(String value) {
        if (value == null) return "null";
        StringBuilder out = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20 || Character.isSurrogate(c)) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else out.append(c);
                }
            }
        }
        return out.append('"').toString();
    }

    static String student(Student s) {
        return "{\"studentId\":" + quote(s.studentId())
             + ",\"studentName\":" + quote(s.studentName()) + "}";
    }

    private static String course(Course c) {
        return "{\"courseId\":" + quote(c.courseId()) + ",\"courseName\":" + quote(c.courseName())
             + ",\"teacherName\":" + quote(c.teacherName()) + ",\"credits\":" + c.credits()
             + ",\"capacity\":" + c.capacity() + ",\"remaining\":" + c.remaining() + "}";
    }

    static String courses(List<Course> courses) {
        return courses.stream().map(Json::course).collect(Collectors.joining(",", "[", "]"));
    }
}
