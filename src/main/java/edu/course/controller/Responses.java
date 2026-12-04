package edu.course.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

final class Responses {
    private Responses() {}

    static void send(HttpServletResponse response, int status, String code, String message, String data)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json; charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write("{\"code\":" + Json.quote(code) + ",\"message\":"
            + Json.quote(message) + ",\"data\":" + data + "}");
    }

    static void invalidate(HttpServletRequest request) {
        HttpSession old = request.getSession(false);
        if (old != null) {
            try { old.invalidate(); } catch (IllegalStateException ignored) { /* 已被并发请求失效。 */ }
        }
    }
}
