package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.CanchaDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.common.exception.CanchaEditException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class CanchaValidationService {

    @Autowired
    private CanchaRepository canchaRepository;

    private static final List<String> ZONAS_VALIDAS = Arrays.asList(
            "Palermo", "Villa Crespo", "Belgrano", "Caballito", "San Telmo",
            "Recoleta", "Barracas", "La Boca", "Almagro"
    );

    public void validarEdicionCancha(Long canchaId, CanchaDTO canchaDTO) throws CanchaEditException {
        validarDatosBasicos(canchaDTO);
        validarNombreUnico(canchaId, canchaDTO.getNombre(), canchaDTO.getUbicacion());
        validarZonaValida(canchaDTO.getZona());
    }

    private void validarDatosBasicos(CanchaDTO canchaDTO) throws CanchaEditException {
        if (canchaDTO.getNombre() == null || canchaDTO.getNombre().trim().isEmpty()) {
            throw new CanchaEditException("El nombre de la cancha no puede estar vacío");
        }

        if (canchaDTO.getUbicacion() == null || canchaDTO.getUbicacion().trim().isEmpty()) {
            throw new CanchaEditException("La ubicación de la cancha no puede estar vacía");
        }

        if (canchaDTO.getNombre().trim().length() < 3) {
            throw new CanchaEditException("El nombre de la cancha debe tener al menos 3 caracteres");
        }
    }

    private void validarNombreUnico(Long canchaId, String nombre, String ubicacion) throws CanchaEditException {
        boolean existe = canchaRepository.findAll().stream()
                .anyMatch(c -> !c.getId().equals(canchaId)
                        && c.getNombre().equalsIgnoreCase(nombre.trim())
                        && c.getUbicacion().equalsIgnoreCase(ubicacion.trim()));

        if (existe) {
            throw new CanchaEditException("Ya existe una cancha con ese nombre en esa ubicación");
        }
    }

    private void validarZonaValida(String zona) throws CanchaEditException {
        if (!ZONAS_VALIDAS.contains(zona)) {
            throw new CanchaEditException("La zona debe ser una de las siguientes: " + String.join(", ", ZONAS_VALIDAS));
        }
    }
}