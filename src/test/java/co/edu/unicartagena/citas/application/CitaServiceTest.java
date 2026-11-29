package co.edu.unicartagena.citas.application;

import co.edu.unicartagena.citas.application.port.in.ProgramarCitaCommand;
import co.edu.unicartagena.citas.application.service.CitaService;
import co.edu.unicartagena.citas.domain.exception.RecursoNoEncontradoException;
import co.edu.unicartagena.citas.domain.exception.ReglaNegocioException;
import co.edu.unicartagena.citas.domain.model.Cita;
import co.edu.unicartagena.citas.domain.model.EstadoCita;
import co.edu.unicartagena.citas.domain.model.Especialidad;
import co.edu.unicartagena.citas.domain.model.Medico;
import co.edu.unicartagena.citas.domain.model.Paciente;
import co.edu.unicartagena.citas.domain.model.TipoDocumento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas unitarias de los casos de uso de citas, sin Spring ni base de datos.
 * "Hoy" es fijo: martes 1 de diciembre de 2026, 10:00 (hora de Colombia).
 */
class CitaServiceTest {

    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 1, 10, 0);
    /** Miércoles 2 de diciembre de 2026, 08:30 */
    private static final LocalDateTime MANANA_0830 = LocalDateTime.of(2026, 12, 2, 8, 30);

    private RepositoriosEnMemoria.Citas citas;
    private RepositoriosEnMemoria.Pacientes pacientes;
    private RepositoriosEnMemoria.Medicos medicos;
    private CitaService service;
    private Long pacienteId;
    private Long medicoId;

    @BeforeEach
    void preparar() {
        citas = new RepositoriosEnMemoria.Citas();
        pacientes = new RepositoriosEnMemoria.Pacientes();
        medicos = new RepositoriosEnMemoria.Medicos();
        Clock reloj = Clock.fixed(AHORA.atZone(BOGOTA).toInstant(), BOGOTA);
        service = new CitaService(citas, pacientes, medicos, reloj);

        pacienteId = pacientes.guardar(new Paciente(null, TipoDocumento.CC, "1043123456", "María", "Pérez",
                LocalDate.of(1990, 5, 10), "3001234567", "maria@correo.com")).getId();
        medicoId = medicos.guardar(new Medico(null, "RM-1001", "Carlos", "Gómez",
                Especialidad.MEDICINA_GENERAL, true)).getId();
    }

    @Test
    @DisplayName("Programa una cita válida en estado PROGRAMADA")
    void programaCitaValida() {
        Cita cita = service.programar(new ProgramarCitaCommand(pacienteId, medicoId, MANANA_0830, "Control"));
        assertNotNull(cita.getId());
        assertEquals(EstadoCita.PROGRAMADA, cita.getEstado());
    }

    @Test
    @DisplayName("No permite dos citas del mismo médico en el mismo bloque")
    void rechazaCruceDeAgendaDelMedico() {
        service.programar(new ProgramarCitaCommand(pacienteId, medicoId, MANANA_0830, "Control"));
        Long otroPaciente = pacientes.guardar(new Paciente(null, TipoDocumento.TI, "1100223344", "Luis", "Díaz",
                LocalDate.of(2012, 1, 20), "3019876543", null)).getId();

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () ->
                service.programar(new ProgramarCitaCommand(otroPaciente, medicoId, MANANA_0830, "Fiebre")));
        assertEquals("El médico ya tiene una cita programada en ese horario", ex.getMessage());
    }

    @Test
    @DisplayName("No permite que un paciente tenga dos citas el mismo día")
    void rechazaDosCitasMismoDia() {
        service.programar(new ProgramarCitaCommand(pacienteId, medicoId, MANANA_0830, "Control"));
        Long otroMedico = medicos.guardar(new Medico(null, "RM-2002", "Ana", "Ruiz",
                Especialidad.PEDIATRIA, true)).getId();

        assertThrows(ReglaNegocioException.class, () -> service.programar(
                new ProgramarCitaCommand(pacienteId, otroMedico, MANANA_0830.plusHours(2), "Otra")));
    }

    @Test
    @DisplayName("Rechaza citas en el pasado, en domingo, fuera de horario o fuera de bloque")
    void rechazaHorariosInvalidos() {
        assertThrows(ReglaNegocioException.class, () -> service.programar(
                new ProgramarCitaCommand(pacienteId, medicoId, AHORA.minusDays(1), "Pasado")));
        assertThrows(ReglaNegocioException.class, () -> service.programar(
                new ProgramarCitaCommand(pacienteId, medicoId, LocalDateTime.of(2026, 12, 6, 9, 0), "Domingo")));
        assertThrows(ReglaNegocioException.class, () -> service.programar(
                new ProgramarCitaCommand(pacienteId, medicoId, MANANA_0830.withHour(18), "Tarde")));
        assertThrows(ReglaNegocioException.class, () -> service.programar(
                new ProgramarCitaCommand(pacienteId, medicoId, MANANA_0830.withMinute(15), "Bloque")));
    }

    @Test
    @DisplayName("No asigna citas a un médico inactivo")
    void rechazaMedicoInactivo() {
        Medico medico = medicos.buscarPorId(medicoId).orElseThrow();
        medico.inactivar();
        medicos.guardar(medico);

        assertThrows(ReglaNegocioException.class, () -> service.programar(
                new ProgramarCitaCommand(pacienteId, medicoId, MANANA_0830, "Control")));
    }

    @Test
    @DisplayName("Falla si el paciente no existe")
    void pacienteInexistente() {
        assertThrows(RecursoNoEncontradoException.class, () -> service.programar(
                new ProgramarCitaCommand(999L, medicoId, MANANA_0830, "Control")));
    }

    @Test
    @DisplayName("Cancelar libera el bloque para otro paciente")
    void cancelarLiberaBloque() {
        Cita cita = service.programar(new ProgramarCitaCommand(pacienteId, medicoId, MANANA_0830, "Control"));
        Cita cancelada = service.cancelar(cita.getId(), "Viaje imprevisto");
        assertEquals(EstadoCita.CANCELADA, cancelada.getEstado());

        Long otroPaciente = pacientes.guardar(new Paciente(null, TipoDocumento.CC, "22334455", "Rosa", "Mejía",
                LocalDate.of(1975, 3, 3), "3105556677", null)).getId();
        Cita nueva = service.programar(new ProgramarCitaCommand(otroPaciente, medicoId, MANANA_0830, "Dolor"));
        assertEquals(EstadoCita.PROGRAMADA, nueva.getEstado());
    }

    @Test
    @DisplayName("No se puede atender una cita cancelada")
    void noAtiendeCancelada() {
        Cita cita = service.programar(new ProgramarCitaCommand(pacienteId, medicoId, MANANA_0830, "Control"));
        service.cancelar(cita.getId(), "No puede asistir");
        assertThrows(ReglaNegocioException.class, () -> service.marcarAtendida(cita.getId()));
    }
}
