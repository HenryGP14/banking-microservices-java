package com.example.ms_transaction_service.service.impl;

import com.example.ms_transaction_service.dto.MovimientoRequest;
import com.example.ms_transaction_service.dto.MovimientoResponse;
import com.example.ms_transaction_service.entity.Cuenta;
import com.example.ms_transaction_service.entity.Movimiento;
import com.example.ms_transaction_service.entity.TipoMovimiento;
import com.example.ms_transaction_service.exception.ForbiddenOperationException;
import com.example.ms_transaction_service.exception.ResourceNotFoundException;
import com.example.ms_transaction_service.exception.SaldoNoDisponibleException;
import com.example.ms_transaction_service.repository.MovimientoRepository;
import com.example.ms_transaction_service.repository.TipoMovimientoRepository;
import com.example.ms_transaction_service.service.AuditoriaService;
import com.example.ms_transaction_service.service.ClientGrpcClientService;
import com.example.ms_transaction_service.service.CuentaService;
import com.example.ms_transaction_service.service.MovimientoService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MovimientoServiceImpl implements MovimientoService {

    private static final String ENTIDAD_MOVIMIENTO = "MOVIMIENTO";

    private final MovimientoRepository movimientoRepository;
    private final TipoMovimientoRepository tipoMovimientoRepository;
    private final CuentaService cuentaService;
    private final ClientGrpcClientService clientGrpcClientService;
    private final AuditoriaService auditoriaService;

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponse> findByNumeroCuenta(String numeroCuenta, Long clienteId) {
        Cuenta cuenta = cuentaService.getCuentaByNumero(numeroCuenta);
        if (!cuenta.getClienteId().equals(clienteId)) {
            throw new ResourceNotFoundException("Cuenta no encontrada: " + numeroCuenta);
        }
        return movimientoRepository.findByCuenta_NumeroCuentaOrderByFechaDesc(numeroCuenta).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public MovimientoResponse create(Long clienteId, MovimientoRequest request) {
        Cuenta cuenta = cuentaService.getCuentaByNumero(request.getNumeroCuenta());
        if (!Boolean.TRUE.equals(cuenta.getEstado())) {
            throw new IllegalArgumentException("La cuenta no esta activa");
        }

        if ("Retiro".equalsIgnoreCase(request.getTipoMovimiento()) && !cuenta.getClienteId().equals(clienteId)) {
            throw new ForbiddenOperationException("No tiene permisos para retirar de una cuenta que no es suya");
        }

        clientGrpcClientService.validateClientOrThrow(cuenta.getClienteId());

        TipoMovimiento tipoMovimiento = tipoMovimientoRepository
                .findByDescripcionIgnoreCase(request.getTipoMovimiento())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tipo de movimiento no encontrado: " + request.getTipoMovimiento()));

        BigDecimal valor = normalizeValor(request.getValor(), tipoMovimiento.getDescripcion());
        BigDecimal nuevoSaldo = cuenta.getSaldoInicial().add(valor);
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException();
        }

        Movimiento movimiento = new Movimiento();
        movimiento.setFecha(request.getFecha() != null ? request.getFecha() : LocalDateTime.now());
        movimiento.setTipoMovimiento(tipoMovimiento);
        movimiento.setValor(valor);
        movimiento.setSaldo(nuevoSaldo);
        movimiento.setCuenta(cuenta);

        cuenta.setSaldoInicial(nuevoSaldo);
        Movimiento saved = movimientoRepository.save(movimiento);
        auditoriaService.registrar(ENTIDAD_MOVIMIENTO, saved.getIdMovimiento(), "CREAR", "Creado");
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void revertir(Long id, Long clienteId, String motivo) {
        if (id == null || clienteId == null || motivo == null) {
            throw new ResourceNotFoundException("Parametros requeridos no encontrados");
        }
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con id: " + id));
        if (!movimiento.getCuenta().getClienteId().equals(clienteId)) {
            throw new ResourceNotFoundException("Movimiento no encontrado con id: " + id);
        }

        Cuenta cuenta = movimiento.getCuenta();
        BigDecimal valorReverso = movimiento.getValor().negate();
        BigDecimal saldoRevertido = cuenta.getSaldoInicial().add(valorReverso);
        if (saldoRevertido.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException();
        }
        cuenta.setSaldoInicial(saldoRevertido);

        Movimiento reverso = new Movimiento();
        reverso.setFecha(LocalDateTime.now());
        reverso.setTipoMovimiento(movimiento.getTipoMovimiento());
        reverso.setValor(valorReverso);
        reverso.setSaldo(saldoRevertido);
        reverso.setCuenta(cuenta);
        reverso.setMotivo(motivo);
        Movimiento reversoGuardado = movimientoRepository.save(reverso);
        auditoriaService.registrar(ENTIDAD_MOVIMIENTO, reversoGuardado.getIdMovimiento(), "REVERTIR", "Revertido");
    }

    private BigDecimal normalizeValor(BigDecimal valor, String tipoMovimiento) {
        if (valor == null) {
            throw new IllegalArgumentException("El valor del movimiento es obligatorio");
        }
        if ("Retiro".equalsIgnoreCase(tipoMovimiento) && valor.signum() > 0) {
            return valor.negate();
        }
        return valor;
    }

    private MovimientoResponse toResponse(Movimiento movimiento) {
        return MovimientoResponse.builder()
                .idMovimiento(movimiento.getIdMovimiento())
                .fecha(movimiento.getFecha())
                .numeroCuenta(movimiento.getCuenta().getNumeroCuenta())
                .tipoMovimiento(movimiento.getTipoMovimiento().getDescripcion())
                .valor(movimiento.getValor())
                .saldo(movimiento.getSaldo())
                .motivo(movimiento.getMotivo())
                .build();
    }
}
