package pe.loschaskis.excepcion;

// Se lanza cuando no existe el registro pedido
public class RecursoNoEncontradoExcepcion extends RuntimeException {

    public RecursoNoEncontradoExcepcion(String mensaje) {
        super(mensaje);
    }
}
