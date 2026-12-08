package com.tripservice.tripservice.Service.Comun;

import com.tripservice.tripservice.Entity.Domicilio;
import com.tripservice.tripservice.Entity.Persona;
import com.tripservice.tripservice.Entity.Provincia;
import com.tripservice.tripservice.Repository.DomicilioRepository;
import com.tripservice.tripservice.Repository.PersonaRepository;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Persona y domicilio de una ficha de chofer, cliente o empresa (A3).
 * <ul>
 *   <li>Persona, al crear: se reusa solo si ya es chofer o cliente de la misma agencia con
 *       ese DNI. Sin DNI se crea una nueva.</li>
 *   <li>Persona, al editar: se actualiza la persona de la ficha.</li>
 *   <li>Domicilio: nunca se modifica uno guardado. Al crear se guarda uno nuevo; al editar
 *       se deja el actual si no cambió y, si cambió, se guarda uno nuevo. Así una ficha no
 *       cambia la dirección de otra ni la de un viaje ya hecho.</li>
 * </ul>
 */
@Component
public class DatosDeFicha {

    private final PersonaRepository personas;
    private final DomicilioRepository domicilios;

    public DatosDeFicha(PersonaRepository personas, DomicilioRepository domicilios) {
        this.personas = personas;
        this.domicilios = domicilios;
    }

    public Persona personaParaAlta(Persona recibida) {
        if (recibida == null) return null;
        String dni = recibida.getDni();
        if (dni != null && !dni.isBlank()) {
            var existentes = personas.findDeLaAgenciaPorDni(dni);
            if (!existentes.isEmpty()) return existentes.getFirst();
        }
        recibida.setId(null);
        return personas.save(recibida);
    }

    /** {@code idActual} es el id de la persona guardada de la ficha que se edita. */
    public Persona personaParaEdicion(Integer idActual, Persona recibida) {
        Persona actual = idActual == null ? null : personas.findById(idActual).orElse(null);
        if (recibida == null) return actual;
        if (actual == null) return personaParaAlta(recibida);
        actual.setNombres(recibida.getNombres());
        actual.setApellidos(recibida.getApellidos());
        actual.setDni(recibida.getDni());
        return personas.save(actual);
    }

    /** {@code idActual} es el id del domicilio guardado de la ficha, o {@code null} si es un alta. */
    public Domicilio domicilioPara(Long idActual, Domicilio recibido) {
        if (recibido == null) return null;
        Domicilio actual = idActual == null ? null : domicilios.findById(idActual).orElse(null);
        if (actual != null && mismaDireccion(actual, recibido)) return actual;
        recibido.setId(null);
        return domicilios.save(recibido);
    }

    private static boolean mismaDireccion(Domicilio a, Domicilio b) {
        return Objects.equals(a.getDireccion(), b.getDireccion())
                && Objects.equals(a.getLocalidad(), b.getLocalidad())
                && Objects.equals(idProvincia(a.getProvincia()), idProvincia(b.getProvincia()))
                && Objects.equals(a.getUbicacion(), b.getUbicacion())
                && Objects.equals(a.getObservaciones(), b.getObservaciones());
    }

    private static Object idProvincia(Provincia provincia) {
        return provincia == null ? null : provincia.getId();
    }
}
