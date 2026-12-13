
package com.academic.resourcehub;

import com.academic.resourcehub.entity.User;
import com.academic.resourcehub.service.UserService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    // Display registration page
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    // Process registration form
    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("user") User user,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "register";
        }

        try {
            userService.registerUser(user);

            model.addAttribute(
                "successMessage",
                "Registration successful! You can now log in."
            );

            model.addAttribute("user", new User());

            return "register";

        } catch (IllegalArgumentException e) {

            model.addAttribute("errorMessage", e.getMessage());
            return "register";
        }
    }
}
