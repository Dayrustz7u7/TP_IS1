package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoDTOResponse;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.EquipoService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/equipos")
public class EquipoRestController {

    @Autowired
    private EquipoService equipoService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<?> crearEquipo(@RequestBody EquipoDTO request, Authentication auth) {
        if (auth.getPrincipal() instanceof JwtUserDetails userDetails) {
            String email = userDetails.username();

            Optional<User> maybeUser = userRepository.findByEmail(email);
            System.out.println("El mail es : " + email);
            if (maybeUser.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

            try {
                EquipoDTOResponse response = equipoService.crearEquipo(request, maybeUser.get());
                return ResponseEntity.ok(response);
            } catch (IllegalArgumentException ex) {
                return ResponseEntity.badRequest().body(ex.getMessage());
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEquipo(@PathVariable Long id) {
        boolean deleted = equipoService.deleteById(id);
        if (deleted) {
            return ResponseEntity.noContent().build(); // 204
        } else {
            return ResponseEntity.notFound().build(); // 404
        }
    }
}

