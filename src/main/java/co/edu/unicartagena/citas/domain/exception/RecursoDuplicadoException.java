package co.edu.unicartagena.citas.domain.exception;

/**
 * Se lanza cuando se intenta registrar un dato que debe ser único (documento, registro médico).
 */
public class RecursoDuplicadoException extends DomainException {
    public RecursoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
