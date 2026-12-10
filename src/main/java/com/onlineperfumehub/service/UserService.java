package com.onlineperfumehub.service;

import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.onlineperfumehub.entity.User;
import com.onlineperfumehub.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    private static final Pattern NAME_PATTERN =
            Pattern.compile("^[A-Za-z]+(?:[ A-Za-z]*)$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9]{10}$");

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile(
                    "^[A-Za-z0-9._%+-]+@gmail\\.com$",
                    Pattern.CASE_INSENSITIVE
            );

    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile(
                    "^(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,}$"
            );

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User saveUser(User user) {

        String fullName = safeTrim(user.getFullName());

        String email = safeTrim(user.getEmail())
                .toLowerCase(Locale.ROOT);

        String password = user.getPassword() == null
                ? ""
                : user.getPassword();

        String phone = safeTrim(user.getPhone());

        if (fullName.isBlank()
                || !NAME_PATTERN.matcher(fullName).matches()) {

            throw new IllegalArgumentException(
                    "Full Name can contain only letters and spaces."
            );
        }

        if (!isValidGmail(email)) {

            throw new IllegalArgumentException(
                    "Please enter a valid Gmail address ending with @gmail.com."
            );
        }

        if (!PHONE_PATTERN.matcher(phone).matches()) {

            throw new IllegalArgumentException(
                    "Phone Number must contain exactly 10 digits."
            );
        }

        if (!PASSWORD_PATTERN.matcher(password).matches()) {

            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters, "
                    + "1 capital letter, 1 number and 1 special character."
            );
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {

            throw new IllegalArgumentException(
                    "An account with this Gmail address already exists."
            );
        }

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setRole("CUSTOMER");

        /*
         * The account is saved only after OTP verification.
         * Do not change this to true in this method.
         */

        if (!user.isEmailVerified()) {

            throw new IllegalArgumentException(
                    "Please verify your email before creating an account."
            );
        }

        return userRepository.save(user);
    }

    public User loginUser(String email, String password) {

        if (email == null || password == null) {
            return null;
        }

        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository
                .findByEmail(normalizedEmail)
                .orElse(null);

        if (user == null || user.getPassword() == null) {
            return null;
        }

        if (!user.getPassword().equals(password)) {
            return null;
        }

        if (user.getRole() == null
                || !user.getRole().equalsIgnoreCase("ADMIN")) {

            if (!user.isEmailVerified()) {
                return null;
            }
        }

        return user;
    }

    public User updateProfile(
            User user,
            String fullName,
            String phone,
            String address) {

        String cleanName = safeTrim(fullName);

        if (cleanName.isBlank()
                || !NAME_PATTERN.matcher(cleanName).matches()) {

            throw new IllegalArgumentException(
                    "Full Name can contain only letters and spaces."
            );
        }

        if (phone != null
                && !phone.isBlank()
                && !PHONE_PATTERN.matcher(phone.trim()).matches()) {

            throw new IllegalArgumentException(
                    "Phone Number must contain exactly 10 digits."
            );
        }

        user.setFullName(cleanName);

        user.setPhone(
                phone == null ? "" : phone.trim()
        );

        user.setAddress(
                address == null ? "" : address.trim()
        );

        return userRepository.save(user);
    }

    public boolean isValidGmail(String email) {

        return email != null
                && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    private String safeTrim(String value) {

        return value == null ? "" : value.trim();
    }
}