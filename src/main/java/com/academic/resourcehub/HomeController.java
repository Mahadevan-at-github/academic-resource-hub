
package com.academic.resourcehub;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model, Authentication authentication) {

        if (authentication != null &&
            authentication.isAuthenticated() &&
            !authentication.getPrincipal().equals("anonymousUser")) {

            model.addAttribute("loggedIn", true);
            model.addAttribute("userEmail", authentication.getName());

            boolean isAdmin = authentication.getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                            authority.getAuthority().equals("ROLE_ADMIN"));

            model.addAttribute("isAdmin", isAdmin);

        } else {
            model.addAttribute("loggedIn", false);
            model.addAttribute("isAdmin", false);
        }

        return "index";
    }
}
