package co.edu.unicartagena.citas.infrastructure.adapter.out.persistence;

import co.edu.unicartagena.citas.domain.model.Cita;
import co.edu.unicartagena.citas.domain.model.EstadoCita;
import co.edu.unicartagena.citas.domain.port.out.CitaRepositoryPort;
import co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.repository.CitaJpaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Component
public class CitaPersistenceAdapter implements CitaRepositoryPort {

    private final CitaJpaRepository repository;

    public CitaPersistenceAdapter(CitaJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Cita guardar(Cita cita) {
        return PersistenceMapper.toDomain(repository.save(PersistenceMapper.toEntity(cita)));
    }

    @Override
    public Optional<Cita> buscarPorId(Long id) {
        return repository.findById(id).map(PersistenceMapper::toDomain);
    }

    @Override
    public List<Cita> listar() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "fechaHora")).stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Cita> listarPorPaciente(Long pacienteId) {
        return repository.findByPacienteIdOrderByFechaHoraDesc(pacienteId).stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Cita> listarPorMedicoYFecha(Long medicoId, LocalDate fecha) {
        return repository.findByMedicoIdAndFechaHoraBetweenOrderByFechaHoraAsc(
                        medicoId, inicioDelDia(fecha), finDelDia(fecha)).stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existeCitaProgramadaMedico(Long medicoId, LocalDateTime fechaHora) {
        return repository.existsByMedicoIdAndFechaHoraAndEstado(medicoId, fechaHora, EstadoCita.PROGRAMADA);
    }

    @Override
    public boolean existeCitaProgramadaPacienteEnFecha(Long pacienteId, LocalDate fecha) {
        return repository.existsByPacienteIdAndEstadoAndFechaHoraBetween(
                pacienteId, EstadoCita.PROGRAMADA, inicioDelDia(fecha), finDelDia(fecha));
    }

    @Override
    public boolean existenCitasProgramadasPaciente(Long pacienteId) {
        return repository.existsByPacienteIdAndEstado(pacienteId, EstadoCita.PROGRAMADA);
    }

    private static LocalDateTime inicioDelDia(LocalDate fecha) {
        return fecha.atStartOfDay();
    }

    private static LocalDateTime finDelDia(LocalDate fecha) {
        // 23:59:59 (sin nanosegundos, para evitar redondeos de PostgreSQL al día siguiente)
        return fecha.atTime(LocalTime.of(23, 59, 59));
    }
}
