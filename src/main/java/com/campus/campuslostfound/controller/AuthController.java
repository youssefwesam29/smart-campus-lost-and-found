package com.campus.campuslostfound.controller;

import com.campus.campuslostfound.model.User;
import com.campus.campuslostfound.service.ActivityLogService;
import com.campus.campuslostfound.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private ActivityLogService activityLogService;

    @GetMapping("/")
    public String home(HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser != null) {
            return "ADMIN".equalsIgnoreCase(loggedInUser.getRole())
                    ? "redirect:/admin/dashboard"
                    : "redirect:/items";
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam("email") String email,
                               @RequestParam("password") String password,
                               HttpSession session,
                               Model model) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            model.addAttribute("error", "Email and password are required.");
            return "login";
        }

        Optional<User> userOpt = userService.authenticate(email.trim(), password);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            session.setAttribute("loggedInUser", user);
            activityLogService.logActivity(user, "USER_LOGIN", "User logged into the system");

            // Role-based home page routing (Rubric Requirement 3b)
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                return "redirect:/admin/dashboard";
            }
            return "redirect:/items";
        }

        model.addAttribute("error", "Invalid email or password.");
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(@ModelAttribute("user") User user, Model model) {
        if (user.getName() == null || user.getName().isBlank() ||
            user.getEmail() == null || !user.getEmail().contains("@") ||
            user.getPassword() == null || user.getPassword().length() < 4) {
            model.addAttribute("error", "Please provide a valid name, email address, and password (min 4 characters).");
            return "register";
        }

        user.setRole("STUDENT");
        userService.registerUser(user);
        return "redirect:/login?registered=true";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser != null) {
            activityLogService.logActivity(loggedInUser, "USER_LOGOUT", "User logged out of the system");
        }
        session.invalidate();
        return "redirect:/login";
    }
}