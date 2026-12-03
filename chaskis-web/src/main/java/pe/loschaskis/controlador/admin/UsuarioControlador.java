package pe.loschaskis.controlador.admin;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.loschaskis.configuracion.UsuarioSesion;
import pe.loschaskis.dto.FormularioPersonal;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Usuario;
import pe.loschaskis.modelo.enumeracion.Rol;
import pe.loschaskis.modelo.enumeracion.TipoDocumento;
import pe.loschaskis.servicio.UsuarioServicio;
import pe.loschaskis.util.FormatoUtil;
import pe.loschaskis.util.GeneradorPdf;

// C8 Usuarios y roles
@Controller
@RequestMapping("/admin/usuarios")
public class UsuarioControlador {

    private static final int FILAS_POR_PAGINA = 10;

    private final UsuarioServicio usuarioServicio;

    public UsuarioControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    @GetMapping({"", "/listar"})
    public String listar(@RequestParam(defaultValue = "personal") String pestana,
                         @RequestParam(defaultValue = "activos") String estado,
                         @RequestParam(defaultValue = "1") int pagina,
                         @AuthenticationPrincipal UsuarioSesion actual, Model model) {
        // Solo se admiten tres filtros; por defecto, los activos
        if (!estado.equals("inactivos") && !estado.equals("todos")) {
            estado = "activos";
        }
        boolean enClientes = pestana.equals("clientes");
        List<Usuario> personal = filtrar(usuarioServicio.listarPersonal(), estado);
        List<Usuario> clientes = filtrar(usuarioServicio.listarClientes(), estado);
        int paginaPersonal = enClientes ? 1 : pagina;
        int paginaClientes = enClientes ? pagina : 1;
        model.addAttribute("personal", cortar(personal, paginaPersonal));
        model.addAttribute("clientes", cortar(clientes, paginaClientes));
        model.addAttribute("paginaPersonal", paginaActual(personal.size(), paginaPersonal));
        model.addAttribute("paginaClientes", paginaActual(clientes.size(), paginaClientes));
        model.addAttribute("totalPaginasPersonal", totalPaginas(personal.size()));
        model.addAttribute("totalPaginasClientes", totalPaginas(clientes.size()));
        model.addAttribute("pestana", enClientes ? "clientes" : "personal");
        model.addAttribute("estado", estado);
        model.addAttribute("idActual", actual.getId());
        return "admin/usuarios/listar";
    }

    // PDF de la pestaña activa con el filtro de estado aplicado
    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportarPdf(@RequestParam(defaultValue = "personal") String pestana,
                                              @RequestParam(defaultValue = "activos") String estado,
                                              @AuthenticationPrincipal UsuarioSesion actual) {
        if (!estado.equals("inactivos") && !estado.equals("todos")) {
            estado = "activos";
        }
        boolean enClientes = pestana.equals("clientes");
        List<Usuario> usuarios = filtrar(enClientes ? usuarioServicio.listarClientes() : usuarioServicio.listarPersonal(), estado);
        List<List<String>> filas = new ArrayList<>();
        for (Usuario u : usuarios) {
            String acceso = u.getUltimoAcceso() == null ? "Sin ingresos" : FormatoUtil.fechaHora(u.getUltimoAcceso());
            String estadoTexto = u.isActivo() ? "Activo" : "Inactivo";
            if (enClientes) {
                filas.add(List.of(u.getNombres() + " " + u.getApellidos(), u.getCorreo(),
                        u.getTipoDocumento().getEtiqueta() + " " + u.getNumeroDocumento(), u.getCelular(), acceso, estadoTexto));
            } else {
                filas.add(List.of(u.getNombres() + " " + u.getApellidos(), u.getCorreo(), u.getRol().getEtiqueta(), acceso, estadoTexto));
            }
        }
        List<String> columnas = enClientes
                ? List.of("Nombre", "Correo", "Documento", "Celular", "Último acceso", "Estado")
                : List.of("Nombre", "Correo", "Rol", "Último acceso", "Estado");
        String titulo = enClientes ? "Usuarios y roles · Clientes" : "Usuarios y roles · Personal";
        byte[] pdf = new GeneradorPdf(titulo, actual.getNombres() + " " + actual.getApellidos(), FormatoUtil.textoActivo(estado))
                .tabla(null, columnas, filas)
                .totales(List.<String[]>of(new String[] {"Usuarios listados", String.valueOf(usuarios.size())}))
                .generar();
        return GeneradorPdf.respuesta(pdf, enClientes ? "clientes.pdf" : "personal.pdf");
    }

    @GetMapping("/new")
    public String nuevo(Model model) {
        prepararFormulario(model, new FormularioPersonal(), false);
        return "admin/usuarios/formulario";
    }

    @GetMapping("/edit/{id}")
    public String editar(@PathVariable Long id, @AuthenticationPrincipal UsuarioSesion actual, Model model) {
        prepararFormulario(model, usuarioServicio.buscarPersonal(id), id.equals(actual.getId()));
        return "admin/usuarios/formulario";
    }

    @PostMapping("/save")
    public String guardar(@Validated @ModelAttribute("formulario") FormularioPersonal formulario,
                          BindingResult resultado, @AuthenticationPrincipal UsuarioSesion actual,
                          Model model, RedirectAttributes redirigir) {
        boolean esNuevo = formulario.getId() == null;
        boolean esPropio = !esNuevo && formulario.getId().equals(actual.getId());
        if (!resultado.hasErrors()) {
            try {
                if (esNuevo) {
                    usuarioServicio.crearPersonal(formulario);
                    redirigir.addFlashAttribute("mensajeExito",
                            "Usuario creado. Le enviamos un correo para crear su contraseña");
                } else {
                    usuarioServicio.editarPersonal(formulario, actual.getId());
                    redirigir.addFlashAttribute("mensajeExito", "Datos actualizados");
                }
                return "redirect:/admin/usuarios";
            } catch (ReglaNegocioExcepcion e) {
                model.addAttribute("mensajeError", e.getMessage());
            }
        }
        prepararFormulario(model, formulario, esPropio);
        return "admin/usuarios/formulario";
    }

    @PostMapping("/desactivar/{id}")
    public String desactivar(@PathVariable Long id, @RequestParam(defaultValue = "personal") String pestana,
                             @AuthenticationPrincipal UsuarioSesion actual, RedirectAttributes redirigir) {
        return cambiarEstado(id, false, pestana, actual, redirigir, "Usuario desactivado");
    }

    @PostMapping("/reactivar/{id}")
    public String reactivar(@PathVariable Long id, @RequestParam(defaultValue = "personal") String pestana,
                            @AuthenticationPrincipal UsuarioSesion actual, RedirectAttributes redirigir) {
        return cambiarEstado(id, true, pestana, actual, redirigir, "Usuario reactivado");
    }

    private String cambiarEstado(Long id, boolean activo, String pestana, UsuarioSesion actual,
                                 RedirectAttributes redirigir, String mensaje) {
        try {
            usuarioServicio.cambiarEstado(id, activo, actual.getId());
            redirigir.addFlashAttribute("mensajeExito", mensaje);
        } catch (ReglaNegocioExcepcion e) {
            redirigir.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/admin/usuarios?pestana=" + pestana;
    }

    // Deja solo los usuarios del filtro elegido
    private List<Usuario> filtrar(List<Usuario> usuarios, String estado) {
        if (estado.equals("todos")) {
            return usuarios;
        }
        boolean soloActivos = estado.equals("activos");
        return usuarios.stream().filter(u -> u.isActivo() == soloActivos).toList();
    }

    private int totalPaginas(int cantidad) {
        return Math.max(1, (cantidad + FILAS_POR_PAGINA - 1) / FILAS_POR_PAGINA);
    }

    private int paginaActual(int cantidad, int pagina) {
        return Math.min(Math.max(pagina, 1), totalPaginas(cantidad));
    }

    // Las 10 filas de la página pedida
    private List<Usuario> cortar(List<Usuario> usuarios, int pagina) {
        int desde = (paginaActual(usuarios.size(), pagina) - 1) * FILAS_POR_PAGINA;
        return usuarios.subList(desde, Math.min(desde + FILAS_POR_PAGINA, usuarios.size()));
    }

    private void prepararFormulario(Model model, FormularioPersonal formulario, boolean esPropio) {
        model.addAttribute("formulario", formulario);
        model.addAttribute("tiposDocumento", TipoDocumento.values());
        model.addAttribute("rolesPersonal", new Rol[] {Rol.ADMIN, Rol.EMBARQUE});
        model.addAttribute("esPropio", esPropio);
    }
}
