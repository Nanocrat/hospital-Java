package com.cityhospital.hospital.dto;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

/** What the patient fills in on the "Book appointment" page. */
public class BookingForm {

    @NotNull(message = "Please choose a doctor.")
    private Long doctorId;

    @NotNull(message = "Please choose a date.")
    @FutureOrPresent(message = "The date cannot be in the past.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate appointmentDate;

    @NotBlank(message = "Please choose a time.")
    private String appointmentTime;   // e.g. "09:30", must be one of the time slots

    @NotBlank(message = "Please enter a reason.")
    @Size(min = 5, max = 255, message = "Reason must be 5 to 255 characters.")
    private String reason;

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
    public LocalDate getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(LocalDate appointmentDate) { this.appointmentDate = appointmentDate; }
    public String getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(String appointmentTime) { this.appointmentTime = appointmentTime; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
