package com.tripservice.tripservice;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Hallazgos de docs/auditoria.md marcados "no verificado" que se confirman o se
 * descartan con un test (Fase 1, paso 5). Fijan el comportamiento actual, aunque
 * sea incorrecto: cuando se corrija cada hallazgo, el test se actualiza ahí.
 */
class ConfirmacionesAuditoriaTests extends PruebaApi {

    /** V6: editar un viaje existente (el 6) cambiando el importe. */
    @Test
    void v6_editarUnViajeFalla() {
        Respuesta r = post("/viaje/guardar", """
                {"id": 6, "chofer": {"id": 2}, "cliente": {"id": 2}, "tipoviaje": "Premium",
                 "importe": 9999, "comision": 300.05, "estado": "FINALIZADO",
                 "fechahoraviaje": "2026-06-15T12:00:00Z", "pagado": true, "factura": 1005,
                 "mediodepago": "Tarjeta", "idsistema": {"id": 1},
                 "domiciliosxviajes": []}""");

        assertThat(r.estado()).isEqualTo(500);
        assertThat(jdbc.queryForObject("SELECT IMPORTE FROM VIAJES WHERE IDVIAJE = 6", BigDecimal.class))
                .isEqualByComparingTo("2000.50");
    }

    /** V7: crear un viaje sin estado. */
    @Test
    void v7_crearUnViajeSinEstadoFalla() {
        Respuesta r = post("/viaje/guardar", """
                {"chofer": {"id": 1}, "cliente": {"id": 1}, "tipoviaje": "Normal",
                 "importe": 1000, "comision": 100, "fechahoraviaje": "2030-01-15T15:00:00Z",
                 "pagado": false, "factura": 9003, "mediodepago": "Efectivo", "idsistema": {"id": 1},
                 "domiciliosxviajes": []}""");

        assertThat(r.estado()).isEqualTo(500);
        assertThat(contar("SELECT COUNT(*) FROM VIAJES WHERE FACTURA = 9003")).isZero();
    }

    /**
     * A3, corregido en la Fase 2, paso 5: un alta sin DNI crea su propia persona, aunque ya
     * haya otras sin DNI. Antes fallaba con 500.
     */
    @Test
    void a3_choferSinDniConDosPersonasSinDniSeCrea() {
        jdbc.update("INSERT INTO PERSONAS (NOMBRES, APELLIDOS, DNI, IDSISTEMA) VALUES ('Sin', 'Dni Uno', NULL, 1), ('Sin', 'Dni Dos', NULL, 1)");

        Respuesta r = post("/chofer/guardar", """
                {"persona": {"nombres": "Otro", "apellidos": "Sin Dni"},
                 "vehiculo": {"id": 1},
                 "domicilio": {"direccion": "Calle Prueba 3", "localidad": "CABA",
                               "idsistema": {"id": 1}, "provincia": {"id": 1}},
                 "saldo": 0, "estado": true, "idsistema": {"id": 1}}""");

        assertThat(r).isEqualTo(new Respuesta(200, "true"));
        assertThat(contar("SELECT COUNT(*) FROM CHOFERES")).isEqualTo(4);
        assertThat(contar("SELECT COUNT(*) FROM PERSONAS WHERE DNI IS NULL")).isEqualTo(3);
    }

    /**
     * U2, corregido en la Fase 2, paso 2: el email es único global (V3). El mismo email en
     * otra agencia se rechaza y el login sigue funcionando.
     */
    @Test
    void u2_mismoEmailEnDosAgenciasSeRechaza() {
        String usuario = """
                {"email": "repetido@correo.test", "contrasenia": "Clave123", "rol": "ADMIN"}""";
        Respuesta agencia1 = post("/usuario/registrar", usuario);
        token = tokenDe(DUENIO_2);
        Respuesta agencia2 = post("/usuario/registrar", usuario);

        Respuesta login = post("/usuario/loguear", usuario);

        assertThat(agencia1.estado()).isEqualTo(201);
        assertThat(agencia2.estado()).isEqualTo(409);
        assertThat(contar("SELECT COUNT(*) FROM USUARIOS WHERE EMAIL = 'repetido@correo.test'")).isEqualTo(1);
        assertThat(login.estado()).isEqualTo(200);
    }
}
