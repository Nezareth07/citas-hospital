package co.edu.unicartagena.citas.domain.port.out;

import co.edu.unicartagena.citas.domain.model.Paciente;
import co.edu.unicartagena.citas.domain.model.TipoDocumento;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida: lo que el dominio necesita para guardar pacientes.
 * La implementación concreta (PostgreSQL/JPA) vive en infraestructura.
 */
public interface PacienteRepositoryPort {
    Paciente guardar(Paciente paciente);
    Optional<Paciente> buscarPorId(Long id);
    Optional<Paciente> buscarPorDocumento(TipoDocumento tipo, String numero);
    List<Paciente> listar();
    void eliminar(Long id);
}
