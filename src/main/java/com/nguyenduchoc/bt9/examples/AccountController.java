package com.nguyenduchoc.bt9.examples;


import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@org.springframework.context.annotation.Profile("vi-du-3")
@Controller
class AccountController {
    private final AccountService accounts;

    AccountController(AccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/register")
    String register(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm("", "", "", "", ""));
        return "bt9/examples/register";
    }

    @PostMapping("/register")
    String register(@Valid @ModelAttribute RegistrationForm form, BindingResult errors, Model model, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            return "bt9/examples/register";
        }
        try {
            accounts.register(form);
        } catch (FormProblem ex) {
            model.addAttribute("problem", ex.getMessage());
            return "bt9/examples/register";
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            model.addAttribute("problem", "Email hoặc tên đăng nhập đã được sử dụng.");
            return "bt9/examples/register";
        }
        redirect.addFlashAttribute("email", form.email());
        return "redirect:/verify";
    }

    @PostMapping("/verify/resend")
    String resend(@RequestParam String email, RedirectAttributes redirect) {
        return send(email, true, redirect);
    }

    @GetMapping({"/verify", "/forgot-password", "/reset-password"})
    String otp(jakarta.servlet.http.HttpServletRequest request, Model model) {
        String mode = request.getServletPath().substring(1);
        model.addAttribute("mode", mode);
        return "bt9/examples/otp";
    }

    @PostMapping("/forgot-password")
    String forgot(@RequestParam String email, RedirectAttributes redirect) {
        return send(email, false, redirect);
    }

    private String send(String email, boolean registration, RedirectAttributes redirect) {
        try {
            accounts.requestOtp(email, registration);
        } catch (FormProblem ex) {
            redirect.addFlashAttribute("problem", ex.getMessage());
        }
        redirect.addFlashAttribute("email", email);
        return registration ? "redirect:/verify" : "redirect:/reset-password";
    }

    @PostMapping({"/verify", "/reset-password"})
    String verify(jakarta.servlet.http.HttpServletRequest request, @RequestParam String email,
            @RequestParam String code, @RequestParam(defaultValue = "") String password,
            @RequestParam(defaultValue = "") String confirmPassword, Model model) {
        boolean registration = request.getServletPath().equals("/verify");
        try {
            accounts.verify(email, code, password, confirmPassword, registration);
        } catch (FormProblem ex) {
            model.addAttribute("problem", ex.getMessage());
            model.addAttribute("email", email);
            model.addAttribute("mode", registration ? "verify" : "reset-password");
            return "bt9/examples/otp";
        }
        return registration ? "redirect:/login?verified" : "redirect:/login?reset";
    }
}
