package com.tripservice.tripservice;

import com.tripservice.tripservice.Exception.ConflictoException;
import com.tripservice.tripservice.Exception.DatoInvalidoException;
import com.tripservice.tripservice.Service.Agencia.AltaAgenciaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Alta de agencia y primer dueño (D23). El perfil alta-agencia solo llama a este servicio. */
class AltaAgenciaTests extends PruebaApi {

    @Autowired
    private AltaAgenciaService altaAgencia;

    @Test
    void creaLaAgenciaYSuDuenio() {
        Short id = altaAgencia.crear("  AGENCIA NUEVA ", "Duenio@Nueva.test", "Clave123");

        assertThat(id).isEqualTo((short) 4);
        assertThat(jdbc.queryForMap("SELECT NOMBRE, ESTADO FROM SISTEMA WHERE IDSISTEMA = 4"))
                .containsEntry("NOMBRE", "AGENCIA NUEVA").containsEntry("ESTADO", true);
        assertThat(jdbc.queryForMap("SELECT M.ROL, M.IDSISTEMA FROM USUARIOS U JOIN MEMBRESIAS M ON M.USUARIO = U.IDUSUARIO WHERE U.EMAIL = 'duenio@nueva.test'"))
                .containsEntry("ROL", 1).containsEntry("IDSISTEMA", 4);

        token = null;
        Respuesta login = post("/usuario/loguear", """
                {"email": "duenio@nueva.test", "contrasenia": "Clave123"}""");
        assertThat(login.estado()).isEqualTo(200);
    }

    @Test
    void emailRepetidoNoCreaNada() {
        assertThatThrownBy(() -> altaAgencia.crear("OTRA", "duenio@agencia1.test", "Clave123"))
                .isInstanceOf(ConflictoException.class);
        assertThat(contar("SELECT COUNT(*) FROM SISTEMA")).isEqualTo(3);
    }

    @Test
    void datosInvalidos() {
        assertThatThrownBy(() -> altaAgencia.crear(" ", "x@nueva.test", "Clave123"))
                .isInstanceOf(DatoInvalidoException.class);
        assertThatThrownBy(() -> altaAgencia.crear("OTRA", "x@nueva.test", "corta"))
                .isInstanceOf(DatoInvalidoException.class);
        assertThat(contar("SELECT COUNT(*) FROM SISTEMA")).isEqualTo(3);
    }
}
