package co.edu.unicartagena.citas.infrastructure.adapter.out.persistence;

import co.edu.unicartagena.citas.domain.model.Paciente;
import co.edu.unicartagena.citas.domain.model.TipoDocumento;
import co.edu.unicartagena.citas.domain.port.out.PacienteRepositoryPort;
import co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.repository.PacienteJpaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador de salida: implementa el puerto del dominio usando Spring Data JPA + PostgreSQL.
 */
@Component
public class PacientePersistenceAdapter implements PacienteRepositoryPort {

    private final PacienteJpaRepository repository;

    public PacientePersistenceAdapter(PacienteJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Paciente guardar(Paciente paciente) {
        return PersistenceMapper.toDomain(repository.save(PersistenceMapper.toEntity(paciente)));
    }

    @Override
    public Optional<Paciente> buscarPorId(Long id) {
        return repository.findById(id).map(PersistenceMapper::toDomain);
    }

    @Override
    public Optional<Paciente> buscarPorDocumento(TipoDocumento tipo, String numero) {
        return repository.findByTipoDocumentoAndNumeroDocumento(tipo, numero).map(PersistenceMapper::toDomain);
    }

    @Override
    public List<Paciente> listar() {
        return repository.findAll(Sort.by("apellidos", "nombres")).stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}
