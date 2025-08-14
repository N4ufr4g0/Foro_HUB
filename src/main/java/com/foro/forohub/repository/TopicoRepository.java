package com.foro.forohub.repository;

import com.foro.forohub.model.Topico;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TopicoRepository extends JpaRepository<Topico, Long> {

    // Listar todos los tópicos (ya viene en JpaRepository)

    // Listar con paginación
    Page<Topico> findAll(Pageable pageable);

    // Buscar por curso y año con paginación
    @Query("SELECT t FROM Topico t WHERE t.curso = :curso AND t.fechaCreacion BETWEEN :inicio AND :fin")
    List<Topico> findByCursoAndYear(
            @Param("curso") String curso,
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );



    // Busca un tópico por título y mensaje exactos (para validar duplicados)
    Optional<Topico> findByTituloAndMensaje(String titulo, String mensaje);

}