package com.tcc.novedades.dto;

import com.tcc.novedades.model.EstadoNovedad;
import jakarta.validation.constraints.NotBlank;

/**
 * Datos que envía el cliente para registrar una novedad.
 * El id y la fecha los asigna el sistema.
 * El campo estado es opcional: si llega con un valor que no existe en
 * EstadoNovedad (por ejemplo "Cancelada") la petición se rechaza con 400,
 * y una novedad nueva siempre se registra como PENDIENTE.
 */
public class NovedadRequest {

    @NotBlank(message = "El número de guía es obligatorio")
    private String numeroGuia;

    @NotBlank(message = "La descripción es obligatoria")
    private String descripcion;

    private String nombreTransportador;

    private String municipio;

    private EstadoNovedad estado;

    public String getNumeroGuia() {
        return numeroGuia;
    }

    public void setNumeroGuia(String numeroGuia) {
        this.numeroGuia = numeroGuia;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getNombreTransportador() {
        return nombreTransportador;
    }

    public void setNombreTransportador(String nombreTransportador) {
        this.nombreTransportador = nombreTransportador;
    }

    public String getMunicipio() {
        return municipio;
    }

    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    public EstadoNovedad getEstado() {
        return estado;
    }

    public void setEstado(EstadoNovedad estado) {
        this.estado = estado;
    }
}
