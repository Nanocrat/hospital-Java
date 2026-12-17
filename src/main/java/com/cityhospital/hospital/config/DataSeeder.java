package com.cityhospital.hospital.config;

import com.cityhospital.hospital.model.*;
import com.cityhospital.hospital.repository.*;
import com.cityhospital.hospital.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Runs once when the app starts. If the database is empty, it adds demo data
 * so you can log in straight away. Every demo account's password is "password".
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserService userService;

    public DataSeeder(UserRepository userRepository, DepartmentRepository departmentRepository,
                      DoctorRepository doctorRepository, AppointmentRepository appointmentRepository,
                      UserService userService) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;   // already has data: do nothing
        }

        Department general = departmentRepository.save(new Department("General Medicine", "Check-ups and common illnesses."));
        Department cardio = departmentRepository.save(new Department("Cardiology", "Heart and blood vessel care."));
        departmentRepository.save(new Department("Pediatrics", "Medical care for children."));
        departmentRepository.save(new Department("Orthopedics", "Bones, joints and muscles."));

        newUser("System Admin", "admin@hospital.com", "0500000001", "male", null, "admin");
        User sara = newUser("Dr. Sara Ahmed", "sara@hospital.com", "0500000002", "female", null, "doctor");
        User omar = newUser("Dr. Omar Khalid", "omar@hospital.com", "0500000003", "male", null, "doctor");
        User ali = newUser("Ali Hassan", "patient@hospital.com", "0500000004", "male", LocalDate.of(1998, 4, 12), "patient");

        Doctor drSara = newDoctor(sara, general, "General Practitioner");
        Doctor drOmar = newDoctor(omar, cardio, "Cardiologist");

        newAppointment(ali, drSara, LocalDate.now().plusDays(7), "10:00", "Routine check-up");
        newAppointment(ali, drOmar, LocalDate.now().plusDays(8), "11:00", "Heart palpitations");
    }

    private User newUser(String name, String email, String phone, String gender, LocalDate dob, String role) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPhone(phone);
        u.setGender(gender);
        u.setDateOfBirth(dob);
        u.setRole(role);
        u.setPassword(userService.hash("password"));
        return userRepository.save(u);
    }

    private Doctor newDoctor(User user, Department dept, String specialization) {
        Doctor d = new Doctor();
        d.setUser(user);
        d.setDepartment(dept);
        d.setSpecialization(specialization);
        return doctorRepository.save(d);
    }

    private void newAppointment(User patient, Doctor doctor, LocalDate date, String time, String reason) {
        Appointment a = new Appointment();
        a.setPatient(patient);
        a.setDoctor(doctor);
        a.setAppointmentDate(date);
        a.setAppointmentTime(LocalTime.parse(time));
        a.setReason(reason);
        appointmentRepository.save(a);
    }
}
