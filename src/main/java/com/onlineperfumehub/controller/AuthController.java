package com.onlineperfumehub.controller;

import com.onlineperfumehub.entity.Order;
import com.onlineperfumehub.entity.User;
import com.onlineperfumehub.repository.UserRepository;
import com.onlineperfumehub.service.EmailService;
import com.onlineperfumehub.service.OrderService;
import com.onlineperfumehub.service.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class AuthController {

    private final UserService service;
    private final UserRepository userRepository;
    private final EmailService emailVerificationService;
    private final OrderService orderService;

    // ADMIN LOGIN CREDENTIALS

    private static final String ADMIN_EMAIL = "admin@gmail.com";
    private static final String ADMIN_PASSWORD = "Admin@123";
    private static final String ADMIN_NAME = "Perfume Hub Admin";

    // OTP SESSION SETTINGS

    private static final String PENDING_USER =
            "pendingRegistrationUser";

    private static final String OTP_SESSION =
            "emailVerificationCode";

    private static final String OTP_EXPIRY_SESSION =
            "emailVerificationExpiry";

    private static final String OTP_ATTEMPTS_SESSION =
            "emailVerificationAttempts";

    private static final long OTP_VALIDITY_MILLIS =
            5 * 60 * 1000L;

    private static final int MAX_OTP_ATTEMPTS = 5;

    // CONSTRUCTOR

    public AuthController(
            UserService service,
            UserRepository userRepository,
            EmailService emailVerificationService,
            OrderService orderService) {

        this.service = service;
        this.userRepository = userRepository;
        this.emailVerificationService = emailVerificationService;
        this.orderService = orderService;
    }

    // HOME / SPLASH PAGE

    @GetMapping("/")
    public String home() {
        return "customer/splash";
    }

    @GetMapping("/splash")
    public String splash() {
        return "customer/splash";
    }

    // LOGIN PAGE

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(name = "returnTo", required = false)
            String returnTo,

            @RequestParam(name = "registered", required = false)
            String registered,

            @RequestParam(name = "logout", required = false)
            String logout,

            HttpSession session,
            Model model) {

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (loggedInUser instanceof User) {

            User user = (User) loggedInUser;

            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                return "redirect:/admin";
            }

            return "redirect:/dashboard";
        }

        String safeDestination = safeReturnTo(returnTo);

        if (safeDestination != null) {
            model.addAttribute("returnTo", safeDestination);
        } else {
            model.addAttribute("returnTo", "");
        }

        if (registered != null) {
            model.addAttribute("registered", registered);
        }

        if (logout != null) {
            model.addAttribute(
                    "logoutMessage",
                    "You have been logged out successfully."
            );
        }

        return "customer/login";
    }

    // LOGIN PROCESS

    @PostMapping("/login")
    public String processLogin(
            @RequestParam("email") String email,
            @RequestParam("password") String password,

            @RequestParam(name = "returnTo", required = false)
            String returnTo,

            HttpSession session,
            Model model) {

        String normalizedEmail =
                email == null ? "" : email.trim();

        String enteredPassword =
                password == null ? "" : password;

        // ADMIN LOGIN

        if (normalizedEmail.equalsIgnoreCase(ADMIN_EMAIL)) {

            if (enteredPassword.equals(ADMIN_PASSWORD)) {

                User admin = new User();
                admin.setFullName(ADMIN_NAME);
                admin.setEmail(ADMIN_EMAIL);
                admin.setRole("ADMIN");

                session.setAttribute("loggedInUser", admin);
                session.setAttribute("isAdmin", true);

                return "redirect:/admin";
            }

            model.addAttribute(
                    "error",
                    "Invalid Email or Password."
            );

            model.addAttribute("email", normalizedEmail);

            return "customer/login";
        }

        // CUSTOMER VALIDATION

        if (normalizedEmail.isEmpty() || enteredPassword.isEmpty()) {

            model.addAttribute(
                    "error",
                    "Please enter your email and password."
            );

            return "customer/login";
        }

        if (!service.isValidGmail(normalizedEmail)) {

            model.addAttribute(
                    "error",
                    "Please enter a valid Gmail address."
            );

            model.addAttribute("email", normalizedEmail);

            return "customer/login";
        }

        // CUSTOMER AUTHENTICATION

        User user = service.loginUser(
                normalizedEmail,
                enteredPassword
        );

        if (user == null) {

            model.addAttribute(
                    "error",
                    "Invalid Email or Password."
            );

            model.addAttribute("email", normalizedEmail);

            return "customer/login";
        }

        // ADMIN ROLE CHECK

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {

            session.setAttribute("loggedInUser", user);
            session.setAttribute("isAdmin", true);

            return "redirect:/admin";
        }

        // CUSTOMER SESSION

        session.setAttribute("loggedInUser", user);
        session.setAttribute("isAdmin", false);

        String safeDestination = safeReturnTo(returnTo);

        if (safeDestination != null) {
            return "redirect:" + safeDestination;
        }

        return "redirect:/dashboard";
    }

    // REGISTER PAGE

    @GetMapping("/register")
    public String registerPage(
            HttpSession session,
            Model model) {

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (loggedInUser instanceof User) {

            User user = (User) loggedInUser;

            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                return "redirect:/admin";
            }

            return "redirect:/dashboard";
        }

        if (session.getAttribute(PENDING_USER) instanceof User) {
            return "redirect:/verify-email";
        }

        model.addAttribute("user", new User());

        return "customer/register";
    }

    // REGISTRATION PROCESS

    @PostMapping("/register")
    public String processRegister(
            @ModelAttribute("user") User user,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (session.getAttribute("loggedInUser") != null) {

            Object loggedInUser =
                    session.getAttribute("loggedInUser");

            if (loggedInUser instanceof User
                    && "ADMIN".equalsIgnoreCase(
                            ((User) loggedInUser).getRole())) {

                return "redirect:/admin";
            }

            return "redirect:/dashboard";
        }

        String fullName = user.getFullName() == null
                ? ""
                : user.getFullName().trim();

        String email = user.getEmail() == null
                ? ""
                : user.getEmail().trim().toLowerCase();

        String password = user.getPassword() == null
                ? ""
                : user.getPassword();

        String phone = user.getPhone() == null
                ? ""
                : user.getPhone().trim();

        String address = user.getAddress() == null
                ? ""
                : user.getAddress().trim();

        // REQUIRED FIELDS

        if (fullName.isEmpty()
                || email.isEmpty()
                || password.isEmpty()) {

            model.addAttribute(
                    "error",
                    "Please fill in all required fields."
            );

            model.addAttribute("user", user);

            return "customer/register";
        }

        // GMAIL VALIDATION

        if (!service.isValidGmail(email)) {

            model.addAttribute(
                    "error",
                    "Please enter a valid Gmail address ending with @gmail.com."
            );

            model.addAttribute("user", user);

            return "customer/register";
        }

        // DUPLICATE EMAIL CHECK

        if (userRepository.existsByEmailIgnoreCase(email)) {

            model.addAttribute(
                    "error",
                    "This email address is already registered. Please log in."
            );

            model.addAttribute("user", user);

            return "customer/register";
        }

        // KEEP REGISTRATION DETAILS

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(password);
        user.setPhone(phone);
        user.setAddress(address);
        user.setRole("CUSTOMER");
        user.setEmailVerified(false);

        // VALIDATE DETAILS BEFORE SENDING OTP

        try {

            validateRegistrationDetails(user);

        } catch (IllegalArgumentException exception) {

            model.addAttribute("error", exception.getMessage());
            model.addAttribute("user", user);

            return "customer/register";
        }

        // GENERATE AND SEND OTP

        try {

            String otp = emailVerificationService.generateOtp();

            emailVerificationService.sendVerificationCode(
                    email,
                    fullName,
                    otp
            );

            session.setAttribute(PENDING_USER, user);
            session.setAttribute(OTP_SESSION, otp);

            session.setAttribute(
                    OTP_EXPIRY_SESSION,
                    System.currentTimeMillis() + OTP_VALIDITY_MILLIS
            );

            session.setAttribute(OTP_ATTEMPTS_SESSION, 0);

            redirectAttributes.addFlashAttribute(
                    "verificationMessage",
                    "A 6-digit verification code has been sent to your Gmail."
            );

            return "redirect:/verify-email";

        } catch (Exception exception) {

            System.err.println("Registration OTP email failed.");
            exception.printStackTrace();

            model.addAttribute(
                    "error",
                    "We could not send the verification email. "
                            + "Please check your Gmail settings and try again."
            );

            model.addAttribute("user", user);

            return "customer/register";
        }
    }

    // VALIDATE REGISTRATION DETAILS

    private void validateRegistrationDetails(User user) {

        String fullName = user.getFullName();
        String email = user.getEmail();
        String password = user.getPassword();
        String phone = user.getPhone();

        if (fullName == null
                || fullName.isBlank()
                || !fullName.matches("^[A-Za-z]+(?:[ A-Za-z]*)$")) {

            throw new IllegalArgumentException(
                    "Full Name can contain only letters and spaces."
            );
        }

        if (!service.isValidGmail(email)) {

            throw new IllegalArgumentException(
                    "Please enter a valid Gmail address."
            );
        }

        if (password == null
                || !password.matches(
                        "^(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,}$")) {

            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters, "
                            + "one capital letter, one number and one special character."
            );
        }

        if (phone != null
                && !phone.isBlank()
                && !phone.matches("^[0-9]{10}$")) {

            throw new IllegalArgumentException(
                    "Phone Number must contain exactly 10 digits."
            );
        }
    }

    // VERIFY EMAIL PAGE

    @GetMapping("/verify-email")
    public String verifyEmailPage(
            HttpSession session,
            Model model) {

        Object pendingObject = session.getAttribute(PENDING_USER);

        if (!(pendingObject instanceof User)) {
            return "redirect:/register";
        }

        User pendingUser = (User) pendingObject;

        model.addAttribute("email", pendingUser.getEmail());

        return "customer/verify-email";
    }

    // VERIFY OTP

    @PostMapping("/verify-email")
    public String verifyEmail(
            @RequestParam("code") String submittedCode,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Object pendingObject = session.getAttribute(PENDING_USER);

        if (!(pendingObject instanceof User)) {
            return "redirect:/register";
        }

        User pendingUser = (User) pendingObject;

        model.addAttribute("email", pendingUser.getEmail());

        Object savedCodeObject = session.getAttribute(OTP_SESSION);
        Object expiryObject = session.getAttribute(OTP_EXPIRY_SESSION);

        // CHECK OTP EXISTS AND HAS NOT EXPIRED

        if (!(savedCodeObject instanceof String)
                || !(expiryObject instanceof Long)
                || System.currentTimeMillis() > (Long) expiryObject) {

            clearOtpSession(session);

            model.addAttribute(
                    "error",
                    "Your verification code has expired. Please request a new code."
            );

            return "customer/verify-email";
        }

        // CHECK NUMBER OF ATTEMPTS

        int attempts = 0;

        Object attemptsObject =
                session.getAttribute(OTP_ATTEMPTS_SESSION);

        if (attemptsObject instanceof Integer) {
            attempts = (Integer) attemptsObject;
        }

        if (attempts >= MAX_OTP_ATTEMPTS) {

            clearOtpSession(session);

            model.addAttribute(
                    "error",
                    "Too many incorrect attempts. Please request a new code."
            );

            return "customer/verify-email";
        }

        String savedCode = (String) savedCodeObject;

        String enteredCode = submittedCode == null
                ? ""
                : submittedCode.trim();

        // VERIFY SIX-DIGIT OTP

        if (!enteredCode.matches("\\d{6}")
                || !savedCode.equals(enteredCode)) {

            attempts++;

            if (attempts >= MAX_OTP_ATTEMPTS) {

                clearOtpSession(session);

                model.addAttribute(
                        "error",
                        "You have used all verification attempts. "
                                + "Please request a new code."
                );

                return "customer/verify-email";
            }

            session.setAttribute(OTP_ATTEMPTS_SESSION, attempts);

            model.addAttribute(
                    "error",
                    "Incorrect verification code. Please try again."
            );

            return "customer/verify-email";
        }

        // CHECK WHETHER EMAIL WAS REGISTERED IN THE MEANTIME

        if (userRepository.existsByEmailIgnoreCase(
                pendingUser.getEmail())) {

            clearRegistrationSession(session);

            redirectAttributes.addFlashAttribute(
                    "error",
                    "This email address is already registered. Please log in."
            );

            return "redirect:/register";
        }

        // CORRECT OTP: MARK EMAIL VERIFIED

        try {

            pendingUser.setRole("CUSTOMER");
            pendingUser.setEmailVerified(true);

            service.saveUser(pendingUser);

            clearRegistrationSession(session);

            redirectAttributes.addFlashAttribute(
                    "registrationSuccess",
                    "Email verified successfully! Your account has been created. Please log in."
            );

            return "redirect:/login?registered=true";

        } catch (Exception exception) {

            System.err.println("Customer registration failed.");
            exception.printStackTrace();

            model.addAttribute(
                    "error",
                    "Registration could not be completed. "
                            + "Please try again."
            );

            return "customer/verify-email";
        }
    }

    // RESEND OTP

    @PostMapping("/resend-verification-code")
    public String resendVerificationCode(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Object pendingObject = session.getAttribute(PENDING_USER);

        if (!(pendingObject instanceof User)) {
            return "redirect:/register";
        }

        User pendingUser = (User) pendingObject;

        try {

            String newOtp = emailVerificationService.generateOtp();

            emailVerificationService.sendVerificationCode(
                    pendingUser.getEmail(),
                    pendingUser.getFullName(),
                    newOtp
            );

            session.setAttribute(OTP_SESSION, newOtp);

            session.setAttribute(
                    OTP_EXPIRY_SESSION,
                    System.currentTimeMillis() + OTP_VALIDITY_MILLIS
            );

            session.setAttribute(OTP_ATTEMPTS_SESSION, 0);

            redirectAttributes.addFlashAttribute(
                    "verificationMessage",
                    "A new verification code has been sent to your Gmail."
            );

        } catch (Exception exception) {

            System.err.println("Resending verification OTP failed.");
            exception.printStackTrace();

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Could not send a new verification code. "
                            + "Please check your email settings."
            );
        }

        return "redirect:/verify-email";
    }

    // CLEAR OTP SESSION

    private void clearOtpSession(HttpSession session) {

        session.removeAttribute(OTP_SESSION);
        session.removeAttribute(OTP_EXPIRY_SESSION);
        session.removeAttribute(OTP_ATTEMPTS_SESSION);
    }

    // CLEAR PENDING REGISTRATION

    private void clearRegistrationSession(HttpSession session) {

        session.removeAttribute(PENDING_USER);
        clearOtpSession(session);
    }

    // CUSTOMER DASHBOARD - LOGIN REQUIRED

    @GetMapping("/dashboard")
    public String dashboard(
            HttpSession session,
            Model model) {

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (!(loggedInUser instanceof User)) {
            return "redirect:/login";
        }

        User user = (User) loggedInUser;

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/admin";
        }

        model.addAttribute("user", user);
        model.addAttribute("loggedInUser", user);

        return "customer/dashboard";
    }

    // CUSTOMER PROFILE - LOGIN REQUIRED

    @GetMapping("/profile")
    public String profile(
            HttpSession session,
            Model model) {

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (!(loggedInUser instanceof User)) {
            return "redirect:/login?returnTo=/profile";
        }

        User sessionUser = (User) loggedInUser;

        if ("ADMIN".equalsIgnoreCase(sessionUser.getRole())) {
            return "redirect:/admin";
        }

        User user = userRepository
                .findById(sessionUser.getId())
                .orElse(null);

        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("loggedInUser", user);

        return "customer/profile";
    }

    // UPDATE CUSTOMER PROFILE - LOGIN REQUIRED

    @PostMapping("/profile/update")
    public String updateProfile(
            @RequestParam("fullName") String fullName,

            @RequestParam(name = "phone", required = false)
            String phone,

            @RequestParam(name = "address", required = false)
            String address,

            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (!(loggedInUser instanceof User)) {
            return "redirect:/login?returnTo=/profile";
        }

        User sessionUser = (User) loggedInUser;

        if ("ADMIN".equalsIgnoreCase(sessionUser.getRole())) {
            return "redirect:/admin";
        }

        User user = userRepository
                .findById(sessionUser.getId())
                .orElse(null);

        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }

        try {

            User updatedUser = service.updateProfile(
                    user,
                    fullName,
                    phone,
                    address
            );

            session.setAttribute("loggedInUser", updatedUser);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Profile updated successfully."
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    exception.getMessage()
            );
        }

        return "redirect:/profile";
    }

    // CUSTOMER ORDERS PAGE - LOGIN REQUIRED

    @GetMapping("/orders")
    public String orders(
            HttpSession session,
            Model model) {

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (!(loggedInUser instanceof User)) {
            return "redirect:/login?returnTo=/orders";
        }

        User user = (User) loggedInUser;

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/admin";
        }

        List<Order> customerOrders =
                orderService.getCustomerOrders(user.getEmail());

        model.addAttribute("user", user);
        model.addAttribute("loggedInUser", user);
        model.addAttribute("orders", customerOrders);

        return "customer/orders";
    }

    // LOGOUT

    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/login?logout=true";
    }

    // SAFE REDIRECT VALIDATION

    private String safeReturnTo(String returnTo) {

        if (returnTo == null || returnTo.isBlank()) {
            return null;
        }

        String destination = returnTo.trim();

        if (destination.equals("/dashboard")
                || destination.equals("/allergy-preferences")
                || destination.equals("/perfumes")
                || destination.equals("/cart")
                || destination.equals("/wishlist")
                || destination.equals("/profile")
                || destination.equals("/orders")) {

            return destination;
        }

        if (destination.startsWith("/perfumes?")) {
            return destination;
        }

        return null;
    }
}