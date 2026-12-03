package com.example.demo.service;

import com.example.demo.dao.CategoriaDAO;
import com.example.demo.dao.HistorialEstadoDAO;
import com.example.demo.dao.SolicitudDAO;
import com.example.demo.entity.Categoria;
import com.example.demo.entity.HistorialEstado;
import com.example.demo.entity.Solicitud;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SolicitudService {

    private final SolicitudDAO solicitudDAO;
    private final CategoriaDAO categoriaDAO;
    private final HistorialEstadoDAO historialEstadoDAO;

    public SolicitudService(SolicitudDAO solicitudDAO, CategoriaDAO categoriaDAO, HistorialEstadoDAO historialEstadoDAO) {
        this.solicitudDAO = solicitudDAO;
        this.categoriaDAO = categoriaDAO;
        this.historialEstadoDAO = historialEstadoDAO;
    }

    @Transactional
    public Solicitud registrar(Solicitud solicitud, Long idCategoria) {
        solicitud.setCodigoSeguimiento("SG-2026-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        solicitud.setEstado("REGISTRADA");

        if (idCategoria != null) {
            categoriaDAO.findById(idCategoria).ifPresent(solicitud::setCategoria);
        }

        Solicitud guardada = solicitudDAO.save(solicitud);

        // Registra el primer hito real en la tabla historial_estado
        HistorialEstado h = new HistorialEstado();
        h.setSolicitud(guardada);
        h.setEstadoAnterior("NUEVA");
        h.setEstadoNuevo("REGISTRADA");
        h.setObservacion("Solicitud registrada por el ciudadano en la plataforma SIGAS.");
        h.setResponsable("Sistema SIGAS");
        historialEstadoDAO.save(h);

        return guardada;
    }

    public Optional<Solicitud> consultarPorCodigo(String codigo) {
        return solicitudDAO.findByCodigoSeguimiento(codigo.trim().toUpperCase());
    }

    public List<HistorialEstado> obtenerHistorial(Long idSolicitud) {
        return historialEstadoDAO.findBySolicitudIdSolicitudOrderByFechaCambioDesc(idSolicitud);
    }

    public List<Categoria> listarCategoriasActivas() {
        return categoriaDAO.findByActivoTrue();
    }

    public List<Solicitud> listarTodas() {
        return solicitudDAO.findAllByOrderByFechaRegistroDesc();
    }
}