package co.edu.unicartagena.citas.application;

import co.edu.unicartagena.citas.application.service.PacienteService;
import co.edu.unicartagena.citas.domain.exception.RecursoDuplicadoException;
import co.edu.unicartagena.citas.domain.exception.ReglaNegocioException;
import co.edu.unicartagena.citas.domain.model.Paciente;
import co.edu.unicartagena.citas.domain.model.TipoDocumento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PacienteServiceTest {

    private PacienteService service;

    @BeforeEach
    void preparar() {
        service = new PacienteService(new RepositoriosEnMemoria.Pacientes(), new RepositoriosEnMemoria.Citas());
    }

    private Paciente paciente(String documento) {
        return new Paciente(null, TipoDocumento.CC, documento, "Juan", "Torres",
                LocalDate.of(1988, 7, 1), "3001112233", "JUAN@Correo.com");
    }

    @Test
    void registraYNormalizaEmail() {
        Paciente p = service.registrar(paciente("1043000111"));
        assertEquals("juan@correo.com", p.getEmail());
    }

    @Test
    void rechazaDocumentoDuplicado() {
        service.registrar(paciente("1043000111"));
        assertThrows(RecursoDuplicadoException.class, () -> service.registrar(paciente("1043000111")));
    }

    @Test
    void validaTelefonoEnElDominio() {
        assertThrows(ReglaNegocioException.class, () -> new Paciente(null, TipoDocumento.CC, "1043000111",
                "Juan", "Torres", LocalDate.of(1988, 7, 1), "123", null));
    }
}
