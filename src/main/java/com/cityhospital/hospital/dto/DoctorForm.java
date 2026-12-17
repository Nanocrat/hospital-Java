package com.cityhospital.hospital.dto;

import jakarta.validation.constraints.*;

/** What the admin fills in on the "Add doctor" form. */
public class DoctorForm {

    @NotBlank(message = "Full name is required.")
    @Size(min = 3, max = 100, message = "Full name must be 3 to 100 characters.")
    private String fullName;

    @NotBlank(message = "Email is required.")
    @Email(message = "Please enter a valid email address.")
    private String email;

    @NotBlank(message = "Phone is required.")
    @Pattern(regexp = "[0-9]{8,15}", message = "Phone must be 8 to 15 digits.")
    private String phone;

    @NotBlank(message = "Please choose a gender.")
    @Pattern(regexp = "male|female", message = "Please choose a gender.")
    private String gender;

    @NotNull(message = "Please choose a department.")
    private Long departmentId;

    @NotBlank(message = "Specialization is required.")
    @Size(min = 3, max = 100, message = "Specialization must be 3 to 100 characters.")
    private String specialization;

    @NotBlank(message = "Starting password is required.")
    @Size(min = 6, message = "Password must be at least 6 characters.")
    private String password;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
