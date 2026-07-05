package com.example.ms_transaction_service.service;

import com.example.ms_transaction_service.dto.ReporteEstadoCuentaResponse;
import java.time.LocalDate;

public interface ReporteService {

    ReporteEstadoCuentaResponse generarReporte(Long clienteId, LocalDate fechaInicio, LocalDate fechaFin);

    ReporteEstadoCuentaResponse generarReportePorIdentificacion(
            String identificacion, LocalDate fechaInicio, LocalDate fechaFin);
}
