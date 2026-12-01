//RESPUESTA DE LA PREGUNTA 3

package com.tcc.novedades.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "novedades")
public class Novedad {

    public enum EstadoNovedad {
        PENDIENTE,
        EN_REVISION,
        SOLUCIONADA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_guia", nullable = false, length = 50)
    private String numeroGuia;

    @Column(name = "nombre_transportador", nullable = false, length = 120)
    private String nombreTransportador;

    @Column(name = "municipio", nullable = false, length = 80)
    private String municipio;

    @Column(name = "descripcion", nullable = false, length = 500)
    private String descripcion;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoNovedad estado;

    protected Novedad() {
    }

    public Novedad(String numeroGuia, String nombreTransportador, String municipio,
                   String descripcion, LocalDateTime fechaRegistro, EstadoNovedad estado) {
        this.numeroGuia = numeroGuia;
        this.nombreTransportador = nombreTransportador;
        this.municipio = municipio;
        this.descripcion = descripcion;
        this.fechaRegistro = fechaRegistro;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public String getNumeroGuia() {
        return numeroGuia;
    }

    public void setNumeroGuia(String numeroGuia) {
        this.numeroGuia = numeroGuia;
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public EstadoNovedad getEstado() {
        return estado;
    }

    public void setEstado(EstadoNovedad estado) {
        this.estado = estado;
    }
}