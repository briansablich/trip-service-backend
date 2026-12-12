package com.tripservice.tripservice;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Congela el comportamiento actual de las escrituras (pruebas 01 a 33 que estaban en
 * docs/pruebas.md y en la colección de Postman pruebas-manuales, con los mismos
 * cuerpos). Cada test arranca con los datos de db/04-datos-prueba.sql, así que no
 * dependen del orden.
 *
 * Los marcados "Comportamiento actual incorrecto" fijan lo que hace hoy el código
 * aunque esté mal: cuando se corrija, el test se actualiza en esa misma tarea.
 */
class EscriturasTests extends PruebaApi {

    private int choferes() {
        return contar("SELECT COUNT(*) FROM CHOFERES");
    }

    private int personas() {
        return contar("SELECT COUNT(*) FROM PERSONAS");
    }

    private int domicilios() {
        return contar("SELECT COUNT(*) FROM DOMICILIOS");
    }

    @Nested
    class Chofer {

        private static final String CHOFER_NUEVO = """
                {"persona": {"nombres": "Prueba", "apellidos": "Chofer", "dni": "90000001"},
                 "vehiculo": {"id": 1},
                 "domicilio": {"direccion": "Calle Prueba 1", "localidad": "CABA",
                               "idsistema": {"id": 1}, "provincia": {"id": 1}},
                 "estado": true, "idsistema": {"id": 1}}""";

        @Test
        void p01_choferNuevo() {
            Respuesta r = post("/chofer/guardar", CHOFER_NUEVO);

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(List.of(choferes(), personas(), domicilios())).containsExactly(4, 9, 7);
        }

        @Test
        void p02_mismoChoferRepetido() {
            post("/chofer/guardar", CHOFER_NUEVO);

            Respuesta r = post("/chofer/guardar", CHOFER_NUEVO);

            assertThat(r.estado()).isEqualTo(500);
            assertThat(List.of(choferes(), personas(), domicilios())).containsExactly(4, 9, 7);
        }

        /**
         * Responde 500 (debería ser 400; E1, Fase 3). Desde la Fase 2, paso 5 el domicilio se inserta y
         * falla dentro de la transacción del chofer: se deshace todo y ya no queda la persona
         * sin chofer (antes, E1). El cuerpo pasa de {@code false} al error genérico.
         */
        @Test
        void p03_domicilioSinProvincia() {
            Respuesta r = post("/chofer/guardar", """
                    {"persona": {"nombres": "Prueba", "apellidos": "Chofer", "dni": "90000002"},
                     "vehiculo": {"id": 1},
                     "domicilio": {"direccion": "Calle Prueba 2", "localidad": "CABA",
                                   "idsistema": {"id": 1}},
                     "estado": true, "idsistema": {"id": 1}}""");

            assertThat(r.estado()).isEqualTo(500);
            assertThat(List.of(choferes(), personas(), domicilios())).containsExactly(3, 8, 6);
        }

        @Test
        void p04_cambiarEstadoDelChofer3() {
            Respuesta r = delete("/chofer/deleteporid/3");

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(estadoChofer3()).isFalse();
        }

        @Test
        void p05_cambiarEstadoOtraVez() {
            delete("/chofer/deleteporid/3");

            Respuesta r = delete("/chofer/deleteporid/3");

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(estadoChofer3()).isTrue();
        }

        @Test
        void p06_choferInexistente() {
            Respuesta r = delete("/chofer/deleteporid/9999");

            assertThat(r).isEqualTo(new Respuesta(404, "false"));
            assertThat(choferes()).isEqualTo(3);
        }

        private boolean estadoChofer3() {
            return jdbc.queryForObject("SELECT ESTADO FROM CHOFERES WHERE IDCHOFER = 3", Boolean.class);
        }
    }

    @Nested
    class Cliente {

        private static final String CLIENTE_NUEVO = """
                {"persona": {"nombres": "Prueba", "apellidos": "Cliente", "dni": "90000003"},
                 "empresa": {"id": 2},
                 "domicilio": {"direccion": "Calle Cliente 100", "localidad": "CABA",
                               "idsistema": {"id": 1}, "provincia": {"id": 1}},
                 "estado": true, "idsistema": {"id": 1}}""";

        private int clientes() {
            return contar("SELECT COUNT(*) FROM CLIENTES");
        }

        @Test
        void p07_clienteNuevo() {
            Respuesta r = post("/cliente/guardar", CLIENTE_NUEVO);

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(List.of(clientes(), personas(), domicilios())).containsExactly(6, 9, 7);
        }

        /**
         * Comportamiento actual incorrecto: responde 500 (debería ser 409, E1). Desde la Fase 3,
         * paso 2 el alta es transaccional: el domicilio que guardaba antes de fallar se deshace y
         * ya no queda suelto. El cuerpo pasa de {@code false} al error genérico, como en p03.
         */
        @Test
        void p08_mismoClienteRepetido() {
            post("/cliente/guardar", CLIENTE_NUEVO);

            Respuesta r = post("/cliente/guardar", CLIENTE_NUEVO);

            assertThat(r.estado()).isEqualTo(500);
            assertThat(List.of(clientes(), personas(), domicilios())).containsExactly(6, 9, 7);
        }

        @Test
        void p09_cambiarEstadoDelCliente5() {
            Respuesta r = delete("/cliente/deleteporid/5");

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(estadoCliente5()).isFalse();
        }

        @Test
        void p10_cambiarEstadoOtraVez() {
            delete("/cliente/deleteporid/5");

            Respuesta r = delete("/cliente/deleteporid/5");

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(estadoCliente5()).isTrue();
        }

        private boolean estadoCliente5() {
            return jdbc.queryForObject("SELECT ESTADO FROM CLIENTES WHERE IDCLIENTE = 5", Boolean.class);
        }
    }

    @Nested
    class Empresa {

        private static final String EMPRESA_NUEVA = """
                {"nombre": "Empresa Prueba",
                 "domicilio": {"direccion": "Calle Empresa 200", "localidad": "CABA",
                               "idsistema": {"id": 1}, "provincia": {"id": 1}},
                 "cuit": "30-00000000-1", "email": "prueba@empresa.test",
                 "estado": true, "idsistema": {"id": 1}}""";

        private int empresas() {
            return contar("SELECT COUNT(*) FROM EMPRESAS");
        }

        @Test
        void p11_empresaNueva() {
            Respuesta r = post("/empresa/guardar", EMPRESA_NUEVA);

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(empresas()).isEqualTo(3);
        }

        /** Comportamiento actual incorrecto: se duplica la empresa con el mismo CUIT (E5). */
        @Test
        void p12_mismaEmpresaRepetida() {
            post("/empresa/guardar", EMPRESA_NUEVA);

            Respuesta r = post("/empresa/guardar", EMPRESA_NUEVA);

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(contar("SELECT COUNT(*) FROM EMPRESAS WHERE CUIT = '30-00000000-1'")).isEqualTo(2);
        }

        @Test
        void p13_cambiarEstadoDeLaEmpresa1() {
            Respuesta r = delete("/empresa/deleteporid/1");

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(estadoEmpresa1()).isFalse();
        }

        @Test
        void p14_cambiarEstadoOtraVez() {
            delete("/empresa/deleteporid/1");

            Respuesta r = delete("/empresa/deleteporid/1");

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(estadoEmpresa1()).isTrue();
        }

        private boolean estadoEmpresa1() {
            return jdbc.queryForObject("SELECT ESTADO FROM EMPRESAS WHERE IDEMPRESA = 1", Boolean.class);
        }
    }

    @Nested
    class Vehiculo {

        private static final String VEHICULO = """
                {"tipo": {"id": 2}, "modelo": 2024, "nombremodelo": "Prueba", "marca": "Prueba",
                 "patente": "%s", "taxi": true, "estado": true, "idsistema": {"id": 1}}""";

        private int vehiculos() {
            return contar("SELECT COUNT(*) FROM VEHICULOS");
        }

        private boolean estadoVehiculo4() {
            return jdbc.queryForObject("SELECT ESTADO FROM VEHICULOS WHERE IDVEHICULO = 4", Boolean.class);
        }

        @Test
        void p15_vehiculoNuevo() {
            Respuesta r = post("/vehiculo/guardar", VEHICULO.formatted("PRB001"));

            assertThat(r).isEqualTo(new Respuesta(201, "true"));
            assertThat(vehiculos()).isEqualTo(6);
        }

        @Test
        void p16_patenteRepetida() {
            Respuesta r = post("/vehiculo/guardar", VEHICULO.formatted("ABC123"));

            assertThat(r).isEqualTo(new Respuesta(500, "false"));
            assertThat(vehiculos()).isEqualTo(5);
        }

        @Test
        void p17_cambiarEstadoPorId() {
            Respuesta r = delete("/vehiculo/delete/4");

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(estadoVehiculo4()).isFalse();
        }

        @Test
        void p18_cambiarEstadoPorPatente() {
            delete("/vehiculo/delete/4");

            Respuesta r = delete("/vehiculo/deleteporpatente/JKL012");

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(estadoVehiculo4()).isTrue();
        }

        /** Corregido en la Fase 2, paso 5 (B3): antes respondía 200 false. */
        @Test
        void p19_vehiculoInexistente() {
            Respuesta r = delete("/vehiculo/delete/9999");

            assertThat(r.estado()).isEqualTo(404);
            assertThat(delete("/vehiculo/deleteporpatente/NOEXISTE").estado()).isEqualTo(404);
            assertThat(vehiculos()).isEqualTo(5);
        }
    }

    /** Desde la Fase 3, paso 4a, las rendiciones se crean con POST /rendiciones (D36). */
    @Nested
    class Rendicion {

        private static final String RENDICION = """
                {"chofer": {"id": %d}, "totalrendido": %s, "observaciones": "%s", "viajes": %s}""";

        private int rendiciones() {
            return contar("SELECT COUNT(*) FROM RENDICIONESXCHOFER");
        }

        private List<Long> viajesDeLaRendicion(long id) {
            return jdbc.queryForList(
                    "SELECT VIAJE FROM RENDICIONXVIAJES WHERE IDRENDICION = ? ORDER BY VIAJE", Long.class, id);
        }

        /** Antes respondía 500; desde el paso 4a, 400 con el motivo y no guarda nada. */
        @Test
        void p20_incluyeUnViajeDeOtroChofer() {
            Respuesta r = post("/rendiciones", RENDICION.formatted(1, "100", "otro chofer", "[10, 6]"));

            assertThat(r.estado()).isEqualTo(400);
            assertThat(rendiciones()).isEqualTo(1);
            assertThat(viajesDeLaRendicion(1)).containsExactly(1L, 2L, 4L);
            assertThat(contar("SELECT COUNT(*) FROM RENDICIONXVIAJES WHERE VIAJE = 10")).isZero();
        }

        /** Antes respondía 500; desde el paso 4a, 400. */
        @Test
        void p21_viajeYaRendido() {
            Respuesta r = post("/rendiciones", RENDICION.formatted(1, "100", "ya rendido", "[2]"));

            assertThat(r.estado()).isEqualTo(400);
            assertThat(rendiciones()).isEqualTo(1);
        }

        /** Antes respondía 500; desde la Fase 2, paso 3, 400 con el viaje que falta. */
        @Test
        void p22_viajeInexistente() {
            Respuesta r = post("/rendiciones", RENDICION.formatted(1, "100", "inexistente", "[9999]"));

            assertThat(r.estado()).isEqualTo(400);
            assertThat(rendiciones()).isEqualTo(1);
        }

        /** Antes guardaba el total del pedido (P2); desde el paso 4a lo calcula el sistema: -95 - 420. */
        @Test
        void p23_elTotalDelPedidoNoCuenta() {
            Respuesta r = post("/rendiciones", RENDICION.formatted(1, "1", "total arbitrario", "[10, 13]"));

            assertThat(r.estado()).isEqualTo(201);
            assertThat(rendiciones()).isEqualTo(2);
            assertThat(viajesDeLaRendicion(2)).containsExactly(10L, 13L);
            assertThat(jdbc.queryForObject(
                    "SELECT TOTALRENDIDO FROM RENDICIONESXCHOFER WHERE IDRENDICION = 2", BigDecimal.class))
                    .isEqualByComparingTo("-515");
        }

        /** Antes rendía un viaje CANCELADO (P3); desde el paso 4a, 400. */
        @Test
        void p24_viajeCancelado() {
            Respuesta r = post("/rendiciones", RENDICION.formatted(3, "500.75", "viaje cancelado", "[3]"));

            assertThat(r.estado()).isEqualTo(400);
            assertThat(rendiciones()).isEqualTo(1);
        }
    }

    @Nested
    class Viaje {

        private static final String VIAJE = """
                {"tramos": [{"orden": 1, "chofer": {"id": 1}}], "cliente": {"id": 1}, "empresaPagadora": {"id": 1},
                 "tipoviaje": "RESERVA", %s
                 "comision": 100, "estado": "ASIGNADO", "fecha": "2030-01-15", "horaBusqueda": "12:00",
                 "zonaOrigen": "Morón", "zonaDestino": "Centro",
                 "llevaFactura": true, "numeroFactura": "%d", "mediodepago": "EFECTIVO", "idsistema": {"id": 1},
                 "domiciliosxviajes": []}""";

        private int viajesConFactura(int factura) {
            return contar("SELECT COUNT(*) FROM VIAJES WHERE NUMEROFACTURA = ?", String.valueOf(factura));
        }

        private int viajeExiste(long id) {
            return contar("SELECT COUNT(*) FROM VIAJES WHERE IDVIAJE = ?", id);
        }

        @Test
        void p25_viajeNuevo() {
            Respuesta r = post("/viaje/guardar", VIAJE.formatted("\"importe\": 1000,", 9001));

            assertThat(r).isEqualTo(new Respuesta(201, "true"));
            assertThat(viajesConFactura(9001)).isEqualTo(1);
        }

        /**
         * V16, corregido en la Fase 3, paso 3a: un pedido sin "domiciliosxviajes" es válido
         * (alta rápida). La colección de Postman no mandaba ese campo.
         */
        @Test
        void p25b_viajeNuevoSinDomicilios() {
            Respuesta r = post("/viaje/guardar", """
                    {"tramos": [{"orden": 1, "chofer": {"id": 1}}], "cliente": {"id": 1}, "empresaPagadora": {"id": 1},
                     "tipoviaje": "RESERVA", "importe": 1000,
                     "comision": 100, "estado": "ASIGNADO", "fecha": "2030-01-15", "horaBusqueda": "12:00",
                     "zonaOrigen": "Morón", "zonaDestino": "Centro",
                     "llevaFactura": true, "numeroFactura": "9001", "mediodepago": "EFECTIVO", "idsistema": {"id": 1}}""");

            assertThat(r).isEqualTo(new Respuesta(201, "true"));
            assertThat(viajesConFactura(9001)).isEqualTo(1);
        }

        /** Desde la Fase 3, paso 3a el importe puede faltar hasta completar el viaje (D32). */
        @Test
        void p26_sinImporte() {
            Respuesta r = post("/viaje/guardar", VIAJE.formatted("", 9002));

            assertThat(r).isEqualTo(new Respuesta(201, "true"));
            assertThat(contar("SELECT COUNT(*) FROM VIAJES WHERE NUMEROFACTURA = '9002' AND IMPORTE IS NULL")).isEqualTo(1);
        }

        /**
         * V1, Fase 2, paso 5: los viajes no se borran (se cancelan). La ruta de borrado ya no
         * existe; reemplaza a p27, p28 y p29.
         */
        @Test
        void p27_borrarUnViajeYaNoEsPosible() {
            Respuesta r = delete("/viaje/deleteporid/17");

            assertThat(r.estado()).isEqualTo(404);
            assertThat(viajeExiste(17)).isEqualTo(1);
            assertThat(contar("SELECT COUNT(*) FROM VIAJES")).isEqualTo(17);
        }
    }

    @Nested
    class Usuario {

        private static final String USUARIO = """
                {"email": "prueba@correo.test", "contrasenia": "%s", "rol": "ADMIN"}""";

        private int usuarios() {
            return contar("SELECT COUNT(*) FROM USUARIOS");
        }

        @Test
        void p30_registrar() {
            Respuesta r = post("/usuario/registrar", USUARIO.formatted("Clave123"));

            assertThat(r).isEqualTo(new Respuesta(201, ""));
            assertThat(usuarios()).isEqualTo(5);
            assertThat(contar("SELECT LENGTH(CONTRASENIA) FROM USUARIOS WHERE EMAIL = 'prueba@correo.test'"))
                    .isEqualTo(60);
        }

        @Test
        void p31_emailRepetido() {
            post("/usuario/registrar", USUARIO.formatted("Clave123"));

            Respuesta r = post("/usuario/registrar", USUARIO.formatted("Clave123"));

            assertThat(r.estado()).isEqualTo(409);
            assertThat(usuarios()).isEqualTo(5);
        }

        @Test
        void p32_loginCorrecto() {
            post("/usuario/registrar", USUARIO.formatted("Clave123"));

            Respuesta r = post("/usuario/loguear", USUARIO.formatted("Clave123"));

            assertThat(r.estado()).isEqualTo(200);
            assertThat(r.cuerpo()).contains("tokenAcceso", "tokenRenovacion");
        }

        @Test
        void p33_loginConClaveIncorrecta() {
            post("/usuario/registrar", USUARIO.formatted("Clave123"));

            Respuesta r = post("/usuario/loguear", USUARIO.formatted("incorrecta"));

            assertThat(r.estado()).isEqualTo(401);
        }
    }
}
