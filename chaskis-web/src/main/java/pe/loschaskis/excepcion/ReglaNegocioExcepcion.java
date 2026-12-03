package pe.loschaskis.excepcion;

// Se lanza cuando se rompe una regla del negocio
public class ReglaNegocioExcepcion extends RuntimeException {

    public ReglaNegocioExcepcion(String mensaje) {
        super(mensaje);
    }
}
