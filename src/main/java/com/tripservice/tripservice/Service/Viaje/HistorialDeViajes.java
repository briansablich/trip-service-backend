package com.tripservice.tripservice.Service.Viaje;

import com.tripservice.tripservice.Config.Horario;
import com.tripservice.tripservice.Config.Permisos;
import com.tripservice.tripservice.Dto.CambioDeViajeDto;
import com.tripservice.tripservice.Dto.ViajeDto;
import com.tripservice.tripservice.Entity.CambioDeViaje;
import com.tripservice.tripservice.Entity.Viaje;
import com.tripservice.tripservice.Mapper.CambioDeViajeMapper;
import com.tripservice.tripservice.Repository.CambioDeViajeRepository;
import com.tripservice.tripservice.Repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Historial de cambios de los viajes (D40): lo guarda al crear y editar, y lo consulta. */
@Component
class HistorialDeViajes {

    private static final int LARGO = 500;

    /** Datos de un tramo que el chofer solo ve en los suyos y si no cobra la agencia (D34, D37). */
    private static final Pattern PLATA_DE_TRAMO = Pattern.compile("tramo (\\d+): (importe|comision|pagado)");

    private final CambioDeViajeRepository cambios;
    private final CambioDeViajeMapper mapper;
    private final UsuarioRepository usuarios;
    private final Permisos permisos;

    HistorialDeViajes(CambioDeViajeRepository cambios, CambioDeViajeMapper mapper, UsuarioRepository usuarios,
                      Permisos permisos) {
        this.cambios = cambios;
        this.mapper = mapper;
        this.usuarios = usuarios;
        this.permisos = permisos;
    }

    /**
     * Guarda el alta ({@code antes} nulo) o una fila por cada dato que cambió. Los dos DTO
     * salen del mapper, así se comparan igual.
     */
    void registrar(Viaje viaje, ViajeDto antes, ViajeDto despues) {
        LocalDateTime ahora = LocalDateTime.now(Horario.ZONA);
        List<CambioDeViaje> nuevos = new ArrayList<>();
        if (antes == null) {
            nuevos.add(cambio(viaje, ahora, "alta", null, null));
        } else {
            Map<String, String> a = ReglasDeEdicion.detalle(antes);
            Map<String, String> d = ReglasDeEdicion.detalle(despues);
            Set<String> campos = new LinkedHashSet<>(a.keySet());
            campos.addAll(d.keySet());
            for (String campo : campos) {
                if (!Objects.equals(a.get(campo), d.get(campo))) {
                    nuevos.add(cambio(viaje, ahora, campo, a.get(campo), d.get(campo)));
                }
            }
        }
        cambios.saveAll(nuevos);
    }

    /**
     * Los cambios del viaje, del más nuevo al más viejo. El chofer ve solo los de lo que ve
     * en el viaje: no el importe ni la comisión del viaje, ni la plata de los tramos de otros
     * ni la de los suyos si cobra la agencia (D34, D37).
     */
    Page<CambioDeViajeDto> consultar(Viaje viaje, Pageable pageable) {
        List<String> campos = cambios.camposDelViaje(viaje.getId());
        if (permisos.esChofer()) {
            campos = campos.stream().filter(c -> visibleParaElChofer(c, viaje)).toList();
        }
        if (campos.isEmpty()) return Page.empty(pageable);
        return cambios.findByViajeYCampos(viaje.getId(), campos, pageable).map(mapper::toDto);
    }

    private boolean visibleParaElChofer(String campo, Viaje viaje) {
        if (campo.equals("importe") || campo.equals("comision")) return false;
        Matcher plata = PLATA_DE_TRAMO.matcher(campo);
        if (!plata.matches()) return true;
        Viaje.Parte cobra = viaje.getCobrador() != null ? viaje.getCobrador() : viaje.getEmisorFactura();
        if (cobra == Viaje.Parte.AGENCIA) return false;
        short orden = Short.parseShort(plata.group(1));
        Integer ficha = permisos.fichaDelChofer();
        return viaje.getTramos().stream().anyMatch(t -> t.getId().getOrden() == orden
                && t.getChofer() != null && t.getChofer().getId().equals(ficha));
    }

    private CambioDeViaje cambio(Viaje viaje, LocalDateTime fecha, String campo, String antes, String despues) {
        CambioDeViaje cambio = new CambioDeViaje();
        cambio.setViaje(viaje);
        cambio.setFecha(fecha);
        cambio.setAutor(usuarios.getReferenceById(permisos.idUsuario()));
        cambio.setCampo(campo);
        cambio.setAntes(recortar(antes));
        cambio.setDespues(recortar(despues));
        return cambio;
    }

    private static String recortar(String texto) {
        return texto == null || texto.length() <= LARGO ? texto : texto.substring(0, LARGO);
    }
}
