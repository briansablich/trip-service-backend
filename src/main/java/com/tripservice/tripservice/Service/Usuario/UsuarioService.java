package com.tripservice.tripservice.Service.Usuario;

import com.tripservice.tripservice.Config.PropiedadesJwt;
import com.tripservice.tripservice.Config.UsuarioAutenticado;
import com.tripservice.tripservice.Dto.LoginDto;
import com.tripservice.tripservice.Dto.RegistroUsuarioDto;
import com.tripservice.tripservice.Dto.RenovacionDto;
import com.tripservice.tripservice.Dto.TokensDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Sesion;
import com.tripservice.tripservice.Entity.Usuario;
import com.tripservice.tripservice.Exception.ConflictoException;
import com.tripservice.tripservice.Exception.DatoInvalidoException;
import com.tripservice.tripservice.Exception.NoAutenticadoException;
import com.tripservice.tripservice.Repository.ChoferRepository;
import com.tripservice.tripservice.Repository.RolRepository;
import com.tripservice.tripservice.Repository.SesionRepository;
import com.tripservice.tripservice.Repository.SistemaRepository;
import com.tripservice.tripservice.Repository.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class UsuarioService implements IUsuarioService {

    private static final String CREDENCIALES_INVALIDAS = "Email o contraseña incorrectos.";
    private static final String SESION_INVALIDA = "La sesión no es válida o venció. Hay que volver a iniciar sesión.";
    private static final Set<String> ROLES_QUE_CREA_EL_DUENIO = Set.of("ADMIN", "CHOFER");

    private final UsuarioRepository usuarioRepository;
    private final SesionRepository sesionRepository;
    private final RolRepository rolRepository;
    private final SistemaRepository sistemaRepository;
    private final ChoferRepository choferRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final Duration duracionSesion;
    private final SecureRandom azar = new SecureRandom();
    /** Para comparar cuando el email no existe y tardar lo mismo que con una clave incorrecta. */
    private final String hashFicticio;

    public UsuarioService(UsuarioRepository usuarioRepository, SesionRepository sesionRepository,
                          RolRepository rolRepository, SistemaRepository sistemaRepository,
                          ChoferRepository choferRepository, PasswordEncoder passwordEncoder,
                          TokenService tokenService, PropiedadesJwt propiedadesJwt) {
        this.usuarioRepository = usuarioRepository;
        this.sesionRepository = sesionRepository;
        this.rolRepository = rolRepository;
        this.sistemaRepository = sistemaRepository;
        this.choferRepository = choferRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.duracionSesion = propiedadesJwt.duracionSesion();
        this.hashFicticio = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Override
    @Transactional
    public TokensDto loguear(LoginDto login) {
        String email = login == null ? null : ReglasDeUsuario.normalizarEmail(login.email());
        String contrasenia = login == null || login.contrasenia() == null ? "" : login.contrasenia();
        if (ReglasDeUsuario.esDemasiadoLarga(contrasenia)) {
            throw new NoAutenticadoException(CREDENCIALES_INVALIDAS);
        }
        Optional<Usuario> usuario = email == null ? Optional.empty() : usuarioRepository.findByEmail(email);
        boolean coincide = passwordEncoder.matches(contrasenia,
                usuario.map(Usuario::getContrasenia).orElse(hashFicticio));
        if (usuario.isEmpty() || !coincide) {
            log.debug("Login rechazado");
            throw new NoAutenticadoException(CREDENCIALES_INVALIDAS);
        }
        return emitir(usuario.get(), ahora().plus(duracionSesion));
    }

    /**
     * Rota el token de renovación: anula el usado y emite otro con el mismo vencimiento.
     * Si llega uno ya anulado, alguien lo pudo haber copiado: se cierran todas las
     * sesiones del usuario. Esa anulación se guarda aunque el pedido responda 401.
     */
    @Override
    @Transactional(noRollbackFor = NoAutenticadoException.class)
    public TokensDto renovar(RenovacionDto renovacion) {
        Sesion sesion = buscarSesion(renovacion)
                .orElseThrow(() -> new NoAutenticadoException(SESION_INVALIDA));
        Instant ahora = ahora();
        if (sesion.estaAnulada()) {
            int cerradas = sesionRepository.anularTodas(sesion.getUsuario().getId(), ahora);
            log.warn("Se usó un token de renovación ya anulado del usuario {}; se cerraron {} sesiones",
                    sesion.getUsuario().getId(), cerradas);
            throw new NoAutenticadoException(SESION_INVALIDA);
        }
        if (!sesion.getVencimiento().isAfter(ahora)) {
            throw new NoAutenticadoException(SESION_INVALIDA);
        }
        sesion.setAnulacion(ahora);
        return emitir(sesion.getUsuario(), sesion.getVencimiento());
    }

    @Override
    @Transactional
    public void salir(RenovacionDto renovacion, UsuarioAutenticado usuario) {
        buscarSesion(renovacion)
                .filter(s -> !s.estaAnulada() && s.getUsuario().getId().equals(usuario.idUsuario()))
                .ifPresent(s -> s.setAnulacion(ahora()));
    }

    @Override
    @Transactional
    public void registrarUsuario(RegistroUsuarioDto registro, UsuarioAutenticado duenio) {
        if (registro == null) {
            throw new DatoInvalidoException("Faltan los datos del usuario.");
        }
        String email = ReglasDeUsuario.validarEmail(registro.email());
        ReglasDeUsuario.validarContrasenia(registro.contrasenia());
        String rol = registro.rol() == null ? null : registro.rol().trim().toUpperCase(Locale.ROOT);
        if ("OWNER".equals(rol)) {
            throw new DatoInvalidoException("Cada agencia tiene un solo dueño: solo se crean usuarios ADMIN o CHOFER.");
        }
        if (!ROLES_QUE_CREA_EL_DUENIO.contains(rol)) {
            throw new DatoInvalidoException("El rol tiene que ser ADMIN o CHOFER.");
        }
        Chofer chofer = null;
        if (registro.idChofer() != null) {
            chofer = choferRepository.findById(registro.idChofer())
                    .filter(c -> c.getIdsistema().getId().equals(duenio.idSistema()))
                    .orElseThrow(() -> new DatoInvalidoException(
                            "No existe el chofer " + registro.idChofer() + " en esta agencia."));
            if (usuarioRepository.existsByChofer_Id(chofer.getId())) {
                throw new ConflictoException("El chofer " + chofer.getId() + " ya tiene un usuario.");
            }
        } else if ("CHOFER".equals(rol)) {
            throw new DatoInvalidoException("Un usuario CHOFER necesita su ficha de chofer (idChofer).");
        }
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictoException("Ya existe un usuario con ese email.");
        }

        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setContrasenia(passwordEncoder.encode(registro.contrasenia()));
        usuario.setRol(rolRepository.findByNombre(rol)
                .orElseThrow(() -> new IllegalStateException("Falta el rol " + rol + " en la tabla ROL")));
        usuario.setChofer(chofer);
        usuario.setIdsistema(sistemaRepository.getReferenceById(duenio.idSistema()));
        usuarioRepository.save(usuario);
        log.info("Usuario {} creado con rol {} en la agencia {}", usuario.getId(), rol, duenio.idSistema());
    }

    private TokensDto emitir(Usuario usuario, Instant venceSesion) {
        String tokenRenovacion = tokenAleatorio();
        Sesion sesion = new Sesion();
        sesion.setUsuario(usuario);
        sesion.setHashToken(sha256(tokenRenovacion));
        sesion.setCreacion(ahora());
        sesion.setVencimiento(venceSesion);
        sesionRepository.save(sesion);

        TokenService.TokenDeAcceso acceso = tokenService.crear(new UsuarioAutenticado(
                usuario.getId(), usuario.getIdsistema().getId(), usuario.getRol().getNombre(),
                usuario.getChofer() == null ? null : usuario.getChofer().getId()));
        return new TokensDto(acceso.token(), acceso.vence(), tokenRenovacion, venceSesion);
    }

    private Optional<Sesion> buscarSesion(RenovacionDto renovacion) {
        if (renovacion == null || renovacion.tokenRenovacion() == null || renovacion.tokenRenovacion().isBlank()) {
            return Optional.empty();
        }
        return sesionRepository.findByHashToken(sha256(renovacion.tokenRenovacion().trim()));
    }

    /** La base guarda segundos: así lo que se devuelve coincide con lo guardado. */
    private static Instant ahora() {
        return Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    private String tokenAleatorio() {
        byte[] bytes = new byte[32];
        azar.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String sha256(String texto) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
