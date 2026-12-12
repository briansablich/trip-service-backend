package com.tripservice.tripservice;

import com.tripservice.tripservice.Config.UsuarioAutenticado;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Permisos por rol (D11, D24; Fase 2, paso 4), con los usuarios de la agencia 1:
 * dueño, admin y chofer (ficha 1, vehículo 1, rendición 1, viajes 1, 2, 4...).
 */
class PermisosTests extends PruebaApi {

    /**
     * Una fila por endpoint: patrón, ruta concreta para probarlo y quién puede usarlo.
     * Un permitido puede responder 200, 400, 404, etc.: solo se verifica que no sea 401 ni 403.
     * Para el chofer, la ruta usa lo suyo (ficha 1, vehículo 1, rendición 1, viaje 1).
     */
    record Endpoint(String metodo, String patron, String ruta, boolean duenio, boolean admin, boolean chofer) {
        @Override
        public String toString() {
            return metodo + " " + ruta;
        }
    }

    private static Endpoint e(String metodo, String patron, String ruta, boolean duenio, boolean admin, boolean chofer) {
        return new Endpoint(metodo, patron, ruta, duenio, admin, chofer);
    }

    private static final boolean SI = true;
    private static final boolean NO = false;

    static List<Endpoint> tabla() {
        return List.of(
                // Viajes
                e("GET", "/viaje/findpage", "/viaje/findpage", SI, SI, NO),
                e("GET", "/viaje/getentrefecha/{fecha1}/{fecha2}", "/viaje/getentrefecha/2000-01-01/2100-01-01", SI, SI, NO),
                e("GET", "/viaje/getenfecha/{fecha1}", "/viaje/getenfecha/" + FECHA_DATOS, SI, SI, NO),
                e("GET", "/viaje/getpageporidempresa/{id}", "/viaje/getpageporidempresa/1", SI, SI, NO),
                e("GET", "/viaje/getpageporidcliente/{id}", "/viaje/getpageporidcliente/1", SI, SI, NO),
                e("GET", "/viaje/getpageporchofer/{idchofer}", "/viaje/getpageporchofer/1", SI, SI, SI),
                e("GET", "/viaje/getallrendicionporchofer/{idchofer}/{incluir}", "/viaje/getallrendicionporchofer/1/true", SI, SI, SI),
                e("GET", "/viaje/getporid/{id}", "/viaje/getporid/1", SI, SI, SI),
                e("POST", "/viaje/guardar", "/viaje/guardar", SI, SI, NO),
                e("POST", "/viajes", "/viajes", SI, SI, NO),
                e("PUT", "/viajes/{id}", "/viajes/1", SI, SI, NO),
                e("GET", "/viajes/{id}/cambios", "/viajes/1/cambios", SI, SI, SI),
                // Choferes
                e("GET", "/chofer/getpage", "/chofer/getpage", SI, SI, NO),
                e("GET", "/chofer/getporid/{id}", "/chofer/getporid/1", SI, SI, SI),
                e("POST", "/chofer/guardar", "/chofer/guardar", SI, SI, NO),
                e("DELETE", "/chofer/deleteporid/{id}", "/chofer/deleteporid/3", SI, SI, NO),
                // Clientes
                e("GET", "/cliente/getporid/{idcliente}", "/cliente/getporid/1", SI, SI, NO),
                e("GET", "/cliente/getporempresa/{idempresa}", "/cliente/getporempresa/1", SI, SI, NO),
                e("POST", "/cliente/guardar", "/cliente/guardar", SI, SI, NO),
                e("DELETE", "/cliente/deleteporid/{id}", "/cliente/deleteporid/5", SI, SI, NO),
                // Empresas
                e("GET", "/empresa/getpage", "/empresa/getpage", SI, SI, NO),
                e("GET", "/empresa/getporid/{idempresa}", "/empresa/getporid/1", SI, SI, NO),
                e("POST", "/empresa/guardar", "/empresa/guardar", SI, SI, NO),
                e("DELETE", "/empresa/deleteporid/{id}", "/empresa/deleteporid/1", SI, SI, NO),
                // Vehículos
                e("GET", "/vehiculo/getpage", "/vehiculo/getpage", SI, SI, NO),
                e("GET", "/vehiculo/getporid/{id}", "/vehiculo/getporid/1", SI, SI, SI),
                e("GET", "/vehiculo/getporpatente/{patente}", "/vehiculo/getporpatente/ABC123", SI, SI, NO),
                e("GET", "/vehiculo/getportipo", "/vehiculo/getportipo?tipo=1", SI, SI, NO),
                e("POST", "/vehiculo/guardar", "/vehiculo/guardar", SI, SI, NO),
                e("DELETE", "/vehiculo/delete/{id}", "/vehiculo/delete/3", SI, SI, NO),
                e("DELETE", "/vehiculo/deleteporpatente/{patente}", "/vehiculo/deleteporpatente/GHI789", SI, SI, NO),
                // Rendiciones (D24: el admin las ve pero no las crea)
                e("GET", "/rendicionxchofer/findpage", "/rendicionxchofer/findpage", SI, SI, NO),
                e("GET", "/rendicionxchofer/getporid/{idrendicion}", "/rendicionxchofer/getporid/1", SI, SI, SI),
                e("GET", "/rendicionxchofer/getpagexchofer/{id}", "/rendicionxchofer/getpagexchofer/1", SI, SI, SI),
                e("POST", "/rendiciones", "/rendiciones", SI, NO, NO),
                e("GET", "/choferes/{id}/saldo", "/choferes/1/saldo", SI, SI, SI),
                e("PUT", "/rendiciones/{id}/estado", "/rendiciones/1/estado", SI, NO, NO),
                e("POST", "/choferes/{id}/movimientos", "/choferes/1/movimientos", SI, NO, NO),
                // Usuarios (el resto, en SeguridadTests)
                e("POST", "/usuario/registrar", "/usuario/registrar", SI, NO, NO),
                // Miembros de la agencia (A17, D28): solo el dueño
                e("GET", "/miembros", "/miembros", SI, NO, NO),
                e("PUT", "/miembros/{id}/rol", "/miembros/2/rol", SI, NO, NO),
                e("PUT", "/miembros/{id}/estado", "/miembros/2/estado", SI, NO, NO));
    }

    private Respuesta llamar(Endpoint endpoint, UsuarioAutenticado usuario) {
        token = tokenDe(usuario);
        return switch (endpoint.metodo()) {
            case "GET" -> get(endpoint.ruta());
            case "POST" -> post(endpoint.ruta(), "{}");
            case "PUT" -> put(endpoint.ruta(), "{}");
            case "DELETE" -> delete(endpoint.ruta());
            default -> throw new IllegalArgumentException(endpoint.metodo());
        };
    }

    private void verificar(Endpoint endpoint, UsuarioAutenticado usuario, boolean permitido) {
        int estado = llamar(endpoint, usuario).estado();
        if (permitido) {
            assertThat(estado).as("%s como %s", endpoint, usuario.rol()).isNotIn(401, 403);
        } else {
            assertThat(estado).as("%s como %s", endpoint, usuario.rol()).isEqualTo(403);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("tabla")
    void duenio(Endpoint endpoint) {
        verificar(endpoint, DUENIO_1, endpoint.duenio());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("tabla")
    void admin(Endpoint endpoint) {
        verificar(endpoint, ADMIN_1, endpoint.admin());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("tabla")
    void chofer(Endpoint endpoint) {
        verificar(endpoint, CHOFER_1, endpoint.chofer());
    }

    /** Lo que solo se sabe al leer el dato: el chofer 1 contra lo del chofer 2. */
    @Nested
    class ElChoferSoloVeLoSuyo {

        private void comoChofer1() {
            token = tokenDe(CHOFER_1);
        }

        @Test
        void viajes() {
            comoChofer1();
            assertThat(get("/viaje/getporid/1").estado()).isEqualTo(200);
            // El viaje 6 es del chofer 2: responde como si no existiera.
            assertThat(get("/viaje/getporid/6").estado()).isEqualTo(404);
            assertThat(get("/viaje/getpageporchofer/2").estado()).isEqualTo(403);
            assertThat(get("/viaje/getallrendicionporchofer/2/false").estado()).isEqualTo(403);
        }

        @Test
        void fichaYVehiculo() {
            comoChofer1();
            assertThat(get("/chofer/getporid/1").estado()).isEqualTo(200);
            assertThat(get("/chofer/getporid/2").estado()).isEqualTo(403);
            assertThat(get("/vehiculo/getporid/1").estado()).isEqualTo(200);
            assertThat(get("/vehiculo/getporid/2").estado()).isEqualTo(404);
        }

        @Test
        void rendiciones() {
            jdbc.update("""
                    INSERT INTO RENDICIONESXCHOFER
                        (CHOFER, FECHAHORACREACION, FECHAHORAACTUALIZACION, TOTALRENDIDO, OBSERVACIONES, IDSISTEMA)
                    VALUES (2, NOW(), NOW(), 100.00, 'del chofer 2', 1)""");
            comoChofer1();
            assertThat(get("/rendicionxchofer/getporid/1").estado()).isEqualTo(200);
            assertThat(get("/rendicionxchofer/getporid/2").estado()).isEqualTo(404);
            assertThat(get("/rendicionxchofer/getpagexchofer/2").estado()).isEqualTo(403);
        }

        /** Un usuario CHOFER sin ficha (el registro lo impide) no ve nada de choferes. */
        @Test
        void choferSinFicha() {
            token = tokenDe(new UsuarioAutenticado(3, (short) 1, "CHOFER", null));
            assertThat(get("/viaje/getpageporchofer/1").estado()).isEqualTo(403);
            assertThat(get("/chofer/getporid/1").estado()).isEqualTo(403);
            assertThat(get("/viaje/getporid/1").estado()).isEqualTo(404);
            assertThat(get("/vehiculo/getporid/1").estado()).isEqualTo(404);
        }

        @Test
        void elAdminVePeroNoCreaRendiciones() {
            token = tokenDe(ADMIN_1);
            assertThat(get("/rendicionxchofer/getporid/1").estado()).isEqualTo(200);
            assertThat(post("/rendiciones", """
                    {"chofer": {"id": 1}, "observaciones": "x", "viajes": [10]}""")
                    .estado()).isEqualTo(403);
            assertThat(contar("SELECT COUNT(*) FROM RENDICIONESXCHOFER")).isEqualTo(1);
        }
    }

    /** Ningún endpoint queda sin declarar sus permisos, y la tabla de arriba los cubre a todos. */
    @Nested
    class TodosLosEndpointsDeclaranPermisos {

        @Autowired
        @Qualifier("requestMappingHandlerMapping")
        private RequestMappingHandlerMapping mapeos;

        private Map<RequestMappingInfo, HandlerMethod> propios() {
            return mapeos.getHandlerMethods().entrySet().stream()
                    .filter(m -> m.getValue().getBeanType().getPackageName().startsWith("com.tripservice"))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }

        @Test
        void cadaMetodoTienePreAuthorize() {
            List<String> sinPermisos = propios().values().stream()
                    .filter(h -> !h.hasMethodAnnotation(PreAuthorize.class))
                    .map(HandlerMethod::toString)
                    .toList();

            assertThat(sinPermisos).isEmpty();
        }

        @Test
        void laTablaCubreTodosLosEndpoints() {
            Set<String> publicosOProbadosEnSeguridad = Set.of(
                    "POST /usuario/loguear", "POST /usuario/renovar", "POST /usuario/salir",
                    "PUT /sesiones/agencia");
            Set<String> endpoints = new TreeSet<>();
            propios().keySet().forEach(info -> info.getMethodsCondition().getMethods().forEach(metodo ->
                    info.getPatternValues().forEach(patron -> endpoints.add(metodo + " " + patron))));
            endpoints.removeAll(publicosOProbadosEnSeguridad);

            Set<String> enLaTabla = tabla().stream()
                    .map(e -> e.metodo() + " " + e.patron())
                    .collect(Collectors.toCollection(TreeSet::new));

            assertThat(enLaTabla).isEqualTo(endpoints);
        }
    }

}
