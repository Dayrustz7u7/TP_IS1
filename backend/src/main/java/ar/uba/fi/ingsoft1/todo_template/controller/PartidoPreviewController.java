package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.PartidoAbiertoDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Service.CanchaService;
import ar.uba.fi.ingsoft1.todo_template.Service.PartidoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/partidos")
public class PartidoPreviewController {

    private final CanchaService canchaService;
    private final PartidoService partidoService;

    public PartidoPreviewController(CanchaService canchaService, PartidoService partidoService) {
        this.canchaService = canchaService;
        this.partidoService = partidoService;
    }


    @GetMapping("/crear")
    public String mostrarFormularioCrearPartido(
            @RequestParam Long canchaId,
            @RequestParam String fecha,
            @RequestParam String horaInicio,
            @RequestParam String horaFin,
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
        partido.setHoraInicio(LocalTime.parse(horaInicio));
        partido.setHoraFin(LocalTime.parse(horaFin));
        partido.setMaxCantidadJugadores(12);
        partido.setMinCantidadJugadores(8);
        partido.setJugadoresInscriptos(new ArrayList<User>());

        // Usar el constructor del DTO que ya tenés
        PartidoAbiertoDTO dto = new PartidoAbiertoDTO(partido);

        model.addAttribute("partido", dto);
        model.addAttribute("canchaNombre", cancha.getNombre());
        model.addAttribute("fecha", partido.getFecha().toString());
        model.addAttribute("zona", cancha.getZona());
        model.addAttribute("horaInicio", partido.getHoraInicio());
        model.addAttribute("horaFin", partido.getHoraFin());
        model.addAttribute("canchaId", cancha.getId());

        return "crearPartido"; // el nombre del .html de Thymeleaf
    }


    @GetMapping("/listar_abiertos")
    public String mostrarPartidosAbiertos(Model model) {
        List<Partido> partidos = partidoService.obtenerPartidosConCupoDisponible();
        for (Partido partido : partidos) {
            System.out.println(partido.getCancha().getNombre());
        }
        System.out.println("Partidos abiertos: " + partidos);
        model.addAttribute("partidos", partidos);
        return "listarPartidosAbiertos";
    }

    // Para la API fetch
    @GetMapping("/buscar_abiertos")
    @ResponseBody
    public List<PartidoAbiertoDTO> buscarPartidosAbiertos() {
        List<Partido> partidos = partidoService.obtenerPartidosConCupoDisponible();
        System.out.println("API - Partidos abiertos encontrados: " + partidos.size());
        // Convertir a DTO para no exponer entidades directamente
        return partidos.stream().map(PartidoAbiertoDTO::new).toList();
    }
}
