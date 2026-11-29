package co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.repository;

import co.edu.unicartagena.citas.domain.model.TipoDocumento;
import co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.entity.PacienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PacienteJpaRepository extends JpaRepository<PacienteEntity, Long> {
    Optional<PacienteEntity> findByTipoDocumentoAndNumeroDocumento(TipoDocumento tipoDocumento, String numeroDocumento);
}
