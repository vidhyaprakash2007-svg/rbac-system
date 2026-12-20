package com.studentinfo.rbac.controller;

import com.studentinfo.rbac.model.AppUser;
import com.studentinfo.rbac.repository.AppUserRepository;
import com.studentinfo.rbac.repository.AuditLogRepository;
import com.studentinfo.rbac.service.AuditService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class WebController {
    private final AppUserRepository users;
    private final AuditLogRepository logs;
    private final PasswordEncoder encoder;
    private final AuditService audit;

    public WebController(AppUserRepository users, AuditLogRepository logs, PasswordEncoder encoder, AuditService audit) {
        this.users = users; this.logs = logs; this.encoder = encoder; this.audit = audit;
    }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/")
    public String dashboard(Authentication auth, Model model) {
        model.addAttribute("username", auth.getName());
        model.addAttribute("role", auth.getAuthorities().stream().findFirst().map(Object::toString).orElse("USER"));
        model.addAttribute("userCount", users.count());
        model.addAttribute("logCount", logs.count());
        return "dashboard";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("appUser", new AppUser());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute AppUser appUser, BindingResult result, RedirectAttributes redirect) {
        if (users.existsByUsername(appUser.getUsername())) result.rejectValue("username", "duplicate", "Username already exists");
        if (users.existsByEmail(appUser.getEmail())) result.rejectValue("email", "duplicate", "Email already exists");
        if (appUser.getPassword() == null || appUser.getPassword().length() < 8)
            result.rejectValue("password", "short", "Password must be at least 8 characters");
        if (result.hasErrors()) return "register";
        appUser.setPassword(encoder.encode(appUser.getPassword()));
        appUser.setRole("USER"); // Public registration can never choose privileged roles.
        appUser.setActive(true);
        users.save(appUser);
        audit.record(appUser.getUsername(), "REGISTER", "Created a standard USER account");
        redirect.addFlashAttribute("message", "Registration successful. Please sign in.");
        return "redirect:/login";
    }

    @GetMapping("/admin/users")
    public String users(Model model) {
        model.addAttribute("users", users.findAll());
        return "users";
    }

    @PostMapping("/admin/users/{id}/role")
    public String updateRole(@PathVariable Long id, @RequestParam String role, Authentication auth,
                             RedirectAttributes redirect) {
        if (!role.equals("ADMIN") && !role.equals("MANAGER") && !role.equals("USER") && !role.equals("GUEST")) {
            redirect.addFlashAttribute("error", "Invalid role.");
            return "redirect:/admin/users";
        }
        var target = users.findById(id);
        if (target.isEmpty()) {
            redirect.addFlashAttribute("error", "User not found.");
            return "redirect:/admin/users";
        }
        AppUser user = target.get();
        if (user.getUsername().equals(auth.getName()) && !role.equals("ADMIN")) {
            redirect.addFlashAttribute("error", "You cannot remove your own ADMIN role.");
            return "redirect:/admin/users";
        }
        user.setRole(role);
        users.save(user);
        audit.record(auth.getName(), "ROLE_UPDATE", "Changed role for " + user.getUsername() + " to " + role);
        redirect.addFlashAttribute("message", "Role updated.");
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/active")
    public String toggleActive(@PathVariable Long id, Authentication auth, RedirectAttributes redirect) {
        var target = users.findById(id);
        if (target.isEmpty()) return "redirect:/admin/users";
        AppUser user = target.get();
        if (user.getUsername().equals(auth.getName())) {
            redirect.addFlashAttribute("error", "You cannot deactivate your own account.");
            return "redirect:/admin/users";
        }
        user.setActive(!user.isActive());
        users.save(user);
        audit.record(auth.getName(), "ACCOUNT_STATUS", user.getUsername() + " active=" + user.isActive());
        return "redirect:/admin/users";
    }

    @GetMapping("/manager")
    public String manager() { return "manager"; }

    @GetMapping("/audit")
    public String auditLogs(Model model) {
        model.addAttribute("logs", logs.findTop100ByOrderByCreatedAtDesc());
        return "audit";
    }

    @GetMapping("/denied")
    public String denied() { return "denied"; }
}
