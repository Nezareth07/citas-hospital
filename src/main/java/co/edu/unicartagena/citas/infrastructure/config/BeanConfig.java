package co.edu.unicartagena.citas.infrastructure.config;

import co.edu.unicartagena.citas.application.service.CitaService;
import co.edu.unicartagena.citas.application.service.MedicoService;
import co.edu.unicartagena.citas.application.service.PacienteService;
import co.edu.unicartagena.citas.domain.port.out.CitaRepositoryPort;
import co.edu.unicartagena.citas.domain.port.out.MedicoRepositoryPort;
import co.edu.unicartagena.citas.domain.port.out.PacienteRepositoryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Ensambla el hexágono: crea los servicios de aplicación (que son Java puro, sin anotaciones
 * de Spring) inyectándoles los adaptadores de salida. Es el único punto que "conoce" todo.
 */
@Configuration
public class BeanConfig {

    /** Reloj con la zona horaria de Colombia, para que "ahora" sea la hora local del hospital. */
    @Bean
    public Clock clock(@Value("${app.zona-horaria:America/Bogota}") String zona) {
        return Clock.system(ZoneId.of(zona));
    }

    @Bean
    public PacienteService pacienteService(PacienteRepositoryPort pacientes, CitaRepositoryPort citas) {
        return new PacienteService(pacientes, citas);
    }

    @Bean
    public MedicoService medicoService(MedicoRepositoryPort medicos) {
        return new MedicoService(medicos);
    }

    @Bean
    public CitaService citaService(CitaRepositoryPort citas, PacienteRepositoryPort pacientes,
                                   MedicoRepositoryPort medicos, Clock clock) {
        return new CitaService(citas, pacientes, medicos, clock);
    }
}
