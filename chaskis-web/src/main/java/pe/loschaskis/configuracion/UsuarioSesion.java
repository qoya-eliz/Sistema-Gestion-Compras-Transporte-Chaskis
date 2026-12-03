package pe.loschaskis.configuracion;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

// Usuario de la sesión con su nombre para mostrarlo en los menús
public class UsuarioSesion extends User {

    private final Long id;
    private final String nombres;
    private final String apellidos;

    public UsuarioSesion(Long id, String correo, String contrasena, boolean activo, String nombres,
                         String apellidos, Collection<? extends GrantedAuthority> permisos) {
        super(correo, contrasena, activo, true, true, true, permisos);
        this.id = id;
        this.nombres = nombres;
        this.apellidos = apellidos;
    }

    public Long getId() {
        return id;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    // Primer nombre para el saludo «Hola, Elsa»
    public String getPrimerNombre() {
        return nombres.trim().split("\\s+")[0];
    }
}
