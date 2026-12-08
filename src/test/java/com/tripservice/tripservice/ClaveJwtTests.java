package com.tripservice.tripservice;

import com.tripservice.tripservice.Config.PropiedadesJwt;
import com.tripservice.tripservice.Service.Usuario.TokenService;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Sin una clave de firma válida la aplicación no arranca (D22). No necesita base. */
class ClaveJwtTests {

    private static TokenService conClave(String clave) {
        return new TokenService(new PropiedadesJwt(clave, Duration.ofMinutes(30), Duration.ofDays(90)));
    }

    @Test
    void sinClave() {
        assertThatThrownBy(() -> conClave(null)).hasMessageContaining("JWT_CLAVE");
        assertThatThrownBy(() -> conClave(" ")).hasMessageContaining("JWT_CLAVE");
    }

    @Test
    void claveQueNoEsBase64() {
        assertThatThrownBy(() -> conClave("esto no es base64!")).hasMessageContaining("Base64");
    }

    @Test
    void claveCorta() {
        // 16 bytes
        assertThatThrownBy(() -> conClave("MDEyMzQ1Njc4OWFiY2RlZg==")).hasMessageContaining("32 bytes");
    }
}
