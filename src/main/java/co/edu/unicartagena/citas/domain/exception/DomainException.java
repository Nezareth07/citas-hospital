package co.edu.unicartagena.citas.domain.exception;

/**
 * Excepción base del dominio. No depende de ningún framework.
 */
public class DomainException extends RuntimeException {
    public DomainException(String mensaje) {
        super(mensaje);
    }
}
