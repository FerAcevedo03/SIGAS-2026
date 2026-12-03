package com.example.demo.config;

import com.example.demo.dao.CategoriaDAO;
import com.example.demo.dao.UsuarioDAO;
import com.example.demo.entity.Categoria;
import com.example.demo.entity.Usuario;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoriaDAO categoriaDAO;
    private final UsuarioDAO usuarioDAO;

    public DataInitializer(CategoriaDAO categoriaDAO, UsuarioDAO usuarioDAO) {
        this.categoriaDAO = categoriaDAO;
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    public void run(String... args) {
        if (categoriaDAO.count() == 0) {
            crearCategoria("Baja presión o falta de agua", "Operaciones");
            crearCategoria("Fuga o rotura de tubería", "Mantenimiento");
            crearCategoria("Alcantarillado y desagüe", "Saneamiento");
            crearCategoria("Medidor o facturación", "Comercial");
        }

        if (usuarioDAO.count() == 0) {
            Usuario agente = new Usuario();
            agente.setNumeroDocumento("70000001");
            agente.setNombreCompleto("Agente de Atención SEDALIB");
            agente.setCorreo("atencion@sedalib.com.pe");
            agente.setTelefono("044-480555");
            agente.setUsername("admin");
            agente.setPassword("sedalib2026");
            agente.setRol("AGENTE");
            usuarioDAO.save(agente);
        }
    }

    private void crearCategoria(String nombre, String tipo) {
        Categoria cat = new Categoria();
        cat.setNombre(nombre);
        cat.setTipo(tipo);
        cat.setActivo(true);
        categoriaDAO.save(cat);
    }
}