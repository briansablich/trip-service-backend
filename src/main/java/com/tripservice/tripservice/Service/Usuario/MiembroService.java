package com.tripservice.tripservice.Service.Usuario;

import com.tripservice.tripservice.Dto.CambioDeEstadoDto;
import com.tripservice.tripservice.Dto.CambioDeRolDto;
import com.tripservice.tripservice.Dto.MiembroDto;
import com.tripservice.tripservice.Entity.Membresia;
import com.tripservice.tripservice.Exception.DatoInvalidoException;
import com.tripservice.tripservice.Exception.ResourceNotFoundException;
import com.tripservice.tripservice.Repository.MembresiaRepository;
import com.tripservice.tripservice.Repository.RolRepository;
import com.tripservice.tripservice.Repository.SesionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Membresías de la agencia del dueño. {@link Membresia} no se filtra por agencia, así que
 * cada búsqueda usa la agencia del token (D28).
 */
@Slf4j
@Service
class MiembroService implements IMiembroService {

    private static final Set<String> ROLES_ASIGNABLES = Set.of("ADMIN", "CHOFER");

    private final MembresiaRepository membresias;
    private final RolRepository roles;
    private final SesionRepository sesiones;

    MiembroService(MembresiaRepository membresias, RolRepository roles, SesionRepository sesiones) {
        this.membresias = membresias;
        this.roles = roles;
        this.sesiones = sesiones;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MiembroDto> listar(Short idSistema) {
        return membresias.findDeLaAgencia(idSistema).stream().map(MiembroService::dto).toList();
    }

    @Override
    @Transactional
    public MiembroDto cambiarRol(Integer idMembresia, CambioDeRolDto cambio, Short idSistema) {
        Membresia membresia = buscar(idMembresia, idSistema);
        String rol = cambio == null || cambio.rol() == null ? null : cambio.rol().trim().toUpperCase(Locale.ROOT);
        if (!ROLES_ASIGNABLES.contains(rol)) {
            throw new DatoInvalidoException("El rol tiene que ser ADMIN o CHOFER.");
        }
        if (esDuenio(membresia)) {
            throw new DatoInvalidoException("El rol del dueño no se cambia.");
        }
        if ("CHOFER".equals(rol) && membresia.getChofer() == null) {
            throw new DatoInvalidoException(
                    "El miembro no tiene ficha de chofer: para quitarle el rol de admin, darlo de baja.");
        }
        membresia.setRol(roles.findByNombre(rol)
                .orElseThrow(() -> new IllegalStateException("Falta el rol " + rol + " en la tabla ROL")));
        log.info("Membresía {} de la agencia {} pasa a {}", idMembresia, idSistema, rol);
        return dto(membresia);
    }

    @Override
    @Transactional
    public MiembroDto cambiarEstado(Integer idMembresia, CambioDeEstadoDto cambio, Short idSistema) {
        Membresia membresia = buscar(idMembresia, idSistema);
        if (cambio == null || cambio.activa() == null) {
            throw new DatoInvalidoException("Falta indicar si la membresía queda activa.");
        }
        if (esDuenio(membresia)) {
            throw new DatoInvalidoException("El dueño no se da de baja.");
        }
        membresia.setActiva(cambio.activa());
        if (!cambio.activa()) {
            int cerradas = sesiones.anularDeLaMembresia(membresia.getId(), Instant.now().truncatedTo(ChronoUnit.SECONDS));
            log.info("Membresía {} de la agencia {} dada de baja; se cerraron {} sesiones",
                    idMembresia, idSistema, cerradas);
        }
        return dto(membresia);
    }

    private Membresia buscar(Integer idMembresia, Short idSistema) {
        return membresias.findByIdAndAgencia_Id(idMembresia, idSistema)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el miembro con el id: " + idMembresia));
    }

    private static boolean esDuenio(Membresia membresia) {
        return "OWNER".equals(membresia.getRol().getNombre());
    }

    private static MiembroDto dto(Membresia m) {
        return new MiembroDto(m.getId(), m.getUsuario().getEmail(), m.getRol().getNombre(),
                m.getChofer() == null ? null : m.getChofer().getId(), m.getActiva());
    }
}
