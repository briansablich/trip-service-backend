package com.tripservice.tripservice;

import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;

/**
 * Las mismas consultas de {@link ConsultasGetTests}, con los datos de la agencia 2
 * cargados además (datos/agencia2.sql). El dueño de la agencia 1 tiene que recibir
 * exactamente las mismas respuestas de referencia: nada de la otra agencia aparece
 * (D1, Fase 2, paso 3). Las referencias se regeneran solo desde ConsultasGetTests.
 */
@Sql(scripts = {
        "classpath:datos/limpiar.sql",
        "file:db/04-datos-prueba.sql",
        "classpath:datos/agencia2.sql",
        "classpath:datos/restaurar-hora.sql"
}, config = @SqlConfig(encoding = "UTF-8"))
class ConsultasGetConOtraAgenciaTests extends ConsultasGetTests {
}
