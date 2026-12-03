package com.example.demo.dao;

import com.example.demo.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoriaDAO extends JpaRepository<Categoria, Long> {
    List<Categoria> findByActivoTrue();
}