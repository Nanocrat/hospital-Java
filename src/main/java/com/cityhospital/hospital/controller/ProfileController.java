package com.cityhospital.hospital.controller;

import com.cityhospital.hospital.dto.ProfileForm;
import com.cityhospital.hospital.model.User;
import com.cityhospital.hospital.repository.ActivityLogRepository;
import com.cityhospital.hospital.repository.AppointmentRepository;
import com.cityhospital.hospital.repository.DoctorRepository;
import com.cityhospital.hospital.repository.UserRepository;
import com.cityhospital.hospital.service.ActivityLogService;
import com.cityhospital.hospital.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** "My profile" (different details per role) and "My history" pages, for every logged-in user. */
@Controller
public class ProfileController {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final ActivityLogRepository logRepository;
    private final UserService userService;
    private final ActivityLogService activityLog;

    public ProfileController(UserRepository userRepository, DoctorRepository doctorRepository,
                             AppointmentRepository appointmentRepository, ActivityLogRepository logRepository,
                             UserService userService, ActivityLogService activityLog) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.logRepository = logRepository;
        this.userService = userService;
        this.activityLog = activityLog;
    }

    @GetMapping("/profile")
    public String profile(@SessionAttribute("userId") Long userId, Model model) {
        User user = userRepository.findById(userId).orElseThrow();
        ProfileForm form = new ProfileForm();
        form.setFullName(user.getFullName());
        form.setPhone(user.getPhone());
        model.addAttribute("form", form);
        addProfileData(user, model);
        return "profile";
    }

    @PostMapping("/profile")
    public String saveProfile(@SessionAttribute("userId") Long userId,
                              @Valid @ModelAttribute("form") ProfileForm form, BindingResult result,
                              HttpSession session, Model model, RedirectAttributes redirect) {
        User user = userRepository.findById(userId).orElseThrow();
        if (result.hasErrors()) {
            addProfileData(user, model);
            return "profile";
        }
        userService.updateProfile(user, form);
        session.setAttribute("userName", user.getFullName());   // navbar shows the new name
        activityLog.log(userId, "Updated profile");
        redirect.addFlashAttribute("flash", "Profile updated.");
        return "redirect:/profile";
    }

    /** Puts the role-specific profile information in the model. */
    private void addProfileData(User user, Model model) {
        model.addAttribute("user", user);
        switch (user.getRole()) {
            case "doctor" -> doctorRepository.findByUserId(user.getId()).ifPresent(d -> {
                model.addAttribute("doctor", d);
                model.addAttribute("appointmentCount", appointmentRepository.countByDoctorId(d.getId()));
            });
            case "patient" -> model.addAttribute("appointmentCount",
                    appointmentRepository.countByPatientId(user.getId()));
            default -> model.addAttribute("userCount", userRepository.count());
        }
    }

    // ---------- Operations history ----------
    @GetMapping("/history")
    public String history(@SessionAttribute("userId") Long userId,
                          @SessionAttribute("userRole") String role, Model model) {
        // Admins see everyone's history, other users only their own
        model.addAttribute("logs", role.equals("admin")
                ? logRepository.findAllByOrderByIdDesc()
                : logRepository.findByUserIdOrderByIdDesc(userId));
        return "history";
    }
}
