package com.cityhospital.hospital.service;

import com.cityhospital.hospital.dto.BookingForm;
import com.cityhospital.hospital.model.Appointment;
import com.cityhospital.hospital.model.Doctor;
import com.cityhospital.hospital.model.User;
import com.cityhospital.hospital.repository.AppointmentRepository;
import com.cityhospital.hospital.repository.DoctorRepository;
import com.cityhospital.hospital.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/** The business rules for appointments. */
@Service
public class AppointmentService {

    /** The half-hour slots a patient can choose from. */
    public static final List<String> TIME_SLOTS = List.of(
            "09:00", "09:30", "10:00", "10:30", "11:00", "11:30", "12:00", "12:30",
            "13:00", "13:30", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30");

    public static final List<String> STATUSES = List.of("pending", "confirmed", "completed", "cancelled");

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository, UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    /**
     * Books an appointment. Returns an error message, or null when it worked.
     * (The simple field checks were already done by @Valid on the BookingForm.)
     */
    public String book(Long patientId, BookingForm form) {
        Optional<Doctor> doctor = doctorRepository.findById(form.getDoctorId());
        if (doctor.isEmpty()) {
            return "Please choose a doctor from the list.";
        }
        if (!TIME_SLOTS.contains(form.getAppointmentTime())) {
            return "Please choose a time from the list.";
        }
        LocalTime time = LocalTime.parse(form.getAppointmentTime());

        // Stop double booking: same doctor, same date, same time (cancelled ones don't count)
        if (appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
                doctor.get().getId(), form.getAppointmentDate(), time, "cancelled")) {
            return "Sorry, this doctor is already booked at that date and time.";
        }

        User patient = userRepository.findById(patientId).orElseThrow();
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor.get());
        appointment.setAppointmentDate(form.getAppointmentDate());
        appointment.setAppointmentTime(time);
        appointment.setReason(form.getReason().trim());
        appointmentRepository.save(appointment);
        return null;
    }

    /** A patient cancels their own pending/confirmed appointment. */
    public boolean cancel(Long patientId, Long appointmentId) {
        Optional<Appointment> found = appointmentRepository.findById(appointmentId);
        if (found.isEmpty()
                || !found.get().getPatient().getId().equals(patientId)   // not their appointment
                || !found.get().isCancellable()) {
            return false;
        }
        found.get().setStatus("cancelled");
        appointmentRepository.save(found.get());
        return true;
    }

    /** A doctor changes the status / notes of one of THEIR appointments. */
    public boolean updateByDoctor(Long doctorId, Long appointmentId, String status, String notes) {
        Optional<Appointment> found = appointmentRepository.findById(appointmentId);
        if (found.isEmpty() || !found.get().getDoctor().getId().equals(doctorId)) {
            return false;
        }
        found.get().setStatus(status);
        found.get().setDoctorNotes(notes);
        appointmentRepository.save(found.get());
        return true;
    }
}
