package com.cityhospital.hospital.dto;

import jakarta.validation.constraints.*;

/** The editable fields on the "My profile" page. */
public class ProfileForm {

    @NotBlank(message = "Full name is required.")
    @Size(min = 3, max = 100, message = "Full name must be 3 to 100 characters.")
    private String fullName;

    @NotBlank(message = "Phone is required.")
    @Pattern(regexp = "[0-9]{8,15}", message = "Phone must be 8 to 15 digits.")
    private String phone;

    // Empty = keep the old password. Otherwise at least 6 characters.
    @Pattern(regexp = "^$|.{6,}", message = "New password must be at least 6 characters.")
    private String newPassword;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}
