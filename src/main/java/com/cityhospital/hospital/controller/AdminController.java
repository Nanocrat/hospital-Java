package com.cityhospital.hospital.controller;

import com.cityhospital.hospital.dto.DoctorForm;
import com.cityhospital.hospital.model.Department;
import com.cityhospital.hospital.model.Doctor;
import com.cityhospital.hospital.model.User;
import com.cityhospital.hospital.repository.*;
import com.cityhospital.hospital.service.ActivityLogService;
import com.cityhospital.hospital.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Pages only admins can open (/admin/**). */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserService userService;
    private final ActivityLogService activityLog;

    public AdminController(UserRepository userRepository, DoctorRepository doctorRepository,
                           DepartmentRepository departmentRepository, AppointmentRepository appointmentRepository,
                           UserService userService, ActivityLogService activityLog) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.appointmentRepository = appointmentRepository;
        this.userService = userService;
        this.activityLog = activityLog;
    }

    // ==================== Dashboard (admin home page) ====================

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("countPatients", userRepository.countByRole("patient"));
        model.addAttribute("countDoctors", doctorRepository.count());
        model.addAttribute("countDepartments", departmentRepository.count());
        model.addAttribute("countAppointments", appointmentRepository.count());
        model.addAttribute("appointments", appointmentRepository.findAllByOrderByAppointmentDateDescAppointmentTimeDesc());
        return "admin/dashboard";
    }

    @PostMapping("/appointments/delete")
    public String deleteAppointment(@SessionAttribute("userId") Long adminId, @RequestParam Long id,
                                    RedirectAttributes redirect) {
        appointmentRepository.deleteById(id);
        activityLog.log(adminId, "Deleted appointment #" + id);
        redirect.addFlashAttribute("flash", "Appointment deleted.");
        return "redirect:/admin/dashboard";
    }

    // ==================== Doctors ====================

    @GetMapping("/doctors")
    public String doctors(Model model) {
        model.addAttribute("form", new DoctorForm());
        addDoctorLists(model);
        return "admin/doctors";
    }

    @PostMapping("/doctors/add")
    public String addDoctor(@SessionAttribute("userId") Long adminId,
                            @Valid @ModelAttribute("form") DoctorForm form, BindingResult result,
                            Model model, RedirectAttributes redirect) {
        if (form.getEmail() != null && userRepository.existsByEmail(form.getEmail().trim())) {
            result.rejectValue("email", "exists", "This email is already registered.");
        }
        if (form.getDepartmentId() != null && !departmentRepository.existsById(form.getDepartmentId())) {
            result.rejectValue("departmentId", "missing", "Please choose a valid department.");
        }
        if (result.hasErrors()) {
            addDoctorLists(model);
            return "admin/doctors";
        }
        userService.addDoctor(form);
        activityLog.log(adminId, "Added doctor " + form.getFullName());
        redirect.addFlashAttribute("flash", "Doctor added.");
        return "redirect:/admin/doctors";
    }

    @PostMapping("/doctors/delete")
    public String deleteDoctor(@SessionAttribute("userId") Long adminId, @RequestParam Long userId,
                               RedirectAttributes redirect) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent() && user.get().getRole().equals("doctor")) {
            // MySQL "ON DELETE CASCADE" also removes the doctor row and their appointments
            userRepository.delete(user.get());
            activityLog.log(adminId, "Deleted doctor " + user.get().getFullName());
            redirect.addFlashAttribute("flash", "Doctor deleted.");
        } else {
            redirect.addFlashAttribute("error", "Doctor not found.");
        }
        return "redirect:/admin/doctors";
    }

    private void addDoctorLists(Model model) {
        List<Doctor> doctors = doctorRepository.findAllByOrderByUserFullNameAsc();
        Map<Long, Long> appointmentCounts = new HashMap<>();
        for (Doctor d : doctors) {
            appointmentCounts.put(d.getId(), appointmentRepository.countByDoctorId(d.getId()));
        }
        model.addAttribute("doctors", doctors);
        model.addAttribute("appointmentCounts", appointmentCounts);
        model.addAttribute("departments", departmentRepository.findAllByOrderByNameAsc());
    }

    // ==================== Departments (add, edit, delete) ====================

    @GetMapping("/departments")
    public String departments(@RequestParam(required = false) Long edit, Model model) {
        // ?edit=3 fills the form with department 3, otherwise an empty "Add" form
        Department form = (edit == null) ? new Department()
                : departmentRepository.findById(edit).orElse(new Department());
        model.addAttribute("department", form);
        addDepartmentList(model);
        return "admin/departments";
    }

    @PostMapping("/departments/save")
    public String saveDepartment(@SessionAttribute("userId") Long adminId,
                                 @Valid @ModelAttribute("department") Department department, BindingResult result,
                                 Model model, RedirectAttributes redirect) {
        // The name must not belong to ANOTHER department
        if (department.getName() != null) {
            departmentRepository.findByName(department.getName().trim())
                    .filter(other -> !other.getId().equals(department.getId()))
                    .ifPresent(other -> result.rejectValue("name", "exists", "A department with this name already exists."));
        }
        if (result.hasErrors()) {
            addDepartmentList(model);
            return "admin/departments";
        }
        boolean isNew = department.getId() == null;
        department.setName(department.getName().trim());
        departmentRepository.save(department);   // INSERT if new, UPDATE if it has an id
        activityLog.log(adminId, (isNew ? "Added" : "Edited") + " department " + department.getName());
        redirect.addFlashAttribute("flash", isNew ? "Department added." : "Department updated.");
        return "redirect:/admin/departments";
    }

    @PostMapping("/departments/delete")
    public String deleteDepartment(@SessionAttribute("userId") Long adminId, @RequestParam Long id,
                                   RedirectAttributes redirect) {
        departmentRepository.findById(id).ifPresent(d -> {
            departmentRepository.delete(d);   // doctors in it keep working, with no department
            activityLog.log(adminId, "Deleted department " + d.getName());
        });
        redirect.addFlashAttribute("flash", "Department deleted.");
        return "redirect:/admin/departments";
    }

    private void addDepartmentList(Model model) {
        List<Department> departments = departmentRepository.findAllByOrderByNameAsc();
        Map<Long, Long> doctorCounts = new HashMap<>();
        for (Department d : departments) {
            doctorCounts.put(d.getId(), doctorRepository.countByDepartmentId(d.getId()));
        }
        model.addAttribute("departments", departments);
        model.addAttribute("doctorCounts", doctorCounts);
    }

    // ==================== Patients (search, delete) ====================

    @GetMapping("/patients")
    public String patients(@RequestParam(defaultValue = "") String search, Model model) {
        String s = search.trim();
        List<User> patients = s.isEmpty()
                ? userRepository.findByRoleOrderByCreatedAtDesc("patient")
                : userRepository.findByRoleAndFullNameContainingOrRoleAndEmailContainingOrderByCreatedAtDesc(
                        "patient", s, "patient", s);
        Map<Long, Long> appointmentCounts = new HashMap<>();
        for (User p : patients) {
            appointmentCounts.put(p.getId(), appointmentRepository.countByPatientId(p.getId()));
        }
        model.addAttribute("patients", patients);
        model.addAttribute("appointmentCounts", appointmentCounts);
        model.addAttribute("search", s);
        return "admin/patients";
    }

    @PostMapping("/patients/delete")
    public String deletePatient(@SessionAttribute("userId") Long adminId, @RequestParam Long id,
                                RedirectAttributes redirect) {
        Optional<User> user = userRepository.findById(id);
        if (user.isPresent() && user.get().getRole().equals("patient")) {
            userRepository.delete(user.get());   // their appointments are removed by CASCADE
            activityLog.log(adminId, "Deleted patient " + user.get().getFullName());
            redirect.addFlashAttribute("flash", "Patient deleted.");
        } else {
            redirect.addFlashAttribute("error", "Patient not found.");
        }
        return "redirect:/admin/patients";
    }
}
