package co.edu.unicartagena.citas.application.port.in;

import co.edu.unicartagena.citas.domain.model.Paciente;

import java.util.List;

/**
 * Puerto de entrada: casos de uso disponibles sobre pacientes.
 */
public interface GestionarPacienteUseCase {
    Paciente registrar(Paciente paciente);
    Paciente obtener(Long id);
    List<Paciente> listar();
    Paciente actualizar(Long id, String nombres, String apellidos, String telefono, String email);
    void eliminar(Long id);
}
