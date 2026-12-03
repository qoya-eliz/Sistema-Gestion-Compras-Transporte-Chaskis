package pe.loschaskis.dto;

// Una fila del listado de rutas con sus precios
public class RutaListadoDto {

    private final Long id;
    private final String codigo;
    private final String origen;
    private final String destino;
    private final Integer distanciaKm;
    private final String precios;
    private final boolean activo;

    public RutaListadoDto(Long id, String codigo, String origen, String destino, Integer distanciaKm, String precios, boolean activo) {
        this.id = id;
        this.codigo = codigo;
        this.origen = origen;
        this.destino = destino;
        this.distanciaKm = distanciaKm;
        this.precios = precios;
        this.activo = activo;
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getOrigen() {
        return origen;
    }

    public String getDestino() {
        return destino;
    }

    public Integer getDistanciaKm() {
        return distanciaKm;
    }

    public String getPrecios() {
        return precios;
    }

    public boolean isActivo() {
        return activo;
    }
}
