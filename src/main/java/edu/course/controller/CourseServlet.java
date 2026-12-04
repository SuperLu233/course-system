package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.service.CourseService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/api/courses")
public class CourseServlet extends HttpServlet {
    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            HttpSession session = request.getSession(false);
            Object id = session == null ? null : session.getAttribute("studentId");
            if (!(id instanceof String studentId) || studentId.isEmpty()) {
                Responses.send(response, 401, "UNAUTHORIZED", "请先登录", "null");
                return;
            }
            Responses.send(response, 200, "SUCCESS", "查询成功", Json.courses(service.getAvailableCourses()));
        } catch (RuntimeException e) {
            getServletContext().log("Course request failed: " + e.getClass().getSimpleName());
            if (!response.isCommitted()) {
                response.reset();
                Responses.send(response, 500, "INTERNAL_ERROR", "服务器内部错误", "null");
            }
        }
    }
}
