package com.tripservice.tripservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que las migraciones de Flyway se apliquen sobre una base vacía.
 */
@SpringBootTest
@Import(TestcontainersConfig.class)
class MigracionesFlywayTests {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void aplicaV1yV2() {
        List<String> versiones = jdbc.queryForList(
                "SELECT version FROM flyway_schema_history WHERE success = 1 ORDER BY installed_rank",
                String.class);

        assertThat(versiones).containsExactly("1", "2");
    }

    @Test
    void cargaLosDatosFijos() {
        assertThat(contar("PROVINCIAS")).isEqualTo(24);
        assertThat(contar("ROL")).isEqualTo(3);
        assertThat(contar("TIPOS_VEHICULOS")).isEqualTo(4);
    }

    @Test
    void creaElProcedimientoDeViajesRendidos() {
        Integer procedimientos = jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.ROUTINES "
                        + "WHERE ROUTINE_SCHEMA = DATABASE() AND ROUTINE_NAME = 'GetViajesRendidos'",
                Integer.class);

        assertThat(procedimientos).isEqualTo(1);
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
