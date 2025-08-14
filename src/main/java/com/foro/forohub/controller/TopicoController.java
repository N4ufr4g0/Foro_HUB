package com.foro.forohub.controller;

import com.foro.forohub.model.Topico;
import com.foro.forohub.repository.TopicoRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    private final TopicoRepository topicoRepository;

    public TopicoController(TopicoRepository topicoRepository) {
        this.topicoRepository = topicoRepository;
    }

    // 1. Listar todos los tópicos sin paginación
    @GetMapping
    public ResponseEntity<List<Topico>> listarTopicos() {
        List<Topico> topicos = topicoRepository.findAll();
        return ResponseEntity.ok(topicos);
    }

    // 2. Listar primeros 10 tópicos paginados y ordenados por fechaCreacion asc
    @GetMapping("/paginado")
    public ResponseEntity<Page<Topico>> listarTopicosPaginados(
            @PageableDefault(size = 10, sort = "fechaCreacion") Pageable pageable) {
        Page<Topico> page = topicoRepository.findAll(pageable);
        return ResponseEntity.ok(page);
    }

    // 3. Buscar por curso y año con paginación
    @GetMapping("/buscar")
    public ResponseEntity<List<Topico>> buscarPorCursoYAnio(
            @RequestParam String curso,
            @RequestParam int anio) {

        LocalDateTime inicio = LocalDateTime.of(anio, 1, 1, 0, 0);
        LocalDateTime fin = LocalDateTime.of(anio, 12, 31, 23, 59, 59);

        List<Topico> topicos = topicoRepository.findByCursoAndYear(curso, inicio, fin);
        return ResponseEntity.ok(topicos);
    }



    // 4. Detalle de un tópico por id
    @GetMapping("/{id}")
    public ResponseEntity<?> detalleTopico(@PathVariable Long id) {
        var optTopico = topicoRepository.findById(id);
        if (optTopico.isPresent()) {
            return ResponseEntity.ok(optTopico.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Tópico no encontrado con id: " + id);
        }
    }

    // 5. Actualizar un tópico existente
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarTopico(@PathVariable Long id, @Valid @RequestBody Topico topicoActualizado) {
        return topicoRepository.findById(id).map(topicoExistente -> {
            // Validar duplicados (título + mensaje), excluyendo el mismo tópico que actualizamos
            boolean duplicado = topicoRepository.findByTituloAndMensaje(topicoActualizado.getTitulo(), topicoActualizado.getMensaje())
                    .filter(t -> !t.getId().equals(id))
                    .isPresent();
            if (duplicado) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Ya existe un tópico con el mismo título y mensaje.");
            }

            // Actualizar campos
            topicoExistente.setTitulo(topicoActualizado.getTitulo());
            topicoExistente.setMensaje(topicoActualizado.getMensaje());
            topicoExistente.setStatus(topicoActualizado.getStatus());
            topicoExistente.setAutor(topicoActualizado.getAutor());
            topicoExistente.setCurso(topicoActualizado.getCurso());

            // Guardar
            topicoRepository.save(topicoExistente);

            return ResponseEntity.ok(topicoExistente);
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("Tópico no encontrado con id: " + id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarTopico(@PathVariable Long id) {
        Optional<Topico> topicoOpt = topicoRepository.findById(id);

        if (topicoOpt.isPresent()) {
            topicoRepository.deleteById(id);
            return ResponseEntity.noContent().build(); // 204 No Content
        } else {
            return ResponseEntity.status(404).body("Tópico no encontrado con id: " + id);
        }
    }

    // 6. Crear un nuevo tópico
    @PostMapping
    public ResponseEntity<?> crearTopico(@Valid @RequestBody Topico topico) {
        boolean duplicado = topicoRepository.findByTituloAndMensaje(topico.getTitulo(), topico.getMensaje())
                .isPresent();
        if (duplicado) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Ya existe un tópico con el mismo título y mensaje.");
        }

        Topico topicoGuardado = topicoRepository.save(topico);

        return ResponseEntity.status(HttpStatus.CREATED).body(topicoGuardado);
    }
}
