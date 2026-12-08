package com.tripservice.tripservice.Service.Comun;

import com.tripservice.tripservice.Exception.DatoInvalidoException;
import com.tripservice.tripservice.Exception.ResourceNotFoundException;
import com.tripservice.tripservice.Repository.ChoferRepository;
import com.tripservice.tripservice.Repository.ClienteRepository;
import com.tripservice.tripservice.Repository.DomicilioRepository;
import com.tripservice.tripservice.Repository.EmpresaRepository;
import com.tripservice.tripservice.Repository.RendicionesxchoferRepository;
import com.tripservice.tripservice.Repository.VehiculoRepository;
import com.tripservice.tripservice.Repository.ViajeRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Component;

/**
 * Lo que el filtro de agencia de Hibernate no cubre solo (D1, A5):
 * <ul>
 *   <li>Editar un registro de otra agencia: Hibernate no lo encuentra y fallaría con 500;
 *       acá responde 404.</li>
 *   <li>Referencias del cuerpo (el chofer de un viaje, la empresa de un cliente): Hibernate
 *       guarda la clave foránea sin mirar la agencia; acá responde 400 si no es de la agencia.</li>
 * </ul>
 * Los {@code existsById} de los repositorios ya vienen filtrados por la agencia del usuario.
 */
@Component
public class VerificadorDeAgencia {

    private final ChoferRepository choferes;
    private final ClienteRepository clientes;
    private final EmpresaRepository empresas;
    private final VehiculoRepository vehiculos;
    private final DomicilioRepository domicilios;
    private final ViajeRepository viajes;
    private final RendicionesxchoferRepository rendiciones;

    public VerificadorDeAgencia(ChoferRepository choferes, ClienteRepository clientes, EmpresaRepository empresas,
                                VehiculoRepository vehiculos, DomicilioRepository domicilios, ViajeRepository viajes,
                                RendicionesxchoferRepository rendiciones) {
        this.choferes = choferes;
        this.clientes = clientes;
        this.empresas = empresas;
        this.vehiculos = vehiculos;
        this.domicilios = domicilios;
        this.viajes = viajes;
        this.rendiciones = rendiciones;
    }

    // Edición: el id del cuerpo tiene que existir en la agencia (404 si no).

    public void choferAEditar(Integer id) {
        aEditar(choferes, id, "el chofer");
    }

    public void clienteAEditar(Integer id) {
        aEditar(clientes, id, "el cliente");
    }

    public void empresaAEditar(Integer id) {
        aEditar(empresas, id, "la empresa");
    }

    public void vehiculoAEditar(Integer id) {
        aEditar(vehiculos, id, "el vehículo");
    }

    public void viajeAEditar(Long id) {
        aEditar(viajes, id, "el viaje");
    }

    public void rendicionAEditar(Long id) {
        aEditar(rendiciones, id, "la rendición");
    }

    // Referencias: lo que el cuerpo nombra por id tiene que ser de la agencia (400 si no).

    public void chofer(Integer id) {
        referencia(choferes, id, "el chofer");
    }

    public void cliente(Integer id) {
        referencia(clientes, id, "el cliente");
    }

    public void empresa(Integer id) {
        referencia(empresas, id, "la empresa");
    }

    public void vehiculo(Integer id) {
        referencia(vehiculos, id, "el vehículo");
    }

    public void domicilio(Long id) {
        referencia(domicilios, id, "el domicilio");
    }

    public void viaje(Long id) {
        referencia(viajes, id, "el viaje");
    }

    private static <I> void aEditar(CrudRepository<?, I> repositorio, I id, String nombre) {
        if (id != null && !repositorio.existsById(id)) {
            throw new ResourceNotFoundException("No existe " + nombre + " con el id: " + id);
        }
    }

    private static <I> void referencia(CrudRepository<?, I> repositorio, I id, String nombre) {
        if (id != null && !repositorio.existsById(id)) {
            throw new DatoInvalidoException("No existe " + nombre + " " + id + " en esta agencia.");
        }
    }
}
