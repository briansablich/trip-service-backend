package com.tripservice.tripservice;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.mysql.MySQLContainer;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * V10 (Fase 3, paso 4a) sobre una base con una rendición: en los demás tests corre con las
 * tablas vacías. Usa una base aparte del mismo contenedor, la migra hasta V9 con un viaje
 * compartido por los choferes 1 y 2, ya rendido al chofer 1, y aplica V10.
 */
class MigracionRendicionesTests extends PruebaIntegracion {

    private static final String BASE = "migracion_v10";

    @Autowired
    private MySQLContainer mysql;

    private JdbcTemplate root;
    private JdbcTemplate jdbc;
    private String url;

    @BeforeEach
    void migrarHastaV9ConUnaRendicion() {
        root = new JdbcTemplate(new DriverManagerDataSource(mysql.getJdbcUrl(), "root", mysql.getPassword()));
        root.execute("DROP DATABASE IF EXISTS " + BASE);
        root.execute("CREATE DATABASE " + BASE);
        url = mysql.getJdbcUrl().replace("/" + mysql.getDatabaseName(), "/" + BASE);
        jdbc = new JdbcTemplate(new DriverManagerDataSource(url, "root", mysql.getPassword()));
        migrarHasta("9");

        jdbc.execute("INSERT INTO SISTEMA (IDSISTEMA, NOMBRE, ESTADO) VALUES (1, 'AGENCIA 1', TRUE)");
        jdbc.execute("""
                INSERT INTO PERSONAS (NOMBRES, APELLIDOS, DNI, IDSISTEMA) VALUES
                ('Chofer', 'Uno', '111', 1), ('Chofer', 'Dos', '222', 1), ('Pasajero', 'Tres', '333', 1)""");
        jdbc.execute("INSERT INTO CHOFERES (PERSONA, SALDO, IDSISTEMA) VALUES (1, 500, 1), (2, 0, 1)");
        jdbc.execute("INSERT INTO CLIENTES (PERSONA, IDSISTEMA) VALUES (3, 1)");
        jdbc.execute("""
                INSERT INTO VIAJES (CLIENTE, CLIENTEPAGADOR, IMPORTE, COMISION, FECHA, HORABUSQUEDA,
                                    FECHAHORACREACION, FECHAHORAACTUALIZACION, IDSISTEMA)
                VALUES (1, 1, 1000, 200, '2026-06-15', '10:00', NOW(), NOW(), 1)""");
        jdbc.execute("INSERT INTO TRAMOS (VIAJE, ORDEN, CHOFER, IMPORTE) VALUES (1, 1, 1, 500), (1, 2, 2, 500)");
        jdbc.execute("""
                INSERT INTO RENDICIONESXCHOFER (CHOFER, TOTALRENDIDO, IDSISTEMA) VALUES (1, 400, 1)""");
        jdbc.execute("INSERT INTO RENDICIONXVIAJES (VIAJE, IDRENDICION, IDSISTEMA) VALUES (1, 1, 1)");
        migrarHasta("10");
    }

    @AfterEach
    void borrarLaBase() {
        root.execute("DROP DATABASE IF EXISTS " + BASE);
    }

    private void migrarHasta(String version) {
        Flyway.configure()
                .dataSource(url, "root", mysql.getPassword())
                .locations("classpath:db/migration")
                .target(version)
                .load()
                .migrate();
    }

    @Test
    void laFilaRendidaQuedaConElChoferDeLaRendicionYSinImporte() {
        Map<String, Object> fila = jdbc.queryForMap("SELECT * FROM RENDICIONXVIAJES WHERE VIAJE = 1");

        assertThat(fila.get("CHOFER")).isEqualTo(1L);
        assertThat(fila.get("IMPORTE")).isNull();
    }

    /** P5: el otro chofer del viaje puede rendir su parte. */
    @Test
    void elOtroChoferPuedeRendirElMismoViaje() {
        jdbc.execute("INSERT INTO RENDICIONESXCHOFER (CHOFER, TOTALRENDIDO, IDSISTEMA) VALUES (2, 500, 1)");
        jdbc.execute("INSERT INTO RENDICIONXVIAJES (VIAJE, CHOFER, IDRENDICION, IDSISTEMA) VALUES (1, 2, 2, 1)");

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM RENDICIONXVIAJES WHERE VIAJE = 1", Integer.class))
                .isEqualTo(2);
    }

    @Test
    void laRendicionAnteriorNoTieneAutorNiFormaDePago() {
        Map<String, Object> rendicion = jdbc.queryForMap("SELECT * FROM RENDICIONESXCHOFER WHERE IDRENDICION = 1");

        assertThat(rendicion.get("AUTOR")).isNull();
        assertThat(rendicion.get("FORMADEPAGO")).isNull();
    }

    @Test
    void elChoferYaNoGuardaSaldo() {
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND LOWER(TABLE_NAME) = 'choferes' AND COLUMN_NAME = 'SALDO'""",
                Integer.class)).isZero();
    }
}
