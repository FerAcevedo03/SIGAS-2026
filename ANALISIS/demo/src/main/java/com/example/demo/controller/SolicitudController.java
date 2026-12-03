package com.example.demo.controller;

import com.example.demo.entity.Solicitud;
import com.example.demo.service.SolicitudService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class SolicitudController {

    private final SolicitudService solicitudService;

    public SolicitudController(SolicitudService solicitudService) {
        this.solicitudService = solicitudService;
    }

    @GetMapping("/")
    public String redireccionarInicio() {
        return "redirect:/registro";
    }

    @GetMapping("/registro")
    public String mostrarFormulario(Model model) {
        model.addAttribute("solicitud", new Solicitud());
        model.addAttribute("categorias", solicitudService.listarCategoriasActivas());
        return "registro";
    }

    @PostMapping("/registro")
    public String procesarRegistro(
            @Valid @ModelAttribute("solicitud") Solicitud solicitud,
            BindingResult result,
            @RequestParam(required = false) Long idCategoria,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("categorias", solicitudService.listarCategoriasActivas());
            return "registro";
        }

        Solicitud nueva = solicitudService.registrar(solicitud, idCategoria);
        model.addAttribute("codigoSeguimiento", nueva.getCodigoSeguimiento());
        model.addAttribute("solicitud", new Solicitud());
        model.addAttribute("categorias", solicitudService.listarCategoriasActivas());
        return "registro";
    }

    @GetMapping("/consulta")
    public String mostrarConsulta() {
        return "consulta";
    }

    @PostMapping("/consulta")
    public String procesarConsulta(@RequestParam String codigo, Model model) {
        Optional<Solicitud> sol = solicitudService.consultarPorCodigo(codigo);
        if (sol.isPresent()) {
            Solicitud encontrada = sol.get();
            model.addAttribute("solicitudEncontrada", encontrada);
            model.addAttribute("historial", solicitudService.obtenerHistorial(encontrada.getIdSolicitud()));
        } else {
            model.addAttribute("error", "No se encontró ninguna solicitud con el código ingresado.");
        }
        model.addAttribute("codigoBuscado", codigo);
        return "consulta";
    }
}