package co.edu.unicartagena.citas.application.service;

import co.edu.unicartagena.citas.application.port.in.ConsultarCitaUseCase;
import co.edu.unicartagena.citas.application.port.in.GestionarEstadoCitaUseCase;
import co.edu.unicartagena.citas.application.port.in.ProgramarCitaCommand;
import co.edu.unicartagena.citas.application.port.in.ProgramarCitaUseCase;
import co.edu.unicartagena.citas.domain.exception.RecursoNoEncontradoException;
import co.edu.unicartagena.citas.domain.exception.ReglaNegocioException;
import co.edu.unicartagena.citas.domain.model.Cita;
import co.edu.unicartagena.citas.domain.model.Medico;
import co.edu.unicartagena.citas.domain.port.out.CitaRepositoryPort;
import co.edu.unicartagena.citas.domain.port.out.MedicoRepositoryPort;
import co.edu.unicartagena.citas.domain.port.out.PacienteRepositoryPort;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Orquesta los casos de uso de citas: verifica que paciente y médico existan,
 * aplica las reglas de agenda y delega la persistencia en los puertos de salida.
 */
public class CitaService implements ProgramarCitaUseCase, GestionarEstadoCitaUseCase, ConsultarCitaUseCase {

    private final CitaRepositoryPort citaRepository;
    private final PacienteRepositoryPort pacienteRepository;
    private final MedicoRepositoryPort medicoRepository;
    private final Clock clock;

    public CitaService(CitaRepositoryPort citaRepository, PacienteRepositoryPort pacienteRepository,
                       MedicoRepositoryPort medicoRepository, Clock clock) {
        this.citaRepository = citaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.clock = clock;
    }

    @Override
    public Cita programar(ProgramarCitaCommand cmd) {
        pacienteRepository.buscarPorId(cmd.pacienteId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente", cmd.pacienteId()));
        Medico medico = medicoRepository.buscarPorId(cmd.medicoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Médico", cmd.medicoId()));

        if (!medico.isActivo()) {
            throw new ReglaNegocioException("El médico no está activo y no puede recibir citas");
        }

        // La entidad valida horario, bloques de 30 min, domingos y fechas pasadas.
        Cita cita = Cita.programar(cmd.pacienteId(), cmd.medicoId(), cmd.fechaHora(), cmd.motivo(), ahora());

        if (citaRepository.existeCitaProgramadaMedico(medico.getId(), cita.getFechaHora())) {
            throw new ReglaNegocioException("El médico ya tiene una cita programada en ese horario");
        }
        if (citaRepository.existeCitaProgramadaPacienteEnFecha(cmd.pacienteId(), cita.getFechaHora().toLocalDate())) {
            throw new ReglaNegocioException("El paciente ya tiene una cita programada para ese día");
        }
        return citaRepository.guardar(cita);
    }

    @Override
    public Cita cancelar(Long citaId, String motivo) {
        Cita cita = obtener(citaId);
        cita.cancelar(motivo, ahora());
        return citaRepository.guardar(cita);
    }

    @Override
    public Cita marcarAtendida(Long citaId) {
        Cita cita = obtener(citaId);
        cita.marcarAtendida();
        return citaRepository.guardar(cita);
    }

    @Override
    public Cita obtener(Long id) {
        return citaRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cita", id));
    }

    @Override
    public List<Cita> listar() {
        return citaRepository.listar();
    }

    @Override
    public List<Cita> listarPorPaciente(Long pacienteId) {
        pacienteRepository.buscarPorId(pacienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente", pacienteId));
        return citaRepository.listarPorPaciente(pacienteId);
    }

    @Override
    public List<Cita> agendaMedico(Long medicoId, LocalDate fecha) {
        medicoRepository.buscarPorId(medicoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Médico", medicoId));
        return citaRepository.listarPorMedicoYFecha(medicoId, fecha);
    }

    private LocalDateTime ahora() {
        return LocalDateTime.now(clock);
    }
}
