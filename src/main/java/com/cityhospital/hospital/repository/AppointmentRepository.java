package com.cityhospital.hospital.repository;

import com.cityhospital.hospital.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // A patient's own appointments, newest first
    List<Appointment> findByPatientIdOrderByAppointmentDateDescAppointmentTimeDesc(Long patientId);

    // A doctor's appointments, soonest first
    List<Appointment> findByDoctorIdOrderByAppointmentDateAscAppointmentTimeAsc(Long doctorId);

    // Every appointment (admin dashboard)
    List<Appointment> findAllByOrderByAppointmentDateDescAppointmentTimeDesc();

    // Double-booking check: is this doctor already busy at this date and time?
    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
            Long doctorId, LocalDate date, LocalTime time, String status);

    long countByPatientId(Long patientId);

    long countByDoctorId(Long doctorId);
}
