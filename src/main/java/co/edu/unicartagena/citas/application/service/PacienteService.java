package co.edu.unicartagena.citas.application.service;

import co.edu.unicartagena.citas.application.port.in.GestionarPacienteUseCase;
import co.edu.unicartagena.citas.domain.exception.RecursoDuplicadoException;
import co.edu.unicartagena.citas.domain.exception.RecursoNoEncontradoException;
import co.edu.unicartagena.citas.domain.exception.ReglaNegocioException;
import co.edu.unicartagena.citas.domain.model.Paciente;
import co.edu.unicartagena.citas.domain.port.out.CitaRepositoryPort;
import co.edu.unicartagena.citas.domain.port.out.PacienteRepositoryPort;

import java.util.List;

/**
 * Implementación de los casos de uso de pacientes.
 * Depende solo de puertos (interfaces), nunca de clases de infraestructura
 * (principio de inversión de dependencias).
 */
public class PacienteService implements GestionarPacienteUseCase {

    private final PacienteRepositoryPort pacienteRepository;
    private final CitaRepositoryPort citaRepository;

    public PacienteService(PacienteRepositoryPort pacienteRepository, CitaRepositoryPort citaRepository) {
        this.pacienteRepository = pacienteRepository;
        this.citaRepository = citaRepository;
    }

    @Override
    public Paciente registrar(Paciente paciente) {
        pacienteRepository.buscarPorDocumento(paciente.getTipoDocumento(), paciente.getNumeroDocumento())
                .ifPresent(p -> {
                    throw new RecursoDuplicadoException("Ya existe un paciente con documento "
                            + p.getTipoDocumento() + " " + p.getNumeroDocumento());
                });
        return pacienteRepository.guardar(paciente);
    }

    @Override
    public Paciente obtener(Long id) {
        return pacienteRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente", id));
    }

    @Override
    public List<Paciente> listar() {
        return pacienteRepository.listar();
    }

    @Override
    public Paciente actualizar(Long id, String nombres, String apellidos, String telefono, String email) {
        Paciente paciente = obtener(id);
        paciente.actualizarContacto(nombres, apellidos, telefono, email);
        return pacienteRepository.guardar(paciente);
    }

    @Override
    public void eliminar(Long id) {
        obtener(id);
        if (citaRepository.existenCitasProgramadasPaciente(id)) {
            throw new ReglaNegocioException("No se puede eliminar un paciente con citas programadas; cancélelas primero");
        }
        pacienteRepository.eliminar(id);
    }
}
