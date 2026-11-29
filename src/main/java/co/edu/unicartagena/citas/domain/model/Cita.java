package co.edu.unicartagena.citas.domain.model;

import co.edu.unicartagena.citas.domain.exception.ReglaNegocioException;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Entidad de dominio Cita. Contiene las reglas de horario y el ciclo de vida de la cita.
 */
public class Cita {

    public static final int DURACION_MINUTOS = 30;
    public static final LocalTime HORA_APERTURA = LocalTime.of(7, 0);
    public static final LocalTime HORA_ULTIMA_CITA = LocalTime.of(16, 30);
    /** Una cita solo puede cancelarse con al menos 2 horas de anticipación. */
    public static final int HORAS_MINIMAS_CANCELACION = 2;

    private final Long id;
    private final Long pacienteId;
    private final Long medicoId;
    private final LocalDateTime fechaHora;
    private final String motivo;
    private EstadoCita estado;
    private String motivoCancelacion;
    private final LocalDateTime fechaCreacion;

    /** Constructor de reconstrucción (lo usa el adaptador de persistencia). */
    public Cita(Long id, Long pacienteId, Long medicoId, LocalDateTime fechaHora, String motivo,
                EstadoCita estado, String motivoCancelacion, LocalDateTime fechaCreacion) {
        this.id = id;
        this.pacienteId = pacienteId;
        this.medicoId = medicoId;
        this.fechaHora = fechaHora;
        this.motivo = motivo;
        this.estado = estado;
        this.motivoCancelacion = motivoCancelacion;
        this.fechaCreacion = fechaCreacion;
    }

    /**
     * Fábrica: crea una cita nueva validando las reglas de horario del hospital.
     *
     * @param ahora momento actual (se inyecta para poder probar sin depender del reloj real)
     */
    public static Cita programar(Long pacienteId, Long medicoId, LocalDateTime fechaHora,
                                 String motivo, LocalDateTime ahora) {
        if (pacienteId == null || medicoId == null) {
            throw new ReglaNegocioException("La cita requiere paciente y médico");
        }
        validarHorario(fechaHora, ahora);
        if (motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("El motivo de la consulta es obligatorio");
        }
        return new Cita(null, pacienteId, medicoId, fechaHora.withSecond(0).withNano(0),
                motivo.trim(), EstadoCita.PROGRAMADA, null, ahora);
    }

    private static void validarHorario(LocalDateTime fechaHora, LocalDateTime ahora) {
        if (fechaHora == null) {
            throw new ReglaNegocioException("La fecha y hora de la cita son obligatorias");
        }
        if (!fechaHora.isAfter(ahora)) {
            throw new ReglaNegocioException("La cita debe programarse en una fecha y hora futura");
        }
        if (fechaHora.isAfter(ahora.plusDays(60))) {
            throw new ReglaNegocioException("La agenda solo está abierta para los próximos 60 días");
        }
        if (fechaHora.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new ReglaNegocioException("No hay consulta externa los domingos");
        }
        LocalTime hora = fechaHora.toLocalTime();
        if (hora.isBefore(HORA_APERTURA) || hora.isAfter(HORA_ULTIMA_CITA)) {
            throw new ReglaNegocioException("El horario de consulta externa es de 7:00 a 17:00 (última cita 16:30)");
        }
        if (hora.getMinute() % DURACION_MINUTOS != 0 || hora.getSecond() != 0) {
            throw new ReglaNegocioException("Las citas se asignan en bloques de 30 minutos (ej. 08:00, 08:30)");
        }
    }

    public void cancelar(String motivoCancelacion, LocalDateTime ahora) {
        if (estado != EstadoCita.PROGRAMADA) {
            throw new ReglaNegocioException("Solo se pueden cancelar citas en estado PROGRAMADA");
        }
        if (motivoCancelacion == null || motivoCancelacion.isBlank()) {
            throw new ReglaNegocioException("Debe indicar el motivo de la cancelación");
        }
        if (ahora.plusHours(HORAS_MINIMAS_CANCELACION).isAfter(fechaHora)) {
            throw new ReglaNegocioException("Las citas solo pueden cancelarse con al menos "
                    + HORAS_MINIMAS_CANCELACION + " horas de anticipación");
        }
        this.estado = EstadoCita.CANCELADA;
        this.motivoCancelacion = motivoCancelacion.trim();
    }

    public void marcarAtendida() {
        if (estado != EstadoCita.PROGRAMADA) {
            throw new ReglaNegocioException("Solo se pueden atender citas en estado PROGRAMADA");
        }
        this.estado = EstadoCita.ATENDIDA;
    }

    public boolean estaProgramada() {
        return estado == EstadoCita.PROGRAMADA;
    }

    public Long getId() { return id; }
    public Long getPacienteId() { return pacienteId; }
    public Long getMedicoId() { return medicoId; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public String getMotivo() { return motivo; }
    public EstadoCita getEstado() { return estado; }
    public String getMotivoCancelacion() { return motivoCancelacion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
}
