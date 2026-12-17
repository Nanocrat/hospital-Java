package com.cityhospital.hospital.controller;

import com.cityhospital.hospital.model.Doctor;
import com.cityhospital.hospital.repository.AppointmentRepository;
import com.cityhospital.hospital.repository.DoctorRepository;
import com.cityhospital.hospital.service.ActivityLogService;
import com.cityhospital.hospital.service.AppointmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages only doctors can open (/doctor/**). */
@Controller
@RequestMapping("/doctor")
public class DoctorController {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final AppointmentService appointmentService;
    private final ActivityLogService activityLog;

    public DoctorController(DoctorRepository doctorRepository, AppointmentRepository appointmentRepository,
                            AppointmentService appointmentService, ActivityLogService activityLog) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.appointmentService = appointmentService;
        this.activityLog = activityLog;
    }

    // Doctor home page: appointments booked with me
    @GetMapping("/appointments")
    public String appointments(@SessionAttribute("userId") Long userId, Model model) {
        Doctor doctor = doctorRepository.findByUserId(userId).orElseThrow();
        model.addAttribute("appointments",
                appointmentRepository.findByDoctorIdOrderByAppointmentDateAscAppointmentTimeAsc(doctor.getId()));
        model.addAttribute("statuses", AppointmentService.STATUSES);
        return "doctor/appointments";
    }

    @PostMapping("/update")
    public String update(@SessionAttribute("userId") Long userId,
                         @RequestParam Long appointmentId,
                         @RequestParam String status,
                         @RequestParam(defaultValue = "") String doctorNotes,
                         RedirectAttributes redirect) {
        // Validation
        if (!AppointmentService.STATUSES.contains(status)) {
            redirect.addFlashAttribute("error", "Invalid status.");
        } else if (doctorNotes.length() > 1000) {
            redirect.addFlashAttribute("error", "Notes can be at most 1000 characters.");
        } else {
            Doctor doctor = doctorRepository.findByUserId(userId).orElseThrow();
            // The service checks the appointment really belongs to this doctor
            if (appointmentService.updateByDoctor(doctor.getId(), appointmentId, status, doctorNotes.trim())) {
                activityLog.log(userId, "Set appointment #" + appointmentId + " to " + status);
                redirect.addFlashAttribute("flash", "Appointment updated.");
            } else {
                redirect.addFlashAttribute("error", "Appointment not found.");
            }
        }
        return "redirect:/doctor/appointments";
    }
}
