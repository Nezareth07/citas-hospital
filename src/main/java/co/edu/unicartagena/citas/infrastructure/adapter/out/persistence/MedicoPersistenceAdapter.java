package co.edu.unicartagena.citas.infrastructure.adapter.out.persistence;

import co.edu.unicartagena.citas.domain.model.Especialidad;
import co.edu.unicartagena.citas.domain.model.Medico;
import co.edu.unicartagena.citas.domain.port.out.MedicoRepositoryPort;
import co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.repository.MedicoJpaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class MedicoPersistenceAdapter implements MedicoRepositoryPort {

    private final MedicoJpaRepository repository;

    public MedicoPersistenceAdapter(MedicoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Medico guardar(Medico medico) {
        return PersistenceMapper.toDomain(repository.save(PersistenceMapper.toEntity(medico)));
    }

    @Override
    public Optional<Medico> buscarPorId(Long id) {
        return repository.findById(id).map(PersistenceMapper::toDomain);
    }

    @Override
    public boolean existePorRegistro(String registroMedico) {
        return repository.existsByRegistroMedico(registroMedico);
    }

    @Override
    public List<Medico> listar() {
        return repository.findAll(Sort.by("apellidos")).stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Medico> listarPorEspecialidad(Especialidad especialidad) {
        return repository.findByEspecialidadOrderByApellidosAsc(especialidad).stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }
}
