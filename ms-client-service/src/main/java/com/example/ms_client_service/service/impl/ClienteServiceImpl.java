package com.example.ms_client_service.service.impl;

import com.example.ms_client_service.config.JwtTokenProvider;
import com.example.ms_client_service.dto.ClienteRequest;
import com.example.ms_client_service.dto.ClienteResponse;
import com.example.ms_client_service.dto.LoginRequest;
import com.example.ms_client_service.dto.LoginResponse;
import com.example.ms_client_service.entity.Cliente;
import com.example.ms_client_service.entity.SesionJwt;
import com.example.ms_client_service.exception.BusinessException;
import com.example.ms_client_service.exception.ResourceNotFoundException;
import com.example.ms_client_service.repository.ClienteRepository;
import com.example.ms_client_service.repository.SesionJwtRepository;
import com.example.ms_client_service.service.AuditoriaService;
import com.example.ms_client_service.service.ClienteService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementacion de {@link ClienteService}. Cada operacion que modifica datos deja rastro en
 * {@link AuditoriaService}, y la identificacion se valida como unica antes de guardar (alta,
 * update completo y patch).
 *
 * @author Henry Perez
 * @since 2026-07-05
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private static final String CLIENTE_IDENTIFICACION_DUPLICADA =
            "Lo sentimos, ya existe un cliente registrado con este numero de identificacion.";

    private static final String ENTIDAD_CLIENTE = "CLIENTE";

    private final ClienteRepository clienteRepository;
    private final SesionJwtRepository sesionJwtRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditoriaService auditoriaService;

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> findAll() {
        return clienteRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse findById(Long id) {
        return toResponse(getCliente(id));
    }

    /**
     * Da de alta al cliente; encripta la contrasenia y rechaza identificaciones ya
     * registradas antes de tocar la base de datos.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @Override
    @Transactional
    public ClienteResponse create(ClienteRequest request) {
        ensureIdentificacionDisponible(request.getIdentificacion(), null);
        Cliente cliente = new Cliente();
        mapRequest(cliente, request);
        cliente.setContrasenia(passwordEncoder.encode(request.getContrasenia()));
        cliente = clienteRepository.save(cliente);
        auditoriaService.registrar(ENTIDAD_CLIENTE, cliente.getIdPersona(), "CREAR", "Creado");
        return toResponse(cliente);
    }

    /**
     * Reemplaza todos los campos editables. La contrasenia solo se re-encripta si vino
     * informada; si el request la trae vacia o nula se conserva la actual.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @Override
    @Transactional
    public ClienteResponse update(Long id, ClienteRequest request) {
        ensureIdentificacionDisponible(request.getIdentificacion(), id);
        Cliente cliente = getCliente(id);
        mapRequest(cliente, request);
        if (request.getContrasenia() != null && !request.getContrasenia().isBlank()) {
            cliente.setContrasenia(passwordEncoder.encode(request.getContrasenia()));
        }
        cliente = clienteRepository.save(cliente);
        auditoriaService.registrar(ENTIDAD_CLIENTE, cliente.getIdPersona(), "ACTUALIZAR", "Actualizado");
        return toResponse(cliente);
    }

    /**
     * Version "PATCH" de update: cada campo del request se aplica solo si no es null, para
     * poder mandar un body parcial sin pisar el resto del cliente con nulls.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @Override
    @Transactional
    public ClienteResponse partialUpdate(Long id, ClienteRequest request) {
        Cliente cliente = getCliente(id);
        if (request.getNombre() != null) {
            cliente.setNombre(request.getNombre());
        }
        if (request.getGenero() != null) {
            cliente.setGenero(request.getGenero());
        }
        if (request.getEdad() != null) {
            cliente.setEdad(request.getEdad());
        }
        if (request.getIdentificacion() != null) {
            ensureIdentificacionDisponible(request.getIdentificacion(), id);
            cliente.setIdentificacion(request.getIdentificacion());
        }
        if (request.getDireccion() != null) {
            cliente.setDireccion(request.getDireccion());
        }
        if (request.getTelefono() != null) {
            cliente.setTelefono(request.getTelefono());
        }
        if (request.getEstado() != null) {
            cliente.setEstado(request.getEstado());
        }
        if (request.getContrasenia() != null && !request.getContrasenia().isBlank()) {
            cliente.setContrasenia(passwordEncoder.encode(request.getContrasenia()));
        }
        cliente = clienteRepository.save(cliente);
        auditoriaService.registrar(ENTIDAD_CLIENTE, cliente.getIdPersona(), "ACTUALIZAR", "Actualizado");
        return toResponse(cliente);
    }

    /**
     * No borra la fila: pone {@code estado=false} para conservar el historial e integridad
     * referencial con cuentas/movimientos de otros microservicios.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @Override
    @Transactional
    public void delete(Long id) {
        Cliente cliente = getCliente(id);
        cliente.setEstado(false);
        clienteRepository.save(cliente);
        auditoriaService.registrar(ENTIDAD_CLIENTE, id, "ELIMINAR", "Eliminado");
    }

    /**
     * Verifica identificacion + contrasenia (BCrypt) y que el cliente este activo; si pasa,
     * genera el JWT y guarda la sesion en {@code SesionJwt} con su hash, no el token en claro.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @Override
    @Transactional
    public LoginResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        Cliente cliente = clienteRepository.findByIdentificacion(request.getIdentificacion())
                .orElseThrow(() -> new BusinessException("Credenciales invalidas"));

        if (!cliente.isActivo() || !passwordEncoder.matches(request.getContrasenia(), cliente.getContrasenia())) {
            throw new BusinessException("Credenciales invalidas");
        }

        String token = jwtTokenProvider.generateToken(cliente.getIdPersona());
        SesionJwt sesion = new SesionJwt();
        sesion.setCliente(cliente);
        sesion.setTokenHash(jwtTokenProvider.hashToken(token));
        sesion.setFechaEmision(LocalDateTime.now());
        sesion.setFechaExpiracion(jwtTokenProvider.getExpiration(token));
        sesion.setIpOrigen(httpRequest.getRemoteAddr());
        sesionJwtRepository.save(sesion);

        return LoginResponse.builder()
                .token(token)
                .tipo("Bearer")
                .idCliente(cliente.getIdPersona())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Cliente getCliente(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + id));
    }

    private void mapRequest(Cliente cliente, ClienteRequest request) {
        cliente.setNombre(request.getNombre());
        cliente.setGenero(request.getGenero());
        cliente.setEdad(request.getEdad());
        cliente.setIdentificacion(request.getIdentificacion());
        cliente.setDireccion(request.getDireccion());
        cliente.setTelefono(request.getTelefono());
        cliente.setEstado(request.getEstado());
    }

    /**
     * Corta el alta/edicion si la identificacion ya la tiene otro cliente; al editar se
     * excluye el propio id para no chocar contra si mismo cuando no cambia el valor.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    private void ensureIdentificacionDisponible(String identificacion, Long clienteIdExcluido) {
        clienteRepository.findByIdentificacion(identificacion)
                .filter(cliente -> clienteIdExcluido == null || !cliente.getIdPersona().equals(clienteIdExcluido))
                .ifPresent(cliente -> {
                    throw new BusinessException(CLIENTE_IDENTIFICACION_DUPLICADA);
                });
    }

    private ClienteResponse toResponse(Cliente cliente) {
        return ClienteResponse.builder()
                .idCliente(cliente.getIdPersona())
                .nombre(cliente.getNombre())
                .genero(cliente.getGenero())
                .edad(cliente.getEdad())
                .identificacion(cliente.getIdentificacion())
                .direccion(cliente.getDireccion())
                .telefono(cliente.getTelefono())
                .estado(cliente.getEstado())
                .build();
    }
}
