package com.fitzone.controller;

import com.fitzone.dto.RegistrationRequest;
import com.fitzone.service.MembershipService;
import com.fitzone.service.TrainerService;
import com.fitzone.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PublicController {

    private final MembershipService membershipService;
    private final TrainerService trainerService;
    private final UserService userService;

    public PublicController(MembershipService membershipService,
                            TrainerService trainerService,
                            UserService userService) {
        this.membershipService = membershipService;
        this.trainerService = trainerService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("plans", membershipService.getActivePlans());
        model.addAttribute("trainers", trainerService.getActiveTrainers());
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registrationRequest")) {
            model.addAttribute("registrationRequest", new RegistrationRequest());
        }
        return "register";
    }

    @PostMapping("/register")
    public String registerMember(@Valid @ModelAttribute("registrationRequest") RegistrationRequest request,
                                 BindingResult result,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            userService.registerMember(request);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Registration successful! Please sign in with your email and password.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "register";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}
