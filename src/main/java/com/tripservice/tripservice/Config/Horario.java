package com.tripservice.tripservice.Config;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.TimeZone;

/**
 * Todo en horario de Argentina (D31): la aplicación, la conexión a MySQL (ver
 * {@code application.properties}) y las fechas de las respuestas.
 */
public final class Horario {

    public static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");

    private Horario() {
    }

    /** Fija el huso de la aplicación. Se llama al arrancar, antes que Spring. */
    public static void fijar() {
        TimeZone.setDefault(TimeZone.getTimeZone(ZONA));
    }

    public static OffsetDateTime enArgentina(Instant instante) {
        return instante == null ? null : instante.atZone(ZONA).toOffsetDateTime();
    }
}
