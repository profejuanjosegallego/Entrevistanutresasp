package com.tcc.novedades.controller;

import com.tcc.novedades.dto.EstadoRequest;
import com.tcc.novedades.dto.NovedadRequest;
import com.tcc.novedades.model.EstadoNovedad;
import com.tcc.novedades.model.Novedad;
import com.tcc.novedades.service.NovedadService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Capa de presentación: expone los endpoints REST y devuelve los códigos HTTP.
 */
@RestController
@RequestMapping("/api/novedades")
public class NovedadController {

    private final NovedadService service;

    public NovedadController(NovedadService service) {
        this.service = service;
    }

    // POST /api/novedades  -> 201 Created
    @PostMapping
    public ResponseEntity<Novedad> registrar(@Valid @RequestBody NovedadRequest request) {
        Novedad creada = service.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    // GET /api/novedades  o  GET /api/novedades?estado=PENDIENTE  -> 200 OK
    @GetMapping
    public ResponseEntity<List<Novedad>> listar(@RequestParam(required = false) EstadoNovedad estado) {
        List<Novedad> novedades = (estado == null)
                ? service.listarTodas()
                : service.listarPorEstado(estado);
        return ResponseEntity.ok(novedades);
    }

    // GET /api/novedades/{id}  -> 200 OK
    @GetMapping("/{id}")
    public ResponseEntity<Novedad> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    // PATCH /api/novedades/{id}/estado  -> 200 OK
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Novedad> actualizarEstado(@PathVariable Long id,
                                                    @Valid @RequestBody EstadoRequest request) {
        return ResponseEntity.ok(service.actualizarEstado(id, request.getEstado()));
    }

    // DELETE /api/novedades/{id}  -> 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
