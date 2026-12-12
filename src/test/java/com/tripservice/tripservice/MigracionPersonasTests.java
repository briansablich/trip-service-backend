package com.tripservice.tripservice;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.mysql.MySQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * V6 (Fase 3, paso 2) sobre una base con datos: en los demás tests corre con las tablas
 * vacías. Usa una base aparte del mismo contenedor, la migra hasta V5, carga un caso y
 * aplica V6.
 * <ul>
 *   <li>Persona 1: chofer en la agencia 1, y chofer y cliente en la agencia 2.</li>
 *   <li>Persona 2: chofer y cliente en la agencia 1.</li>
 *   <li>Persona 3: sin ficha.</li>
 *   <li>Personas 4 y 5: clientes de la agencia 2 con DNI vacío.</li>
 * </ul>
 */
class MigracionPersonasTests extends PruebaIntegracion {

    private static final String BASE = "migracion_v6";

    @Autowired
    private MySQLContainer mysql;

    private JdbcTemplate root;
    private JdbcTemplate jdbc;
    private Flyway flyway;

    @BeforeEach
    void migrarHastaV5ConDatos() {
        root = new JdbcTemplate(new DriverManagerDataSource(mysql.getJdbcUrl(), "root", mysql.getPassword()));
        root.execute("DROP DATABASE IF EXISTS " + BASE);
        root.execute("CREATE DATABASE " + BASE);
        String url = mysql.getJdbcUrl().replace("/" + mysql.getDatabaseName(), "/" + BASE);
        jdbc = new JdbcTemplate(new DriverManagerDataSource(url, "root", mysql.getPassword()));
        flyway = Flyway.configure()
                .dataSource(url, "root", mysql.getPassword())
                .locations("classpath:db/migration")
                .target("5")
                .load();
        flyway.migrate();

        jdbc.execute("INSERT INTO SISTEMA (IDSISTEMA, NOMBRE, ESTADO) VALUES (1, 'AGENCIA 1', TRUE), (2, 'AGENCIA 2', TRUE)");
        jdbc.execute("""
                INSERT INTO PERSONAS (NOMBRES, APELLIDOS, DNI) VALUES
                ('Compartida', 'Uno', '111'), ('Doble', 'Dos', '222'), ('Suelta', 'Tres', '333'),
                ('Blanco', 'Cuatro', ''), ('Blanco', 'Cinco', '  ')""");
        jdbc.execute("""
                INSERT INTO CHOFERES (PERSONA, SALDO, IDSISTEMA) VALUES
                (1, 0, 1), (2, 0, 1), (1, 0, 2)""");
        jdbc.execute("""
                INSERT INTO CLIENTES (PERSONA, IDSISTEMA) VALUES
                (1, 2), (2, 1), (4, 2), (5, 2)""");
    }

    @AfterEach
    void borrarLaBase() {
        root.execute("DROP DATABASE IF EXISTS " + BASE);
    }

    private void aplicarV6() {
        Flyway.configure()
                .configuration(flyway.getConfiguration())
                .target("6")
                .load()
                .migrate();
    }

    private int contar(String sql) {
        return jdbc.queryForObject(sql, Integer.class);
    }

    @Test
    void cadaFichaQuedaConUnaPersonaDeSuAgencia() {
        aplicarV6();

        assertThat(contar("""
                SELECT COUNT(*) FROM CHOFERES C JOIN PERSONAS P ON P.IDPERSONA = C.PERSONA
                WHERE P.IDSISTEMA <> C.IDSISTEMA""")).isZero();
        assertThat(contar("""
                SELECT COUNT(*) FROM CLIENTES C JOIN PERSONAS P ON P.IDPERSONA = C.PERSONA
                WHERE P.IDSISTEMA <> C.IDSISTEMA""")).isZero();
    }

    @Test
    void laPersonaDeDosAgenciasSeCopiaUnaVezParaLaOtra() {
        aplicarV6();

        assertThat(contar("SELECT IDSISTEMA FROM PERSONAS WHERE IDPERSONA = 1")).isEqualTo(1);
        assertThat(contar("SELECT PERSONA FROM CHOFERES WHERE IDSISTEMA = 1 AND PERSONA <> 2")).isEqualTo(1);
        Integer copia = jdbc.queryForObject(
                "SELECT IDPERSONA FROM PERSONAS WHERE DNI = '111' AND IDSISTEMA = 2", Integer.class);
        assertThat(copia).isNotEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT CONCAT(NOMBRES, ' ', APELLIDOS) FROM PERSONAS WHERE IDPERSONA = ?",
                String.class, copia)).isEqualTo("Compartida Uno");
        assertThat(contar("SELECT PERSONA FROM CHOFERES WHERE IDSISTEMA = 2")).isEqualTo(copia);
        assertThat(contar("SELECT PERSONA FROM CLIENTES WHERE IDSISTEMA = 2 AND PERSONA NOT IN (4, 5)")).isEqualTo(copia);
    }

    @Test
    void laPersonaConDosFichasDeLaMismaAgenciaNoSeCopia() {
        aplicarV6();

        assertThat(contar("SELECT COUNT(*) FROM PERSONAS WHERE DNI = '222'")).isEqualTo(1);
        assertThat(contar("SELECT COUNT(*) FROM CHOFERES WHERE PERSONA = 2")).isEqualTo(1);
        assertThat(contar("SELECT COUNT(*) FROM CLIENTES WHERE PERSONA = 2")).isEqualTo(1);
    }

    @Test
    void laPersonaSinFichaSeBorra() {
        aplicarV6();

        assertThat(contar("SELECT COUNT(*) FROM PERSONAS WHERE DNI = '333'")).isZero();
        assertThat(contar("SELECT COUNT(*) FROM PERSONAS")).isEqualTo(5);
    }

    @Test
    void elDniVacioQuedaComoSinDni() {
        aplicarV6();

        assertThat(contar("SELECT COUNT(*) FROM PERSONAS WHERE IDPERSONA IN (4, 5) AND DNI IS NULL")).isEqualTo(2);
    }

    @Test
    void elDniEsUnicoPorAgencia() {
        aplicarV6();

        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO PERSONAS (NOMBRES, DNI, IDSISTEMA) VALUES ('Otra', '222', 1)"))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        jdbc.update("INSERT INTO PERSONAS (NOMBRES, DNI, IDSISTEMA) VALUES ('Otra', '222', 2)");
        jdbc.update("INSERT INTO PERSONAS (NOMBRES, DNI, IDSISTEMA) VALUES ('Sin', NULL, 1), ('Sin', NULL, 1)");
    }

    @Test
    void quitaChoferxsistema() {
        aplicarV6();

        assertThat(contar("""
                SELECT COUNT(*) FROM information_schema.TABLES
                WHERE TABLE_SCHEMA = DATABASE() AND LOWER(TABLE_NAME) = 'choferxsistema'""")).isZero();
    }
}
