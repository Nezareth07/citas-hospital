package co.edu.unicartagena.citas.domain.exception;

/**
 * Se lanza cuando se busca un paciente, médico o cita que no existe.
 */
public class RecursoNoEncontradoException extends DomainException {
    public RecursoNoEncontradoException(String recurso, Long id) {
        super(recurso + " con id " + id + " no existe");
    }
}
