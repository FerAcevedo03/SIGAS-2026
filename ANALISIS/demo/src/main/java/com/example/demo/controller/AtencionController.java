package com.example.demo.controller;

import com.example.demo.entity.Usuario;
import com.example.demo.service.AsignacionService;
import com.example.demo.service.SolicitudService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AtencionController {

    private final SolicitudService solicitudService;
    private final AsignacionService asignacionService;

    public AtencionController(SolicitudService solicitudService, AsignacionService asignacionService) {
        this.solicitudService = solicitudService;
        this.asignacionService = asignacionService;
    }

    @GetMapping("/panel")
    public String mostrarPanel(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null) {
            return "redirect:/login";
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("solicitudes", solicitudService.listarTodas());
        return "panel";
    }

    @PostMapping("/panel/actualizar")
    public String actualizarSolicitud(
            @RequestParam Long idSolicitud,
            @RequestParam String areaAsignada,
            @RequestParam String nuevoEstado,
            @RequestParam(required = false) String observacion,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null) {
            return "redirect:/login";
        }

        boolean ok = asignacionService.actualizarAtencion(
                idSolicitud, areaAsignada, nuevoEstado, observacion, usuario.getNombreCompleto());

        if (ok) {
            redirectAttributes.addFlashAttribute("mensajeExito", "Solicitud actualizada y registrada en el historial.");
        }
        return "redirect:/panel";
    }
}