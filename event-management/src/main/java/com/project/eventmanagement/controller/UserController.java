package com.project.eventmanagement.controller;

import com.project.eventmanagement.dto.UserForm;
import com.project.eventmanagement.repository.UserRepository;
import com.project.eventmanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/users")
public class UserController {

    private static final List<String> ROLES = List.of("ORGANIZER", "CLIENT");

    private final UserRepository userRepository;
    private final UserService userService;

    public UserController(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "users/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new UserForm());
        model.addAttribute("roles", ROLES);
        return "users/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") UserForm form, BindingResult result,
                       Model model, RedirectAttributes ra) {
        if (!result.hasFieldErrors("username") && userRepository.existsByUsername(form.getUsername())) {
            result.rejectValue("username", "exists", "Username already taken");
        }
        if (!ROLES.contains(form.getRole())) {
            result.rejectValue("role", "bad", "Choose a valid role");
        }
        if (result.hasErrors()) {
            model.addAttribute("roles", ROLES);
            return "users/form";
        }
        userService.create(form, form.getRole());
        ra.addFlashAttribute("msg", "User created");
        return "redirect:/users";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            userService.toggleEnabled(id, auth.getName());
            ra.addFlashAttribute("msg", "Account status changed");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("err", e.getMessage());
        }
        return "redirect:/users";
    }
}
