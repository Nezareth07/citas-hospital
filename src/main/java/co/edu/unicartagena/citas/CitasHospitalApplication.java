package co.edu.unicartagena.citas;

import co.edu.unicartagena.citas.infrastructure.config.DatabaseUrlConfigurer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CitasHospitalApplication {

    public static void main(String[] args) {
        DatabaseUrlConfigurer.aplicar(); // compatibilidad con la DATABASE_URL de Render
        SpringApplication.run(CitasHospitalApplication.class, args);
    }
}
