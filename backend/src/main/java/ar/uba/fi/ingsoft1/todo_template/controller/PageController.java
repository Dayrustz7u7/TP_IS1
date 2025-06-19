package ar.uba.fi.ingsoft1.todo_template.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    @GetMapping("/")
    public String index() {return "index";}

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @GetMapping("/verify")
    public String verifyPage() {
        return "verify";
    }

    @GetMapping("/password-recovery")
    public String showRecoveryPage() {return "password-recovery";}

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
    @GetMapping("/canchas")
    public String canchasPage() {
        return "canchas";
    }
    @GetMapping("/canchas/{id}")
    public String canchaDetallePage() {return "cancha-detalle";}
    @GetMapping("/canchaForm")
    public String canchaFormPage() {return "canchaForm";}
    @GetMapping("/me")
    public String perfilPage() {
        return "user-profile";
    }

    @GetMapping("/admin/canchas")
    public String adminCanchasPage() {
        return "admin-canchas";
    }
    @GetMapping("/canchas/{id}/editar")
    public String editarCanchaPage() {
        return "editar-cancha";
    }
    @GetMapping("/equipos")
    public String equipoPage() {
        return "crear-equipo";
    }
    @GetMapping("/editar-equipo")
    public String equipoEditarPage() {
        return "editar-equipo";
    }
    
}

