package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.model.Student;
import edu.course.service.CourseService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {
    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        try {
            String type = request.getContentType();
            boolean form = type != null && "application/x-www-form-urlencoded".equalsIgnoreCase(type.split(";", 2)[0].trim());
            if (!form || request.getQueryString() != null) {
                invalid(request, response);
                return;
            }
            String[] ids = request.getParameterValues("studentId");
            String[] passwords = request.getParameterValues("password");
            if (ids == null || ids.length != 1 || ids[0].isBlank()
                || passwords == null || passwords.length != 1 || passwords[0].isBlank()) {
                invalid(request, response);
                return;
            }
            Student student = service.login(ids[0], passwords[0]);
            Responses.invalidate(request);
            if (student == null) {
                Responses.send(response, 401, "INVALID_CREDENTIALS", "学号或密码错误", "null");
                return;
            }
            HttpSession session = request.getSession(true);
            session.setMaxInactiveInterval(1800);
            session.setAttribute("studentId", student.studentId());
            Responses.send(response, 200, "SUCCESS", "登录成功", Json.student(student));
        } catch (RuntimeException e) {
            Responses.invalidate(request);
            getServletContext().log("Login request failed: " + e.getClass().getSimpleName());
            if (!response.isCommitted()) {
                response.reset();
                Responses.send(response, 500, "INTERNAL_ERROR", "服务器内部错误", "null");
            }
        }
    }

    private void invalid(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Responses.invalidate(request);
        Responses.send(response, 400, "INVALID_PARAMETER", "学号和密码参数无效", "null");
    }
}
