package ar.uba.fi.ingsoft1.todo_template.config;

import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CanchaRepository canchaRepository;

    @Override
    public void run(String... args) throws Exception {

        if (canchaRepository.count() == 0) {

            canchaRepository.save(new Cancha(
                    "Cancha San Lorenzo",
                    "Palermo",
                    "Sintético",
                    true,
                    "Av. Santa Fe 1234",
                    "Cancha techada con césped sintético de última generación",
                    "https://via.placeholder.com/400x300/DC143C/FFFFFF?text=Cancha+1",
                    true
            ));

            canchaRepository.save(new Cancha(
                    "Cancha River Plate",
                    "Nuñez",
                    "Natural",
                    false,
                    "Av. Pres. Figueroa Alcorta 7597" +
                            "",
                    "Cancha al aire libre con césped natural bien mantenido",
                    "https://via.placeholder.com/400x300/228B22/FFFFFF?text=Cancha+2",
                    false
            ));

            canchaRepository.save(new Cancha(
                    "Cancha Boca Juniors",
                    "Belgrano",
                    "Sintético",
                    true,
                    "Av. Cabildo 9012",
                    "Cancha techada premium con iluminación LED",
                    "https://via.placeholder.com/400x300/FFD700/000000?text=Cancha+3",
                    true
            ));

            canchaRepository.save(new Cancha(
                    "Cancha Independiente",
                    "Caballito",
                    "Natural",
                    false,
                    "Av. Rivadavia 3456",
                    "Cancha tradicional al aire libre",
                    "https://via.placeholder.com/400x300/8B0000/FFFFFF?text=Cancha+4",
                    true
            ));

            canchaRepository.save(new Cancha(
                    "Cancha Racing",
                    "San Telmo",
                    "Sintético",
                    false,
                    "Defensa 789",
                    "Cancha moderna con césped sintético de calidad",
                    "https://via.placeholder.com/400x300/1E90FF/FFFFFF?text=Cancha+5",
                    false
            ));
        } else {
            System.out.println("Las canchas ya existen en la BD");
        }
    }
}