package com.example.demo.service;

import com.example.demo.dao.HistorialEstadoDAO;
import com.example.demo.dao.SolicitudDAO;
import com.example.demo.entity.HistorialEstado;
import com.example.demo.entity.Solicitud;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AsignacionService {

    private final SolicitudDAO solicitudDAO;
    private final HistorialEstadoDAO historialEstadoDAO;

    public AsignacionService(SolicitudDAO solicitudDAO, HistorialEstadoDAO historialEstadoDAO) {
        this.solicitudDAO = solicitudDAO;
        this.historialEstadoDAO = historialEstadoDAO;
    }

    @Transactional
    public boolean actualizarAtencion(Long idSolicitud, String areaAsignada, String nuevoEstado, String observacion, String responsable) {
        Optional<Solicitud> solicitudOpt = solicitudDAO.findById(idSolicitud);

        if (solicitudOpt.isPresent()) {
            Solicitud solicitud = solicitudOpt.get();
            String estadoAnterior = solicitud.getEstado();

            solicitud.setAreaAsignada(areaAsignada);
            solicitud.setEstado(nuevoEstado);
            solicitudDAO.save(solicitud);

            HistorialEstado h = new HistorialEstado();
            h.setSolicitud(solicitud);
            h.setEstadoAnterior(estadoAnterior);
            h.setEstadoNuevo(nuevoEstado);
            h.setObservacion((observacion == null || observacion.isBlank())
                    ? "Derivada al área de " + areaAsignada + "."
                    : observacion.trim());
            h.setResponsable(responsable);
            historialEstadoDAO.save(h);

            return true;
        }
        return false;
    }
}