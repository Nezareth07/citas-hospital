package co.edu.unicartagena.citas.application;

import co.edu.unicartagena.citas.domain.model.Cita;
import co.edu.unicartagena.citas.domain.model.EstadoCita;
import co.edu.unicartagena.citas.domain.model.Especialidad;
import co.edu.unicartagena.citas.domain.model.Medico;
import co.edu.unicartagena.citas.domain.model.Paciente;
import co.edu.unicartagena.citas.domain.model.TipoDocumento;
import co.edu.unicartagena.citas.domain.port.out.CitaRepositoryPort;
import co.edu.unicartagena.citas.domain.port.out.MedicoRepositoryPort;
import co.edu.unicartagena.citas.domain.port.out.PacienteRepositoryPort;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Adaptadores de salida "falsos" en memoria. Demuestran el beneficio de la arquitectura hexagonal:
 * los casos de uso se prueban sin base de datos ni Spring, solo cambiando el adaptador.
 */
public final class RepositoriosEnMemoria {

    private RepositoriosEnMemoria() {
    }

    public static class Pacientes implements PacienteRepositoryPort {
        private final Map<Long, Paciente> datos = new LinkedHashMap<>();
        private final AtomicLong secuencia = new AtomicLong();

        @Override
        public Paciente guardar(Paciente p) {
            Long id = p.getId() != null ? p.getId() : secuencia.incrementAndGet();
            Paciente copia = new Paciente(id, p.getTipoDocumento(), p.getNumeroDocumento(), p.getNombres(),
                    p.getApellidos(), p.getFechaNacimiento(), p.getTelefono(), p.getEmail());
            datos.put(id, copia);
            return copia;
        }

        @Override
        public Optional<Paciente> buscarPorId(Long id) {
            return Optional.ofNullable(datos.get(id));
        }

        @Override
        public Optional<Paciente> buscarPorDocumento(TipoDocumento tipo, String numero) {
            return datos.values().stream()
                    .filter(p -> p.getTipoDocumento() == tipo && p.getNumeroDocumento().equals(numero))
                    .findFirst();
        }

        @Override
        public List<Paciente> listar() {
            return new ArrayList<>(datos.values());
        }

        @Override
        public void eliminar(Long id) {
            datos.remove(id);
        }
    }

    public static class Medicos implements MedicoRepositoryPort {
        private final Map<Long, Medico> datos = new LinkedHashMap<>();
        private final AtomicLong secuencia = new AtomicLong();

        @Override
        public Medico guardar(Medico m) {
            Long id = m.getId() != null ? m.getId() : secuencia.incrementAndGet();
            Medico copia = new Medico(id, m.getRegistroMedico(), m.getNombres(), m.getApellidos(),
                    m.getEspecialidad(), m.isActivo());
            datos.put(id, copia);
            return copia;
        }

        @Override
        public Optional<Medico> buscarPorId(Long id) {
            return Optional.ofNullable(datos.get(id));
        }

        @Override
        public boolean existePorRegistro(String registroMedico) {
            return datos.values().stream().anyMatch(m -> m.getRegistroMedico().equals(registroMedico));
        }

        @Override
        public List<Medico> listar() {
            return new ArrayList<>(datos.values());
        }

        @Override
        public List<Medico> listarPorEspecialidad(Especialidad especialidad) {
            return datos.values().stream().filter(m -> m.getEspecialidad() == especialidad).toList();
        }
    }

    public static class Citas implements CitaRepositoryPort {
        private final Map<Long, Cita> datos = new LinkedHashMap<>();
        private final AtomicLong secuencia = new AtomicLong();

        @Override
        public Cita guardar(Cita c) {
            Long id = c.getId() != null ? c.getId() : secuencia.incrementAndGet();
            Cita copia = new Cita(id, c.getPacienteId(), c.getMedicoId(), c.getFechaHora(), c.getMotivo(),
                    c.getEstado(), c.getMotivoCancelacion(), c.getFechaCreacion());
            datos.put(id, copia);
            return copia;
        }

        @Override
        public Optional<Cita> buscarPorId(Long id) {
            return Optional.ofNullable(datos.get(id));
        }

        @Override
        public List<Cita> listar() {
            return new ArrayList<>(datos.values());
        }

        @Override
        public List<Cita> listarPorPaciente(Long pacienteId) {
            return datos.values().stream().filter(c -> c.getPacienteId().equals(pacienteId)).toList();
        }

        @Override
        public List<Cita> listarPorMedicoYFecha(Long medicoId, LocalDate fecha) {
            return datos.values().stream()
                    .filter(c -> c.getMedicoId().equals(medicoId) && c.getFechaHora().toLocalDate().equals(fecha))
                    .toList();
        }

        @Override
        public boolean existeCitaProgramadaMedico(Long medicoId, LocalDateTime fechaHora) {
            return datos.values().stream().anyMatch(c -> c.getMedicoId().equals(medicoId)
                    && c.getFechaHora().equals(fechaHora) && c.getEstado() == EstadoCita.PROGRAMADA);
        }

        @Override
        public boolean existeCitaProgramadaPacienteEnFecha(Long pacienteId, LocalDate fecha) {
            return datos.values().stream().anyMatch(c -> c.getPacienteId().equals(pacienteId)
                    && c.getFechaHora().toLocalDate().equals(fecha) && c.getEstado() == EstadoCita.PROGRAMADA);
        }

        @Override
        public boolean existenCitasProgramadasPaciente(Long pacienteId) {
            return datos.values().stream().anyMatch(c -> c.getPacienteId().equals(pacienteId)
                    && c.getEstado() == EstadoCita.PROGRAMADA);
        }
    }
}
