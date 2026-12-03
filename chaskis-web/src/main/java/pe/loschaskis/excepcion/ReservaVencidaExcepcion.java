package pe.loschaskis.excepcion;

// La reserva temporal terminó o ya no existe
public class ReservaVencidaExcepcion extends ReglaNegocioExcepcion {

    public ReservaVencidaExcepcion(String mensaje) {
        super(mensaje);
    }
}
