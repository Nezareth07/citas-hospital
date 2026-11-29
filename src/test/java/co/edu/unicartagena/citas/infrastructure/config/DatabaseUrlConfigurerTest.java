package co.edu.unicartagena.citas.infrastructure.config;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatabaseUrlConfigurerTest {

    @Test
    void convierteUrlDeRenderSinPuerto() {
        Map<String, String> props = DatabaseUrlConfigurer.convertir(
                "postgresql://citas_user:Cl%40ve123@dpg-abc123-a/citas_db");
        assertEquals("jdbc:postgresql://dpg-abc123-a:5432/citas_db", props.get("spring.datasource.url"));
        assertEquals("citas_user", props.get("spring.datasource.username"));
        assertEquals("Cl@ve123", props.get("spring.datasource.password"));
    }

    @Test
    void conservaElPuertoExplicito() {
        Map<String, String> props = DatabaseUrlConfigurer.convertir(
                "postgres://u:p@host.oregon-postgres.render.com:6543/db");
        assertEquals("jdbc:postgresql://host.oregon-postgres.render.com:6543/db", props.get("spring.datasource.url"));
    }
}
