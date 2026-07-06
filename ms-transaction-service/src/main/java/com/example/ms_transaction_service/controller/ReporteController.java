package com.example.ms_transaction_service.controller;

import com.example.ms_transaction_service.dto.BasicResponse;
import com.example.ms_transaction_service.dto.ReporteEstadoCuentaResponse;
import com.example.ms_transaction_service.service.ReporteService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Genera el reporte de estado de cuenta por rango de fechas. No exige autenticacion propia
 * porque hoy se usa tanto interna como externamente identificando al cliente por id o por
 * numero de identificacion (uno de los dos es obligatorio).
 *
 * @author Henry Perez
 * @since 2026-07-05
 * @version 1.0
 */
@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    /**
     * Arma el reporte por clienteId o, si no viene, por identificacion; falla explicitamente
     * si no llega ninguno de los dos.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @GetMapping
    public BasicResponse<ReporteEstadoCuentaResponse> generarReporte(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) String identificacion,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        ReporteEstadoCuentaResponse reporte;
        if (clienteId != null) {
            reporte = reporteService.generarReporte(clienteId, fechaInicio, fechaFin);
        } else if (identificacion != null && !identificacion.isBlank()) {
            reporte = reporteService.generarReportePorIdentificacion(identificacion, fechaInicio, fechaFin);
        } else {
            throw new IllegalArgumentException("Debe indicar clienteId o identificacion");
        }
        return BasicResponse.success(HttpStatus.OK.value(), "Reporte generado exitosamente", reporte);
    }
}
