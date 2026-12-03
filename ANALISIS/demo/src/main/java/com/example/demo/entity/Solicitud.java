package com.example.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "solicitud")
public class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSolicitud;

    @Column(unique = true, nullable = false, length = 18)
    private String codigoSeguimiento;

    @Column(length = 30)
    private String numeroSuministro;

    @NotBlank(message = "El nombre del solicitante es obligatorio.")
    @Column(nullable = false)
    private String nombreSolicitante;

    @NotBlank(message = "El correo electrónico es obligatorio.")
    @Email(message = "Ingresa un correo electrónico válido.")
    @Column(nullable = false)
    private String correo;

    @NotBlank(message = "La descripción del problema es obligatoria.")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    private LocalDateTime fechaRegistro;

    @Column(nullable = false)
    private String estado = "REGISTRADA";

    @Column(length = 80)
    private String areaAsignada;

    @ManyToOne
    @JoinColumn(name = "id_categoria")
    private Categoria categoria;

    @PrePersist
    protected void onCreate() {
        this.fechaRegistro = LocalDateTime.now();
    }
}