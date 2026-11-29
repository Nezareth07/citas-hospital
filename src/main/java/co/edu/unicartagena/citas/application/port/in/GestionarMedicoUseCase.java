package co.edu.unicartagena.citas.application.port.in;

import co.edu.unicartagena.citas.domain.model.Especialidad;
import co.edu.unicartagena.citas.domain.model.Medico;

import java.util.List;

/**
 * Puerto de entrada: casos de uso disponibles sobre médicos.
 */
public interface GestionarMedicoUseCase {
    Medico registrar(Medico medico);
    Medico obtener(Long id);
    /** @param especialidad filtro opcional; si es null devuelve todos */
    List<Medico> listar(Especialidad especialidad);
    Medico actualizar(Long id, String nombres, String apellidos, Especialidad especialidad);
    Medico cambiarEstado(Long id, boolean activo);
}
