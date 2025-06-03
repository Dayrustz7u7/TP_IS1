package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
}