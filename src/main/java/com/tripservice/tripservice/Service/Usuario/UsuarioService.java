package com.tripservice.tripservice.Service.Usuario;

import com.tripservice.tripservice.Config.Horario;
import com.tripservice.tripservice.Config.PropiedadesJwt;
import com.tripservice.tripservice.Config.UsuarioAutenticado;
import com.tripservice.tripservice.Dto.AgenciaDeLaCuentaDto;
import com.tripservice.tripservice.Dto.CambioDeAgenciaDto;
import com.tripservice.tripservice.Dto.LoginDto;
import com.tripservice.tripservice.Dto.RegistroUsuarioDto;
import com.tripservice.tripservice.Dto.RenovacionDto;
import com.tripservice.tripservice.Dto.TokensDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Membresia;
import com.tripservice.tripservice.Entity.Sesion;
import com.tripservice.tripservice.Entity.Usuario;
import com.tripservice.tripservice.Exception.ConflictoException;
import com.tripservice.tripservice.Exception.DatoInvalidoException;
import com.tripservice.tripservice.Exception.NoAutenticadoException;
import com.tripservice.tripservice.Repository.ChoferRepository;
import com.tripservice.tripservice.Repository.MembresiaRepository;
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
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class UsuarioService implements IUsuarioService {

    private static final String CREDENCIALES_INVALIDAS = "Email o contraseña incorrectos.";
    private static final String SESION_INVALIDA = "La sesión no es válida o venció. Hay que volver a iniciar sesión.";
    private static final String SIN_AGENCIAS = "La cuenta no tiene acceso a ninguna agencia.";
    private static final Set<String> ROLES_QUE_CREA_EL_DUENIO = Set.of("ADMIN", "CHOFER");

    private final UsuarioRepository usuarioRepository;
    private final MembresiaRepository membresiaRepository;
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

    public UsuarioService(UsuarioRepository usuarioRepository, MembresiaRepository membresiaRepository,
                          SesionRepository sesionRepository,
                          RolRepository rolRepository, SistemaRepository sistemaRepository,
                          ChoferRepository choferRepository, PasswordEncoder passwordEncoder,
                          TokenService tokenService, PropiedadesJwt propiedadesJwt) {
        this.usuarioRepository = usuarioRepository;
        this.membresiaRepository = membresiaRepository;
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
        if (usuario.isEmpty() || !coincide || !usuario.get().getActivo()) {
            log.debug("Login rechazado");
            throw new NoAutenticadoException(CREDENCIALES_INVALIDAS);
        }
        List<Membresia> activas = membresiaRepository.findActivasDeLaCuenta(usuario.get().getId());
        if (activas.isEmpty()) {
            throw new NoAutenticadoException(SIN_AGENCIAS);
        }
        Membresia elegida = login.agencia() == null ? activas.getFirst()
                : activas.stream().filter(m -> m.getAgencia().getId().equals(login.agencia())).findFirst()
                        .orElseThrow(() -> new NoAutenticadoException(sinAcceso(login.agencia())));
        return emitir(elegida, activas, ahora().plus(duracionSesion));
    }

    /**
     * Rota el token de renovación: anula el usado y emite otro con el mismo vencimiento.
     * El rol y la ficha se vuelven a leer de la membresía, así un cambio de rol se aplica
     * acá (D28). Si la membresía o la cuenta se dieron de baja, la sesión termina.
     */
    @Override
    @Transactional(noRollbackFor = NoAutenticadoException.class)
    public TokensDto renovar(RenovacionDto renovacion) {
        Sesion sesion = sesionVigente(renovacion == null ? null : renovacion.tokenRenovacion());
        Membresia membresia = sesion.getMembresia();
        if (!membresia.getActiva() || !membresia.getUsuario().getActivo()) {
            sesion.setAnulacion(ahora());
            throw new NoAutenticadoException(SESION_INVALIDA);
        }
        sesion.setAnulacion(ahora());
        return emitir(membresia, membresiaRepository.findActivasDeLaCuenta(membresia.getUsuario().getId()),
                sesion.getVencimiento());
    }

    /**
     * Pasa la sesión a otra agencia de la misma cuenta: anula el token de renovación usado y
     * emite tokens nuevos para esa agencia, con el mismo vencimiento de sesión (D28).
     */
    @Override
    @Transactional(noRollbackFor = NoAutenticadoException.class)
    public TokensDto cambiarAgencia(CambioDeAgenciaDto cambio, UsuarioAutenticado usuario) {
        if (cambio == null || cambio.agencia() == null) {
            throw new DatoInvalidoException("Falta la agencia.");
        }
        Sesion sesion = sesionVigente(cambio.tokenRenovacion());
        if (!sesion.getUsuario().getId().equals(usuario.idUsuario())) {
            throw new NoAutenticadoException(SESION_INVALIDA);
        }
        List<Membresia> activas = membresiaRepository.findActivasDeLaCuenta(usuario.idUsuario());
        Membresia destino = activas.stream()
                .filter(m -> m.getAgencia().getId().equals(cambio.agencia()))
                .findFirst()
                .orElseThrow(() -> new DatoInvalidoException(sinAcceso(cambio.agencia())));
        sesion.setAnulacion(ahora());
        return emitir(destino, activas, sesion.getVencimiento());
    }

    @Override
    @Transactional
    public void salir(RenovacionDto renovacion, UsuarioAutenticado usuario) {
        buscarSesion(renovacion == null ? null : renovacion.tokenRenovacion())
                .filter(s -> !s.estaAnulada() && s.getUsuario().getId().equals(usuario.idUsuario()))
                .ifPresent(s -> s.setAnulacion(ahora()));
    }

    /**
     * El dueño crea un usuario ADMIN o CHOFER de su agencia: una cuenta nueva con su
     * membresía. Si el email ya tiene cuenta (de esta u otra agencia), 409: vincular una
     * cuenta existente espera a la verificación de email (D14, D28).
     */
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
                    .filter(c -> c.getAgencia().equals(duenio.idSistema()))
                    .orElseThrow(() -> new DatoInvalidoException(
                            "No existe el chofer " + registro.idChofer() + " en esta agencia."));
            if (membresiaRepository.existsByChofer_Id(chofer.getId())) {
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
        usuarioRepository.save(usuario);

        Membresia membresia = new Membresia();
        membresia.setUsuario(usuario);
        membresia.setAgencia(sistemaRepository.getReferenceById(duenio.idSistema()));
        membresia.setRol(rolRepository.findByNombre(rol)
                .orElseThrow(() -> new IllegalStateException("Falta el rol " + rol + " en la tabla ROL")));
        membresia.setChofer(chofer);
        membresia.setCreacion(ahora());
        membresiaRepository.save(membresia);
        log.info("Usuario {} creado con rol {} en la agencia {}", usuario.getId(), rol, duenio.idSistema());
    }

    private TokensDto emitir(Membresia membresia, List<Membresia> activas, Instant venceSesion) {
        String tokenRenovacion = tokenAleatorio();
        Sesion sesion = new Sesion();
        sesion.setUsuario(membresia.getUsuario());
        sesion.setMembresia(membresia);
        sesion.setHashToken(sha256(tokenRenovacion));
        sesion.setCreacion(ahora());
        sesion.setVencimiento(venceSesion);
        sesionRepository.save(sesion);

        TokenService.TokenDeAcceso acceso = tokenService.crear(new UsuarioAutenticado(
                membresia.getUsuario().getId(), membresia.getAgencia().getId(), membresia.getRol().getNombre(),
                membresia.getChofer() == null ? null : membresia.getChofer().getId()));
        List<AgenciaDeLaCuentaDto> agencias = activas.stream()
                .map(m -> new AgenciaDeLaCuentaDto(m.getAgencia().getId(), m.getAgencia().getNombre(),
                        m.getRol().getNombre()))
                .toList();
        return new TokensDto(acceso.token(), Horario.enArgentina(acceso.vence()), tokenRenovacion,
                Horario.enArgentina(venceSesion),
                membresia.getAgencia().getId(), agencias);
    }

    /**
     * La sesión del token de renovación, si se puede usar. Si llega uno ya anulado, alguien
     * lo pudo haber copiado: se cierran todas las sesiones de la cuenta. Esa anulación se
     * guarda aunque el pedido responda 401. No pasa si la membresía está dada de baja: la
     * baja anuló el token y no sirve para entrar, así que no cierra las de otras agencias.
     */
    private Sesion sesionVigente(String tokenRenovacion) {
        Sesion sesion = buscarSesion(tokenRenovacion)
                .orElseThrow(() -> new NoAutenticadoException(SESION_INVALIDA));
        Instant ahora = ahora();
        if (sesion.estaAnulada() && !sesion.getMembresia().getActiva()) {
            throw new NoAutenticadoException(SESION_INVALIDA);
        }
        if (sesion.estaAnulada()) {
            int cerradas = sesionRepository.anularTodas(sesion.getUsuario().getId(), ahora);
            log.warn("Se usó un token de renovación ya anulado del usuario {}; se cerraron {} sesiones",
                    sesion.getUsuario().getId(), cerradas);
            throw new NoAutenticadoException(SESION_INVALIDA);
        }
        if (!sesion.getVencimiento().isAfter(ahora)) {
            throw new NoAutenticadoException(SESION_INVALIDA);
        }
        return sesion;
    }

    private static String sinAcceso(Short agencia) {
        return "No tiene acceso a la agencia " + agencia + ".";
    }

    private Optional<Sesion> buscarSesion(String tokenRenovacion) {
        if (tokenRenovacion == null || tokenRenovacion.isBlank()) {
            return Optional.empty();
        }
        return sesionRepository.findByHashToken(sha256(tokenRenovacion.trim()));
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
