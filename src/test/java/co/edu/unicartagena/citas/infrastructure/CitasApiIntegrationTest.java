package co.edu.unicartagena.citas.infrastructure;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de integración de punta a punta: HTTP -> controlador -> caso de uso -> JPA -> H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
class CitasApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    /** Próximo día hábil (lunes a sábado) a las 09:00, hora de Colombia. */
    private static String proximoBloque() {
        LocalDate dia = LocalDate.now(ZoneId.of("America/Bogota")).plusDays(2);
        if (dia.getDayOfWeek() == DayOfWeek.SUNDAY) {
            dia = dia.plusDays(1);
        }
        return LocalDateTime.of(dia, java.time.LocalTime.of(9, 0)).toString() + ":00";
    }

    private long crear(String url, String body) throws Exception {
        String respuesta = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode nodo = json.readTree(respuesta);
        return nodo.get("id").asLong();
    }

    @Test
    void flujoCompletoDeAgendamiento() throws Exception {
        long pacienteId = crear("/api/v1/pacientes", """
                {"tipoDocumento":"CC","numeroDocumento":"1043999888","nombres":"Ana","apellidos":"Rojas",
                 "fechaNacimiento":"1995-02-14","telefono":"3004445566","email":"ana@correo.com"}""");
        long medicoId = crear("/api/v1/medicos", """
                {"registroMedico":"RM-7788","nombres":"Pedro","apellidos":"Ortiz","especialidad":"MEDICINA_GENERAL"}""");

        String bloque = proximoBloque();
        String cita = """
                {"pacienteId":%d,"medicoId":%d,"fechaHora":"%s","motivo":"Control de presión"}"""
                .formatted(pacienteId, medicoId, bloque);
        long citaId = crear("/api/v1/citas", cita);

        // Mismo bloque, mismo médico -> 422
        mvc.perform(post("/api/v1/citas").contentType(MediaType.APPLICATION_JSON).content(cita))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensaje").exists());

        mvc.perform(get("/api/v1/citas/" + citaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PROGRAMADA"));

        mvc.perform(get("/api/v1/medicos/" + medicoId + "/agenda").param("fecha", bloque.substring(0, 10)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mvc.perform(patch("/api/v1/citas/" + citaId + "/cancelar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"Calamidad doméstica\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));
    }

    @Test
    void validacionesDevuelven400y404() throws Exception {
        mvc.perform(post("/api/v1/pacientes").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles").isArray());

        mvc.perform(get("/api/v1/pacientes/987654"))
                .andExpect(status().isNotFound());
    }

    @Test
    void healthCheckDisponible() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }
}
