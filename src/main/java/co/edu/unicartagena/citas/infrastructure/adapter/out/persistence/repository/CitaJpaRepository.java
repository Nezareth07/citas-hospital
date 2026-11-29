package co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.repository;

import co.edu.unicartagena.citas.domain.model.EstadoCita;
import co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.entity.CitaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CitaJpaRepository extends JpaRepository<CitaEntity, Long> {

    List<CitaEntity> findByPacienteIdOrderByFechaHoraDesc(Long pacienteId);

    List<CitaEntity> findByMedicoIdAndFechaHoraBetweenOrderByFechaHoraAsc(Long medicoId,
                                                                          LocalDateTime desde,
                                                                          LocalDateTime hasta);

    boolean existsByMedicoIdAndFechaHoraAndEstado(Long medicoId, LocalDateTime fechaHora, EstadoCita estado);

    boolean existsByPacienteIdAndEstadoAndFechaHoraBetween(Long pacienteId, EstadoCita estado,
                                                           LocalDateTime desde, LocalDateTime hasta);

    boolean existsByPacienteIdAndEstado(Long pacienteId, EstadoCita estado);
}
