package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.PartidoAbiertoDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.CanchaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Optional;

@Controller
@RequestMapping("/partidos")
public class PartidoPreviewController {

    private final CanchaService canchaService;

    public PartidoPreviewController(CanchaService canchaService) {
        this.canchaService = canchaService;
    }

    @GetMapping("/crear")
    public String mostrarFormularioCrearPartido(
            @RequestParam Long canchaId,
            @RequestParam String fecha,
            @RequestParam String hora,
            Model model) {

        // Buscar cancha
        Optional<Cancha> canchaOptional = canchaService.obtenerCanchaPorId(canchaId);
        if (canchaOptional.isEmpty()) {
            return "redirect:/error"; // o mostrar un mensaje
        }

        Cancha cancha = canchaOptional.get();

        // Crear objeto Partido manual
        Partido partido = new Partido();
        partido.setCancha(cancha);
        partido.setFecha(LocalDate.parse(fecha));
        partido.setHoraInicio(LocalTime.parse(hora));
        partido.setMaxCantidadJugadores(12);
        partido.setMinCantidadJugadores(8);
        partido.setJugadoresInscriptos(new ArrayList<User>());

        // Usar el constructor del DTO que ya tenés
        PartidoAbiertoDTO dto = new PartidoAbiertoDTO(partido);

        model.addAttribute("partido", dto);
        model.addAttribute("canchaNombre", cancha.getNombre());
        model.addAttribute("zona", cancha.getZona());
        model.addAttribute("horaInicio", partido.getHoraInicio());

        return "crearPartido"; // el nombre del .html de Thymeleaf
    }
}
