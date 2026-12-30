package com.project.eventmanagement.controller;

import com.project.eventmanagement.dto.UserForm;
import com.project.eventmanagement.repository.UserRepository;
import com.project.eventmanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final UserService userService;

    public AuthController(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new UserForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") UserForm form, BindingResult result) {
        if (!result.hasFieldErrors("username") && userRepository.existsByUsername(form.getUsername())) {
            result.rejectValue("username", "exists", "Username already taken");
        }
        if (result.hasErrors()) return "register";
        userService.create(form, "CLIENT");      // public sign-ups are always clients
        return "redirect:/login?registered";
    }
}
