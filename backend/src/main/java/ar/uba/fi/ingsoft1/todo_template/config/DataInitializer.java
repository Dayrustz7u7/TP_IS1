package ar.uba.fi.ingsoft1.todo_template.config;

import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.EstadoPartido;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CanchaRepository canchaRepository;

    @Autowired
    private PartidoRepository partidoRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        // Crear canchas si no existen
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

            System.out.println("✅ Canchas creadas exitosamente");
        } else {
            System.out.println("Las canchas ya existen en la BD");
        }

        // Crear usuarios de prueba si no existen
        if (userRepository.count() == 0) {
            // Usuario administrador
            User admin = new User(
                    "admin",
                    passwordEncoder.encode("admin123"),
                    "Administrador",
                    "admin@golazo.com",
                    "30",
                    "Masculino",
                    "Palermo",
                    "https://via.placeholder.com/150x150/007bff/ffffff?text=Admin"
            );
            admin.setVerified(true);
            userRepository.save(admin);

            // Usuario organizador 1
            User pepito = new User(
                    "pepito",
                    passwordEncoder.encode("pepito123"),
                    "González",
                    "pepito@gmail.com",
                    "25",
                    "Masculino",
                    "Villa Crespo",
                    "https://via.placeholder.com/150x150/28a745/ffffff?text=PG"
            );
            pepito.setVerified(true);
            userRepository.save(pepito);

            // Usuario organizador 2
            User maria = new User(
                    "maria",
                    passwordEncoder.encode("maria123"),
                    "López",
                    "maria@gmail.com",
                    "28",
                    "Femenino",
                    "Belgrano",
                    "https://via.placeholder.com/150x150/dc3545/ffffff?text=ML"
            );
            maria.setVerified(true);
            userRepository.save(maria);

            System.out.println("✅ Usuarios de prueba creados");
        }

        // Crear partidos de prueba con diferentes estados
        if (partidoRepository.count() == 0) {
            var canchas = canchaRepository.findAll();
            var usuarios = userRepository.findAll();

            if (!canchas.isEmpty() && !usuarios.isEmpty()) {
                User admin = usuarios.get(0);
                User pepito = usuarios.size() > 1 ? usuarios.get(1) : admin;
                User maria = usuarios.size() > 2 ? usuarios.get(2) : admin;

                // 1. Partido PENDIENTE (para probar cancelación)
                Partido partidoPendiente = new Partido(pepito);
                partidoPendiente.setCancha(canchas.get(0)); // Cancha San Lorenzo
                partidoPendiente.setFecha(LocalDate.now().plusDays(1)); // Mañana
                partidoPendiente.setHoraInicio(LocalTime.of(18, 0));
                partidoPendiente.setHoraFin(LocalTime.of(19, 0));
                partidoPendiente.setPartidoAbierto();
                partidoPendiente.setMinCantidadJugadores(8);
                partidoPendiente.setMaxCantidadJugadores(12);
                partidoPendiente.setJugadoresInscriptos(new ArrayList<>());
                partidoPendiente.setEstado(EstadoPartido.PENDIENTE);
                partidoRepository.save(partidoPendiente);

                // 2. Partido COMPLETO (para probar cancelación)
                Partido partidoCompleto = new Partido(maria);
                partidoCompleto.setCancha(canchas.get(1)); // Cancha River Plate
                partidoCompleto.setFecha(LocalDate.now().plusDays(2)); // Pasado mañana
                partidoCompleto.setHoraInicio(LocalTime.of(20, 0));
                partidoCompleto.setHoraFin(LocalTime.of(21, 0));
                partidoCompleto.setPartidoAbierto();
                partidoCompleto.setMinCantidadJugadores(10);
                partidoCompleto.setMaxCantidadJugadores(14);
                partidoCompleto.setJugadoresInscriptos(new ArrayList<>());
                partidoCompleto.setEstado(EstadoPartido.CONFIRMADO);
                partidoRepository.save(partidoCompleto);

                // 3. Partido CANCELADO (para ver cómo se ve)
                Partido partidoCancelado = new Partido(admin);
                partidoCancelado.setCancha(canchas.get(2)); // Cancha Boca Juniors
                partidoCancelado.setFecha(LocalDate.now().plusDays(3));
                partidoCancelado.setHoraInicio(LocalTime.of(16, 0));
                partidoCancelado.setHoraFin(LocalTime.of(17, 0));
                partidoCancelado.setPartidoAbierto();
                partidoCancelado.setMinCantidadJugadores(8);
                partidoCancelado.setMaxCantidadJugadores(12);
                partidoCancelado.setJugadoresInscriptos(new ArrayList<>());
                partidoCancelado.setEstado(EstadoPartido.CANCELADO);
                partidoRepository.save(partidoCancelado);

                // 4. Partido FINALIZADO (histórico)
                Partido partidoFinalizado = new Partido(pepito);
                partidoFinalizado.setCancha(canchas.get(3)); // Cancha Independiente
                partidoFinalizado.setFecha(LocalDate.now().minusDays(1)); // Ayer
                partidoFinalizado.setHoraInicio(LocalTime.of(19, 0));
                partidoFinalizado.setHoraFin(LocalTime.of(20, 0));
                partidoFinalizado.setPartidoAbierto();
                partidoFinalizado.setMinCantidadJugadores(10);
                partidoFinalizado.setMaxCantidadJugadores(14);
                partidoFinalizado.setJugadoresInscriptos(new ArrayList<>());
                partidoFinalizado.setEstado(EstadoPartido.FINALIZADO);
                partidoRepository.save(partidoFinalizado);

                // 5. Más partidos para estadísticas - HOY
                Partido partidoHoy1 = new Partido(maria);
                partidoHoy1.setCancha(canchas.get(0)); // Cancha San Lorenzo
                partidoHoy1.setFecha(LocalDate.now()); // Hoy
                partidoHoy1.setHoraInicio(LocalTime.of(15, 0));
                partidoHoy1.setHoraFin(LocalTime.of(16, 0));
                partidoHoy1.setPartidoAbierto();
                partidoHoy1.setMinCantidadJugadores(8);
                partidoHoy1.setMaxCantidadJugadores(12);
                partidoHoy1.setJugadoresInscriptos(new ArrayList<>());
                partidoHoy1.setEstado(EstadoPartido.PENDIENTE);
                partidoRepository.save(partidoHoy1);

                Partido partidoHoy2 = new Partido(admin);
                partidoHoy2.setCancha(canchas.get(1)); // Cancha River Plate
                partidoHoy2.setFecha(LocalDate.now()); // Hoy
                partidoHoy2.setHoraInicio(LocalTime.of(17, 0));
                partidoHoy2.setHoraFin(LocalTime.of(18, 0));
                partidoHoy2.setPartidoAbierto();
                partidoHoy2.setMinCantidadJugadores(10);
                partidoHoy2.setMaxCantidadJugadores(14);
                partidoHoy2.setJugadoresInscriptos(new ArrayList<>());
                partidoHoy2.setEstado(EstadoPartido.CONFIRMADO);
                partidoRepository.save(partidoHoy2);

                System.out.println("✅ Partidos de prueba creados:");
                System.out.println("   • 1 PENDIENTE (se puede cancelar)");
                System.out.println("   • 1 COMPLETO (se puede cancelar)");
                System.out.println("   • 1 CANCELADO (no se puede cancelar)");
                System.out.println("   • 1 FINALIZADO (no se puede cancelar)");
                System.out.println("   • 2 partidos para HOY (para estadísticas)");
            }
        } else {
            System.out.println("Los partidos ya existen en la BD");
        }
    }
}