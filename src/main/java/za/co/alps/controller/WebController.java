package za.co.alps.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    @GetMapping("/login")
    public String loginPage() {
        return "forward:/login.html";
    }

    @GetMapping("/apply")
    public String applyPage() {
        return "forward:/apply.html";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "forward:/admin-dashboard.html";
    }

    @GetMapping("/intern/dashboard")
    public String internDashboard() {
        return "forward:/intern-dashboard.html";
    }

    @GetMapping("/supervisor/dashboard")
    public String supervisorDashboard() {
        return "forward:/supervisor-dashboard.html";
    }

    @GetMapping("/admin/applications")
    public String adminApplications() {
        return "forward:/admin-applications.html";
    }

    @GetMapping("/admin/programmes")
    public String adminProgrammes() {
        return "forward:/admin-programmes.html";
    }

    @GetMapping("/admin/programmes/{id}")
    public String adminProgrammeDetail() {
        return "forward:/admin-programme-detail.html";
    }

    @GetMapping("/admin/registers/{id}")
    public String adminRegistersDetail() {
        return "forward:/admin-registers-detail.html";
    }

    @GetMapping("/intern/registers/{id}/sign")
    public String internSignRegister() {
        return "forward:/intern-sign.html";
    }

    @GetMapping("/supervisor/registers/{id}/verify")
    public String supervisorVerifyRegister() {
        return "forward:/supervisor-verify.html";
    }
}
