package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.CanchaDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.common.exception.CanchaEditException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CanchaService {

    @Autowired
    private CanchaRepository canchaRepository;

    public List<Cancha> obtenerTodasLasCanchas() {
        return canchaRepository.findAll();
    }

    public List<Cancha> obtenerCanchasPorFiltros(String zona, String tipoCesped, Boolean techada) {
        if (zona != null && tipoCesped != null) {
            return canchaRepository.findByZonaAndTipoCesped(zona, tipoCesped);
        } else if (zona != null) {
            return canchaRepository.findByZona(zona);
        } else if (techada != null) {
            return canchaRepository.findByTechada(techada);
        } else {
            return canchaRepository.findAll();
        }
    }
    public List<Cancha> getAdminCanchas(Long adminId) {
        return canchaRepository.findAll();
    }
    public Optional<Cancha> obtenerCanchaPorId(Long id) {
        return canchaRepository.findById(id);
    }
    @Transactional
    public Cancha editarCancha(Long id, CanchaDTO canchaDTO) throws ItemNotFoundException, CanchaEditException {
        Cancha cancha = canchaRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("Cancha", id));

        if (tieneReservasFuturas(cancha)) {
            throw new CanchaEditException("No se puede editar la cancha porque tiene reservas futuras confirmadas");
        }

        cancha.setNombre(canchaDTO.getNombre());
        cancha.setZona(canchaDTO.getZona());
        cancha.setTipoCesped(canchaDTO.getTipoCesped());
        cancha.setTechada(canchaDTO.isTechada());
        cancha.setUbicacion(canchaDTO.getUbicacion());
        cancha.setDescripcion(canchaDTO.getDescripcion());
        cancha.setFotoUrl(canchaDTO.getFotoUrl());
        cancha.setIluminacion(canchaDTO.isIluminacion());

        return canchaRepository.save(cancha);
    }

    private boolean tieneReservasFuturas(Cancha cancha) {
        return false;
    }
}