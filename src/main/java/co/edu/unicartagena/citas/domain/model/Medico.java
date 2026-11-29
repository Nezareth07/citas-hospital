package co.edu.unicartagena.citas.domain.model;

import co.edu.unicartagena.citas.domain.exception.ReglaNegocioException;

/**
 * Entidad de dominio Médico.
 */
public class Medico {

    private final Long id;
    private final String registroMedico;
    private String nombres;
    private String apellidos;
    private Especialidad especialidad;
    private boolean activo;

    public Medico(Long id, String registroMedico, String nombres, String apellidos,
                  Especialidad especialidad, boolean activo) {
        if (registroMedico == null || registroMedico.isBlank()) {
            throw new ReglaNegocioException("El registro médico es obligatorio");
        }
        this.id = id;
        this.registroMedico = registroMedico.trim().toUpperCase();
        this.activo = activo;
        actualizarDatos(nombres, apellidos, especialidad);
    }

    public void actualizarDatos(String nombres, String apellidos, Especialidad especialidad) {
        if (nombres == null || nombres.isBlank() || apellidos == null || apellidos.isBlank()) {
            throw new ReglaNegocioException("Nombres y apellidos del médico son obligatorios");
        }
        if (especialidad == null) {
            throw new ReglaNegocioException("La especialidad es obligatoria");
        }
        this.nombres = nombres.trim();
        this.apellidos = apellidos.trim();
        this.especialidad = especialidad;
    }

    /** Un médico inactivo (vacaciones, retiro) no puede recibir nuevas citas. */
    public void inactivar() {
        this.activo = false;
    }

    public void activar() {
        this.activo = true;
    }

    public Long getId() { return id; }
    public String getRegistroMedico() { return registroMedico; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public Especialidad getEspecialidad() { return especialidad; }
    public boolean isActivo() { return activo; }
}
