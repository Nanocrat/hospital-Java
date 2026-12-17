package com.cityhospital.hospital.controller;

import com.cityhospital.hospital.dto.RegisterForm;
import com.cityhospital.hospital.model.User;
import com.cityhospital.hospital.repository.DepartmentRepository;
import com.cityhospital.hospital.repository.UserRepository;
import com.cityhospital.hospital.service.ActivityLogService;
import com.cityhospital.hospital.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Optional;

/** Home page, register, login and logout. */
@Controller
public class AuthController {

    // Name of the "remember my email" cookie (the bonus task)
    public static final String EMAIL_COOKIE = "rememberedEmail";

    private final UserService userService;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final ActivityLogService activityLog;

    public AuthController(UserService userService, UserRepository userRepository,
                          DepartmentRepository departmentRepository, ActivityLogService activityLog) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.activityLog = activityLog;
    }

    /** Where each role lands after logging in (their own home page). */
    public static String homeFor(String role) {
        return switch (role) {
            case "admin" -> "/admin/dashboard";
            case "doctor" -> "/doctor/appointments";
            default -> "/patient/appointments";
        };
    }

    // ---------- Home page ----------
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("departments", departmentRepository.findAllByOrderByNameAsc());
        return "index";   // -> templates/index.html
    }

    // ---------- Login ----------
    @GetMapping("/login")
    public String loginPage(@CookieValue(value = EMAIL_COOKIE, defaultValue = "") String rememberedEmail,
                            Model model) {
        // COOKIE: if the browser sent our cookie, pre-fill the email box
        model.addAttribute("email", rememberedEmail);
        model.addAttribute("remember", !rememberedEmail.isEmpty());
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        @RequestParam(defaultValue = "false") boolean remember,
                        HttpServletRequest request, HttpServletResponse response, Model model) {

        // Validation
        String error = null;
        if (email.isBlank() || password.isEmpty()) {
            error = "Please enter your email and password.";
        } else if (!email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            error = "Please enter a valid email address.";
        }

        Optional<User> user = Optional.empty();
        if (error == null) {
            user = userService.login(email, password);
            if (user.isEmpty()) error = "Wrong email or password.";
        }

        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("email", email);
            model.addAttribute("remember", remember);
            return "login";
        }

        // SESSION: remember who is logged in. changeSessionId() gives a fresh
        // session id after login (stops "session fixation" attacks).
        request.changeSessionId();
        HttpSession session = request.getSession();
        session.setAttribute("userId", user.get().getId());
        session.setAttribute("userName", user.get().getFullName());
        session.setAttribute("userRole", user.get().getRole());

        // COOKIE: save or forget the email for next time
        Cookie cookie = new Cookie(EMAIL_COOKIE, remember ? user.get().getEmail() : "");
        cookie.setPath("/");
        cookie.setHttpOnly(true);                         // JavaScript can't read it
        cookie.setMaxAge(remember ? 30 * 24 * 60 * 60 : 0); // 30 days, or 0 = delete now
        response.addCookie(cookie);

        activityLog.log(user.get().getId(), "Logged in");
        return "redirect:" + homeFor(user.get().getRole());
    }

    // ---------- Logout ----------
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (userId != null) {
            activityLog.log((Long) userId, "Logged out");
        }
        session.invalidate();   // throw away all session data
        return "redirect:/login";
    }

    // ---------- Register (patients only) ----------
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result,
                           RedirectAttributes redirect) {

        // Extra checks that annotations can't do on their own
        if (form.getConfirmPassword() != null && !form.getConfirmPassword().equals(form.getPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match.");
        }
        if (form.getEmail() != null && userRepository.existsByEmail(form.getEmail().trim())) {
            result.rejectValue("email", "exists", "This email is already registered.");
        }

        if (result.hasErrors()) {
            return "register";   // show the form again with the error messages
        }

        User user = userService.registerPatient(form);
        activityLog.log(user.getId(), "Registered a new patient account");
        redirect.addFlashAttribute("flash", "Account created! You can now log in.");
        return "redirect:/login";
    }
}
