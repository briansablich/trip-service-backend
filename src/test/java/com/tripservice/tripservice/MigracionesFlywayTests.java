package com.tripservice.tripservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que las migraciones de Flyway se apliquen sobre una base vacía.
 */
class MigracionesFlywayTests extends PruebaIntegracion {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void aplicaTodasLasMigraciones() {
        List<String> versiones = jdbc.queryForList(
                "SELECT version FROM flyway_schema_history WHERE success = 1 ORDER BY installed_rank",
                String.class);

        assertThat(versiones).containsExactly("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13");
    }

    @Test
    void cargaLosDatosFijos() {
        assertThat(contar("PROVINCIAS")).isEqualTo(24);
        assertThat(contar("ROL")).isEqualTo(3);
        assertThat(contar("TIPOS_VEHICULOS")).isEqualTo(4);
    }

    @Test
    /** V1 lo creaba; V4 lo quita (A6). */
    void yaNoExisteElProcedimientoDeViajesRendidos() {
        Integer procedimientos = jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.ROUTINES "
                        + "WHERE ROUTINE_SCHEMA = DATABASE() AND ROUTINE_NAME = 'GetViajesRendidos'",
                Integer.class);

        assertThat(procedimientos).isZero();
    }

    @Test
    void creaLasTablasEnUtf8mb4() {
        Integer tablasSinUtf8mb4 = jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.TABLES "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME <> 'flyway_schema_history' "
                        + "AND TABLE_COLLATION <> 'utf8mb4_0900_ai_ci'",
                Integer.class);

        assertThat(tablasSinUtf8mb4).isZero();
    }

    private int contar(String tabla) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + tabla, Integer.class);
    }
}
