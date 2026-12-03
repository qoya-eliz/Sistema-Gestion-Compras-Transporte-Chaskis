package pe.loschaskis.dto;

// Resultado de la consulta nativa de ocupación por servicio (proyección por interfaz)
public interface OcupacionServicioProyeccion {

    String getServicio();

    Long getViajes();

    Long getOfrecidos();

    Long getVendidos();
}
