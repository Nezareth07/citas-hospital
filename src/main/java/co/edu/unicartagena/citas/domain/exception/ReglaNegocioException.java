package co.edu.unicartagena.citas.domain.exception;

/**
 * Se lanza cuando una operación viola una regla de negocio del hospital.
 */
public class ReglaNegocioException extends DomainException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
