package co.edu.unicartagena.citas.domain.model;

import co.edu.unicartagena.citas.domain.exception.ReglaNegocioException;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Entidad de dominio Paciente. Es Java puro: no conoce Spring, JPA ni HTTP.
 * Valida sus propias invariantes al construirse (principio de responsabilidad única).
 */
public class Paciente {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern TELEFONO = Pattern.compile("^\\d{7,10}$");

    private final Long id;
    private final TipoDocumento tipoDocumento;
    private final String numeroDocumento;
    private String nombres;
    private String apellidos;
    private final LocalDate fechaNacimiento;
    private String telefono;
    private String email;

    public Paciente(Long id, TipoDocumento tipoDocumento, String numeroDocumento, String nombres,
                    String apellidos, LocalDate fechaNacimiento, String telefono, String email) {
        if (tipoDocumento == null) {
            throw new ReglaNegocioException("El tipo de documento es obligatorio");
        }
        if (esVacio(numeroDocumento) || !numeroDocumento.matches("^[A-Za-z0-9]{4,15}$")) {
            throw new ReglaNegocioException("El número de documento debe tener entre 4 y 15 caracteres alfanuméricos");
        }
        if (fechaNacimiento == null || fechaNacimiento.isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha de nacimiento es obligatoria y no puede ser futura");
        }
        this.id = id;
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento.trim();
        this.fechaNacimiento = fechaNacimiento;
        actualizarContacto(nombres, apellidos, telefono, email);
    }

    /**
     * Actualiza los datos editables del paciente. El documento y la fecha de nacimiento no cambian.
     */
    public void actualizarContacto(String nombres, String apellidos, String telefono, String email) {
        if (esVacio(nombres) || esVacio(apellidos)) {
            throw new ReglaNegocioException("Nombres y apellidos son obligatorios");
        }
        if (esVacio(telefono) || !TELEFONO.matcher(telefono).matches()) {
            throw new ReglaNegocioException("El teléfono debe tener entre 7 y 10 dígitos");
        }
        if (email != null && !email.isBlank() && !EMAIL.matcher(email).matches()) {
            throw new ReglaNegocioException("El correo electrónico no es válido");
        }
        this.nombres = nombres.trim();
        this.apellidos = apellidos.trim();
        this.telefono = telefono;
        this.email = (email == null || email.isBlank()) ? null : email.trim().toLowerCase();
    }

    private static boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    public Long getId() { return id; }
    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public String getNumeroDocumento() { return numeroDocumento; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public String getTelefono() { return telefono; }
    public String getEmail() { return email; }
}
