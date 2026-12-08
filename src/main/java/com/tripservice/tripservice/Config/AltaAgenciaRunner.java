package com.tripservice.tripservice.Config;

import com.tripservice.tripservice.Service.Agencia.AltaAgenciaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Alta de una agencia y su dueño (D23). Solo corre con el perfil {@code alta-agencia}:
 * toma los datos de ALTA_AGENCIA_NOMBRE, ALTA_EMAIL y ALTA_CONTRASENIA, los crea y
 * termina la aplicación. Guía: docs/alta-agencia.md.
 */
@Slf4j
@Component
@Profile("alta-agencia")
public class AltaAgenciaRunner implements ApplicationRunner {

    private final AltaAgenciaService altaAgencia;
    private final ConfigurableApplicationContext contexto;
    private final String nombre;
    private final String email;
    private final String contrasenia;

    public AltaAgenciaRunner(AltaAgenciaService altaAgencia, ConfigurableApplicationContext contexto,
                             @Value("${alta.agencia.nombre:}") String nombre,
                             @Value("${alta.email:}") String email,
                             @Value("${alta.contrasenia:}") String contrasenia) {
        this.altaAgencia = altaAgencia;
        this.contexto = contexto;
        this.nombre = nombre;
        this.email = email;
        this.contrasenia = contrasenia;
    }

    @Override
    public void run(ApplicationArguments argumentos) {
        Short idAgencia = altaAgencia.crear(nombre, email, contrasenia);
        log.info("Agencia creada con id {}, con su dueño.", idAgencia);
        System.exit(SpringApplication.exit(contexto, () -> 0));
    }
}
