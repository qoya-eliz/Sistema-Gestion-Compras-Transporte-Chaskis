package pe.loschaskis.excepcion;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

// Muestra la página 404 cuando no existe el registro
@ControllerAdvice
public class ManejadorErroresWeb {

    @ExceptionHandler(RecursoNoEncontradoExcepcion.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String recursoNoEncontrado() {
        return "error/404";
    }
}
