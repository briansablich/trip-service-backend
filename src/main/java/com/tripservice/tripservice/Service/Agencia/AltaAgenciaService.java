package com.tripservice.tripservice.Service.Agencia;

import com.tripservice.tripservice.Entity.Membresia;
import com.tripservice.tripservice.Entity.Sistema;
import com.tripservice.tripservice.Entity.Usuario;
import com.tripservice.tripservice.Exception.ConflictoException;
import com.tripservice.tripservice.Exception.DatoInvalidoException;
import com.tripservice.tripservice.Repository.MembresiaRepository;
import com.tripservice.tripservice.Repository.RolRepository;
import com.tripservice.tripservice.Repository.SistemaRepository;
import com.tripservice.tripservice.Repository.UsuarioRepository;
import com.tripservice.tripservice.Service.Usuario.ReglasDeUsuario;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** Crea una agencia con su dueño (D23). No se expone en la API: lo usa AltaAgenciaRunner. */
@Service
public class AltaAgenciaService {

    private static final int LARGO_MAXIMO_NOMBRE = 50;

    private final SistemaRepository sistemaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MembresiaRepository membresiaRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public AltaAgenciaService(SistemaRepository sistemaRepository, UsuarioRepository usuarioRepository,
                              MembresiaRepository membresiaRepository,
                              RolRepository rolRepository, PasswordEncoder passwordEncoder) {
        this.sistemaRepository = sistemaRepository;
        this.usuarioRepository = usuarioRepository;
        this.membresiaRepository = membresiaRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** @return el id de la agencia nueva */
    @Transactional
    public Short crear(String nombreAgencia, String emailDuenio, String contraseniaDuenio) {
        if (nombreAgencia == null || nombreAgencia.isBlank() || nombreAgencia.trim().length() > LARGO_MAXIMO_NOMBRE) {
            throw new DatoInvalidoException("El nombre de la agencia es obligatorio y tiene hasta "
                    + LARGO_MAXIMO_NOMBRE + " caracteres.");
        }
        String email = ReglasDeUsuario.validarEmail(emailDuenio);
        ReglasDeUsuario.validarContrasenia(contraseniaDuenio);
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictoException("Ya existe un usuario con ese email.");
        }

        Sistema agencia = new Sistema();
        agencia.setNombre(nombreAgencia.trim());
        agencia.setEstado(true);
        sistemaRepository.save(agencia);

        Usuario duenio = new Usuario();
        duenio.setEmail(email);
        duenio.setContrasenia(passwordEncoder.encode(contraseniaDuenio));
        usuarioRepository.save(duenio);

        Membresia membresia = new Membresia();
        membresia.setUsuario(duenio);
        membresia.setAgencia(agencia);
        membresia.setRol(rolRepository.findByNombre("OWNER")
                .orElseThrow(() -> new IllegalStateException("Falta el rol OWNER en la tabla ROL")));
        membresia.setCreacion(Instant.now().truncatedTo(ChronoUnit.SECONDS));
        membresiaRepository.save(membresia);
        return agencia.getId();
    }
}
