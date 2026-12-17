package com.cityhospital.hospital.config;

import com.cityhospital.hospital.repository.DoctorRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * The @ModelAttribute methods here run for EVERY page, so the shared
 * navbar (templates/fragments/layout.html) always has what it needs.
 */
@ControllerAdvice
public class GlobalModelAdvice {

    private final DoctorRepository doctorRepository;

    public GlobalModelAdvice(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @ModelAttribute("currentRole")
    public Object currentRole(HttpSession session) {
        return session.getAttribute("userRole");
    }

    @ModelAttribute("currentName")
    public Object currentName(HttpSession session) {
        return session.getAttribute("userName");
    }

    // Used to highlight the active link in the navbar
    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }

    /** The small picture in the browser tab changes with who is logged in. */
    @ModelAttribute("tabIcon")
    public String tabIcon(HttpSession session) {
        Object role = session.getAttribute("userRole");
        if ("admin".equals(role)) return "hospital_shi1.png";     // admin logo
        if ("patient".equals(role)) return "hospital_shi2.png";   // pharmacy
        if ("doctor".equals(role)) {
            // Doctors get the icon of their own department
            Long userId = (Long) session.getAttribute("userId");
            String dept = doctorRepository.findByUserId(userId)
                    .map(d -> d.getDepartment() == null ? "" : d.getDepartment().getName())
                    .orElse("");
            if (dept.equals("Cardiology")) return "hospital_shi4.png";        // heart
            if (dept.equals("General Medicine")) return "hospital_shi3.png";  // general medicine
        }
        return "hospital_shi5.png";                                // hospital logo
    }
}
