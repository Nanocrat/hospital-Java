package com.cityhospital.hospital.service;

import com.cityhospital.hospital.dto.DoctorForm;
import com.cityhospital.hospital.dto.ProfileForm;
import com.cityhospital.hospital.dto.RegisterForm;
import com.cityhospital.hospital.model.Doctor;
import com.cityhospital.hospital.model.User;
import com.cityhospital.hospital.repository.DepartmentRepository;
import com.cityhospital.hospital.repository.DoctorRepository;
import com.cityhospital.hospital.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

/** Accounts: register, log in, edit profile, and create doctor accounts. */
@Service
public class UserService {

    // BCrypt turns a password into a one-way hash (like PHP's password_hash)
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;

    public UserService(UserRepository userRepository, DoctorRepository doctorRepository,
                       DepartmentRepository departmentRepository) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
    }

    public String hash(String password) {
        return encoder.encode(password);
    }

    /** Returns the user if the email exists and the password matches the stored hash. */
    public Optional<User> login(String email, String password) {
        return userRepository.findByEmail(email.trim())
                .filter(user -> encoder.matches(password, user.getPassword()));
    }

    /** Creates a new patient account from the register form. */
    public User registerPatient(RegisterForm form) {
        User user = new User();
        user.setFullName(form.getFullName().trim());
        user.setEmail(form.getEmail().trim());
        user.setPhone(form.getPhone());
        user.setGender(form.getGender());
        user.setDateOfBirth(form.getDateOfBirth());
        user.setPassword(hash(form.getPassword()));
        user.setRole("patient");
        return userRepository.save(user);
    }

    public User updateProfile(User user, ProfileForm form) {
        user.setFullName(form.getFullName().trim());
        user.setPhone(form.getPhone());
        if (!form.getNewPassword().isEmpty()) {
            user.setPassword(hash(form.getNewPassword()));
        }
        return userRepository.save(user);
    }

    /**
     * Creates the user row AND the doctor row. @Transactional means both are saved,
     * or (if anything fails) neither is.
     */
    @Transactional
    public void addDoctor(DoctorForm form) {
        User user = new User();
        user.setFullName(form.getFullName().trim());
        user.setEmail(form.getEmail().trim());
        user.setPhone(form.getPhone());
        user.setGender(form.getGender());
        user.setPassword(hash(form.getPassword()));
        user.setRole("doctor");
        userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setDepartment(departmentRepository.findById(form.getDepartmentId()).orElseThrow());
        doctor.setSpecialization(form.getSpecialization().trim());
        doctorRepository.save(doctor);
    }
}
