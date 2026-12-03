package com.example.demo.dao;

import com.example.demo.entity.HistorialEstado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistorialEstadoDAO extends JpaRepository<HistorialEstado, Long> {
    List<HistorialEstado> findBySolicitudIdSolicitudOrderByFechaCambioDesc(Long idSolicitud);
}