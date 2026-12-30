package com.project.eventmanagement.controller;

import com.project.eventmanagement.model.CateringPackage;
import com.project.eventmanagement.repository.CateringPackageRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/catering-packages")
public class CateringPackageController {

    private final CateringPackageRepository repository;

    public CateringPackageController(CateringPackageRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("packages", repository.findAll());
        return "catering/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("pkg", new CateringPackage());
        return "catering/form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("pkg", repository.findById(id).orElseThrow());
        return "catering/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("pkg") CateringPackage pkg, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) return "catering/form";
        repository.save(pkg);
        ra.addFlashAttribute("msg", "Catering package saved");
        return "redirect:/catering-packages";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            repository.deleteById(id);
            repository.flush();
            ra.addFlashAttribute("msg", "Catering package deleted");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("err", "This package is used by events. Edit it and untick Active instead.");
        }
        return "redirect:/catering-packages";
    }
}
