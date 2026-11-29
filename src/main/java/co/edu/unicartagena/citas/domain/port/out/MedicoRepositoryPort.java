package co.edu.unicartagena.citas.domain.port.out;

import co.edu.unicartagena.citas.domain.model.Especialidad;
import co.edu.unicartagena.citas.domain.model.Medico;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida para la persistencia de médicos.
 */
public interface MedicoRepositoryPort {
    Medico guardar(Medico medico);
    Optional<Medico> buscarPorId(Long id);
    boolean existePorRegistro(String registroMedico);
    List<Medico> listar();
    List<Medico> listarPorEspecialidad(Especialidad especialidad);
}
