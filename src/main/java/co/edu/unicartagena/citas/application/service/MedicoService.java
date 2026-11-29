package co.edu.unicartagena.citas.application.service;

import co.edu.unicartagena.citas.application.port.in.GestionarMedicoUseCase;
import co.edu.unicartagena.citas.domain.exception.RecursoDuplicadoException;
import co.edu.unicartagena.citas.domain.exception.RecursoNoEncontradoException;
import co.edu.unicartagena.citas.domain.model.Especialidad;
import co.edu.unicartagena.citas.domain.model.Medico;
import co.edu.unicartagena.citas.domain.port.out.MedicoRepositoryPort;

import java.util.List;

/**
 * Implementación de los casos de uso de médicos.
 */
public class MedicoService implements GestionarMedicoUseCase {

    private final MedicoRepositoryPort medicoRepository;

    public MedicoService(MedicoRepositoryPort medicoRepository) {
        this.medicoRepository = medicoRepository;
    }

    @Override
    public Medico registrar(Medico medico) {
        if (medicoRepository.existePorRegistro(medico.getRegistroMedico())) {
            throw new RecursoDuplicadoException("Ya existe un médico con registro " + medico.getRegistroMedico());
        }
        return medicoRepository.guardar(medico);
    }

    @Override
    public Medico obtener(Long id) {
        return medicoRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Médico", id));
    }

    @Override
    public List<Medico> listar(Especialidad especialidad) {
        return especialidad == null
                ? medicoRepository.listar()
                : medicoRepository.listarPorEspecialidad(especialidad);
    }

    @Override
    public Medico actualizar(Long id, String nombres, String apellidos, Especialidad especialidad) {
        Medico medico = obtener(id);
        medico.actualizarDatos(nombres, apellidos, especialidad);
        return medicoRepository.guardar(medico);
    }

    @Override
    public Medico cambiarEstado(Long id, boolean activo) {
        Medico medico = obtener(id);
        if (activo) {
            medico.activar();
        } else {
            medico.inactivar();
        }
        return medicoRepository.guardar(medico);
    }
}
