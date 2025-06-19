package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.ReservaDashboardDTO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ar.uba.fi.ingsoft1.todo_template.Service.PartidoService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Controller
public class PageController {
    @Autowired
    private PartidoService partidoService;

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

    @GetMapping("/verified")
    public String verifiedPage() {
        return "verified";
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
    @GetMapping("/canchas/{id}/detalle")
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


    @GetMapping("/admin/dashboard")
    public String dashboardReservasPage(Model model) {
        List<ReservaDashboardDTO> reservas = partidoService.obtenerTodos().stream()
                .map(p -> new ReservaDashboardDTO(
                        p.getId(),
                        p.getCancha().getNombre(),
                        p.getFecha(),
                        p.getHoraInicio(),
                        p.getHoraFin(),
                        p.isEsPartidoAbierto(),
                        p.getEstado(),
                        p.getOrganizador().getUsername()
                )).toList();
        model.addAttribute("reservas", reservas);
        return "dashboard-reservas";
    }

    @GetMapping("/panelPartidoAbierto")
    public String panelPartidoAbierto() {
        return "panelPartidoAbierto";
    }

    @GetMapping("/mis-equipos")
    public String misEquiposPage() {
        return "mis-equipos";
    }

}

