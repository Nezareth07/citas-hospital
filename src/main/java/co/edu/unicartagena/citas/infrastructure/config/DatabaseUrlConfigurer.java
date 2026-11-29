package co.edu.unicartagena.citas.infrastructure.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Render entrega la base de datos como una URL del tipo
 * {@code postgresql://usuario:clave@host[:puerto]/basedatos}, pero JDBC necesita
 * {@code jdbc:postgresql://host:puerto/basedatos}. Esta clase hace la conversión
 * antes de que arranque Spring, leyendo la variable de entorno DATABASE_URL.
 */
public final class DatabaseUrlConfigurer {

    private DatabaseUrlConfigurer() {
    }

    /** Si existe DATABASE_URL, la traduce a propiedades spring.datasource.* del sistema. */
    public static void aplicar() {
        String databaseUrl = System.getenv("DATABASE_URL");
        if (databaseUrl == null || databaseUrl.isBlank()) {
            return; // se usan DB_HOST, DB_PORT, etc. o los valores por defecto de application.yml
        }
        convertir(databaseUrl).forEach(System::setProperty);
    }

    static Map<String, String> convertir(String databaseUrl) {
        URI uri = URI.create(databaseUrl.trim());
        if (uri.getScheme() == null || !uri.getScheme().startsWith("postgres")) {
            throw new IllegalArgumentException("DATABASE_URL debe empezar por postgresql://");
        }
        int puerto = uri.getPort() == -1 ? 5432 : uri.getPort();
        String baseDatos = uri.getPath().replaceFirst("^/", "");
        String jdbcUrl = "jdbc:postgresql://" + uri.getHost() + ":" + puerto + "/" + baseDatos;

        String usuario = "";
        String clave = "";
        String userInfo = uri.getRawUserInfo();
        if (userInfo != null) {
            String[] partes = userInfo.split(":", 2);
            usuario = URLDecoder.decode(partes[0], StandardCharsets.UTF_8);
            clave = partes.length > 1 ? URLDecoder.decode(partes[1], StandardCharsets.UTF_8) : "";
        }
        return Map.of(
                "spring.datasource.url", jdbcUrl,
                "spring.datasource.username", usuario,
                "spring.datasource.password", clave);
    }
}
