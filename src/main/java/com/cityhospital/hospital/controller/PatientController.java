package com.cityhospital.hospital.controller;

import com.cityhospital.hospital.dto.BookingForm;
import com.cityhospital.hospital.repository.AppointmentRepository;
import com.cityhospital.hospital.repository.DoctorRepository;
import com.cityhospital.hospital.service.ActivityLogService;
import com.cityhospital.hospital.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages only patients can open (the AuthInterceptor checks the role for /patient/**). */
@Controller
@RequestMapping("/patient")
public class PatientController {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentService appointmentService;
    private final ActivityLogService activityLog;

    public PatientController(AppointmentRepository appointmentRepository, DoctorRepository doctorRepository,
                             AppointmentService appointmentService, ActivityLogService activityLog) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentService = appointmentService;
        this.activityLog = activityLog;
    }

    // Patient home page: my appointments
    @GetMapping("/appointments")
    public String myAppointments(@SessionAttribute("userId") Long userId, Model model) {
        model.addAttribute("appointments",
                appointmentRepository.findByPatientIdOrderByAppointmentDateDescAppointmentTimeDesc(userId));
        return "patient/appointments";
    }

    @GetMapping("/book")
    public String bookPage(Model model) {
        model.addAttribute("form", new BookingForm());
        addBookingLists(model);
        return "patient/book";
    }

    @PostMapping("/book")
    public String book(@SessionAttribute("userId") Long userId,
                       @Valid @ModelAttribute("form") BookingForm form, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            String error = appointmentService.book(userId, form);
            if (error == null) {
                activityLog.log(userId, "Booked an appointment on " + form.getAppointmentDate()
                        + " at " + form.getAppointmentTime());
                redirect.addFlashAttribute("flash", "Appointment booked! The doctor will confirm it soon.");
                return "redirect:/patient/appointments";
            }
            result.reject("booking", error);   // a "global" error, not tied to one field
        }
        addBookingLists(model);
        return "patient/book";
    }

    @PostMapping("/cancel")
    public String cancel(@SessionAttribute("userId") Long userId, @RequestParam Long id,
                         RedirectAttributes redirect) {
        if (appointmentService.cancel(userId, id)) {
            activityLog.log(userId, "Cancelled appointment #" + id);
            redirect.addFlashAttribute("flash", "Appointment cancelled.");
        } else {
            redirect.addFlashAttribute("error", "This appointment could not be cancelled.");
        }
        return "redirect:/patient/appointments";
    }

    private void addBookingLists(Model model) {
        model.addAttribute("doctors", doctorRepository.findAllByOrderByUserFullNameAsc());
        model.addAttribute("times", AppointmentService.TIME_SLOTS);
    }
}
