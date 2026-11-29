package co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.repository;

import co.edu.unicartagena.citas.domain.model.Especialidad;
import co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.entity.MedicoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicoJpaRepository extends JpaRepository<MedicoEntity, Long> {
    boolean existsByRegistroMedico(String registroMedico);
    List<MedicoEntity> findByEspecialidadOrderByApellidosAsc(Especialidad especialidad);
}
