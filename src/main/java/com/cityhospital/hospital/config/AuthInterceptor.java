package com.cityhospital.hospital.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Runs BEFORE every protected controller method (see WebConfig for which URLs).
 * 1. Not logged in?            -> send to the login page.
 * 2. Wrong role for this URL?  -> send to the home page.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        Object role = request.getSession().getAttribute("userRole");

        if (role == null) {
            response.sendRedirect("/login");
            return false;   // stop: the controller is not called
        }

        String path = request.getRequestURI();
        if ((path.startsWith("/admin") && !role.equals("admin"))
                || (path.startsWith("/doctor") && !role.equals("doctor"))
                || (path.startsWith("/patient") && !role.equals("patient"))) {
            response.sendRedirect("/");
            return false;
        }

        return true;        // allowed: carry on to the controller
    }
}
