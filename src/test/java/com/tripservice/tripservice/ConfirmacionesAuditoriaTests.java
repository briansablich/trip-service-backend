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

    /** V6, corregido en la Fase 3, paso 3a: editar un viaje existente (el 6) cambiando el importe. */
    @Test
    void v6_editarUnViaje() {
        Respuesta r = post("/viaje/guardar", """
                {"id": 6, "tramos": [{"orden": 1, "chofer": {"id": 2}}], "cliente": {"id": 2}, "empresaPagadora": {"id": 2},
                 "tipoviaje": "DE_MOMENTO", "importe": 9999, "comision": 300.05, "estado": "FINALIZADO",
                 "fecha": "2026-06-15", "horaBusqueda": "12:00", "zonaOrigen": "Ramos Mejía",
                 "zonaDestino": "Belgrano", "llevaFactura": true, "numeroFactura": "1005", "facturaHecha": true,
                 "emisorFactura": "CHOFER", "choferFactura": {"id": 2}, "cobrado": true, "cobrador": "CHOFER",
                 "choferCobro": {"id": 2},
                 "mediodepago": "TARJETA", "idsistema": {"id": 1},
                 "domiciliosxviajes": []}""");

        assertThat(r.estado()).isEqualTo(201);
        assertThat(jdbc.queryForObject("SELECT IMPORTE FROM VIAJES WHERE IDVIAJE = 6", BigDecimal.class))
                .isEqualByComparingTo("9999");
        assertThat(contar("SELECT COUNT(*) FROM VIAJES WHERE IDVIAJE = 6 AND FECHAHORACREACION IS NOT NULL"))
                .isEqualTo(1);
    }

    /** V7, corregido en la Fase 3, paso 3a: un viaje sin estado empieza SIN_ASIGNAR. */
    @Test
    void v7_crearUnViajeSinEstadoQuedaSinAsignar() {
        Respuesta r = post("/viaje/guardar", """
                {"tramos": [{"orden": 1, "chofer": {"id": 1}}], "cliente": {"id": 1}, "empresaPagadora": {"id": 1},
                 "tipoviaje": "RESERVA", "importe": 1000, "comision": 100, "fecha": "2030-01-15", "horaBusqueda": "12:00",
                 "zonaOrigen": "Morón", "zonaDestino": "Centro",
                 "llevaFactura": true, "numeroFactura": "9003", "mediodepago": "EFECTIVO", "idsistema": {"id": 1},
                 "domiciliosxviajes": []}""");

        assertThat(r.estado()).isEqualTo(201);
        assertThat(jdbc.queryForObject("SELECT ESTADO FROM VIAJES WHERE NUMEROFACTURA = '9003'", String.class))
                .isEqualTo("SIN_ASIGNAR");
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
