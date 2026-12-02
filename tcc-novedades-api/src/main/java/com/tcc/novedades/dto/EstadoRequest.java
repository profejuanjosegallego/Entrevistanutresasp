package com.tcc.novedades.dto;

import com.tcc.novedades.model.EstadoNovedad;
import jakarta.validation.constraints.NotNull;

/**
 * Cuerpo de la petición PATCH /api/novedades/{id}/estado
 */
public class EstadoRequest {

    @NotNull(message = "El estado es obligatorio")
    private EstadoNovedad estado;

    public EstadoNovedad getEstado() {
        return estado;
    }

    public void setEstado(EstadoNovedad estado) {
        this.estado = estado;
    }
}
