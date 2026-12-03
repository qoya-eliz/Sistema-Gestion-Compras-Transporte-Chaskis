package pe.loschaskis.dto;

import pe.loschaskis.modelo.enumeracion.EstadoBus;

// Una fila del listado de buses
public class BusListadoDto {

    private final Long id;
    private final String placa;
    private final String servicio;
    private final String marca;
    private final String modelo;
    private final Integer anio;
    private final Integer capacidad;
    private final EstadoBus estado;
    private final boolean activo;

    public BusListadoDto(Long id, String placa, String servicio, String marca, String modelo, Integer anio, Integer capacidad, EstadoBus estado, boolean activo) {
        this.id = id;
        this.placa = placa;
        this.servicio = servicio;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.capacidad = capacidad;
        this.estado = estado;
        this.activo = activo;
    }

    public Long getId() {
        return id;
    }

    public String getPlaca() {
        return placa;
    }

    public String getServicio() {
        return servicio;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public Integer getAnio() {
        return anio;
    }

    public Integer getCapacidad() {
        return capacidad;
    }

    public EstadoBus getEstado() {
        return estado;
    }

    public boolean isActivo() {
        return activo;
    }
}
