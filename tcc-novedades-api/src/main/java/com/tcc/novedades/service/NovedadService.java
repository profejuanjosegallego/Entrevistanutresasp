package com.tcc.novedades.service;

import com.tcc.novedades.dto.NovedadRequest;
import com.tcc.novedades.exception.NovedadNoEncontradaException;
import com.tcc.novedades.exception.ReglaNegocioException;
import com.tcc.novedades.model.EstadoNovedad;
import com.tcc.novedades.model.Novedad;
import com.tcc.novedades.repository.NovedadRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Capa de lógica de negocio: aquí viven las reglas definidas por TCC.
 */
@Service
public class NovedadService {

    private final NovedadRepository repository;

    public NovedadService(NovedadRepository repository) {
        this.repository = repository;
    }

    public Novedad registrar(NovedadRequest request) {
        // Respaldo de la validación del DTO
        if (request.getNumeroGuia() == null || request.getNumeroGuia().isBlank()) {
            throw new ReglaNegocioException("El número de guía es obligatorio");
        }
        if (request.getDescripcion() == null || request.getDescripcion().isBlank()) {
            throw new ReglaNegocioException("La descripción es obligatoria");
        }

        Novedad novedad = new Novedad();
        novedad.setNumeroGuia(request.getNumeroGuia());
        novedad.setNombreTransportador(request.getNombreTransportador());
        novedad.setMunicipio(request.getMunicipio());
        novedad.setDescripcion(request.getDescripcion());
        novedad.setEstado(EstadoNovedad.PENDIENTE);      // regla: toda novedad nueva inicia pendiente
        novedad.setFechaRegistro(LocalDateTime.now());
        return repository.save(novedad);
    }

    public List<Novedad> listarTodas() {
        return repository.findAll();
    }

    public Novedad buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NovedadNoEncontradaException(
                        "No existe una novedad con el id " + id));
    }

    public List<Novedad> listarPorEstado(EstadoNovedad estado) {
        return repository.findByEstado(estado);
    }

    public Novedad actualizarEstado(Long id, EstadoNovedad nuevoEstado) {
        Novedad novedad = buscarPorId(id);           // regla: no se actualiza una novedad inexistente
        novedad.setEstado(nuevoEstado);
        return repository.save(novedad);
    }

    public void eliminar(Long id) {
        Novedad novedad = buscarPorId(id);
        if (novedad.getEstado() == EstadoNovedad.SOLUCIONADA) {   // regla: no se elimina una solucionada
            throw new ReglaNegocioException(
                    "No se puede eliminar una novedad que ya está solucionada");
        }
        repository.delete(novedad);
    }
}
