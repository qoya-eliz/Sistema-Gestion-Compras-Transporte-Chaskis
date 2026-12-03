package pe.loschaskis.servicio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.loschaskis.dto.ChoferListadoDto;
import pe.loschaskis.dto.FormularioChofer;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Chofer;
import pe.loschaskis.modelo.enumeracion.EstadoViaje;
import pe.loschaskis.repositorio.ChoferRepositorio;
import pe.loschaskis.repositorio.ViajeRepositorio;

// Choferes y su licencia
@Service
public class ChoferServicio {

    private static final List<EstadoViaje> PENDIENTES = List.of(EstadoViaje.PROGRAMADO, EstadoViaje.REPROGRAMADO);

    private final ChoferRepositorio choferRepositorio;
    private final ViajeRepositorio viajeRepositorio;

    public ChoferServicio(ChoferRepositorio choferRepositorio, ViajeRepositorio viajeRepositorio) {
        this.choferRepositorio = choferRepositorio;
        this.viajeRepositorio = viajeRepositorio;
    }

    // licencia: TODAS, VENCIDA, POR_VENCER (menos de 30 días) o VIGENTE
    public Page<ChoferListadoDto> listar(String licencia, Boolean activo, Pageable pagina) {
        LocalDate hoy = LocalDate.now();
        LocalDate desde = LocalDate.of(1900, 1, 1);
        LocalDate hasta = LocalDate.of(2999, 12, 31);
        switch (licencia) {
            case "VENCIDA" -> hasta = hoy.minusDays(1);
            case "POR_VENCER" -> {
                desde = hoy;
                hasta = hoy.plusDays(29);
            }
            case "VIGENTE" -> desde = hoy.plusDays(30);
            default -> {
            }
        }
        return choferRepositorio.listar(desde, hasta, activo, LocalDateTime.now(), PENDIENTES, pagina);
    }

    public Chofer buscar(Long id) {
        return choferRepositorio.findById(id).orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe ese chofer"));
    }

    public FormularioChofer formularioDe(Long id) {
        Chofer chofer = buscar(id);
        FormularioChofer formulario = new FormularioChofer();
        formulario.setId(chofer.getId());
        formulario.setDni(chofer.getDni());
        formulario.setNombres(chofer.getNombres());
        formulario.setApellidos(chofer.getApellidos());
        formulario.setLicenciaCategoria(chofer.getLicenciaCategoria());
        formulario.setLicenciaVence(chofer.getLicenciaVence());
        formulario.setCelular(chofer.getCelular());
        return formulario;
    }

    @Transactional
    public void guardar(FormularioChofer formulario) {
        String dni = formulario.getDni().trim();
        boolean repetido = formulario.getId() == null
                ? choferRepositorio.existsByDni(dni)
                : choferRepositorio.existsByDniAndIdNot(dni, formulario.getId());
        if (repetido) {
            throw new ReglaNegocioExcepcion("Ya existe un chofer con el DNI " + dni);
        }
        Chofer chofer = formulario.getId() == null ? new Chofer() : buscar(formulario.getId());
        chofer.setDni(dni);
        chofer.setNombres(formulario.getNombres().trim());
        chofer.setApellidos(formulario.getApellidos().trim());
        chofer.setLicenciaCategoria(formulario.getLicenciaCategoria());
        chofer.setLicenciaVence(formulario.getLicenciaVence());
        chofer.setCelular(formulario.getCelular());
        if (chofer.getId() == null) {
            chofer.setActivo(true);
        }
        choferRepositorio.save(chofer);
    }

    // Eliminación lógica: no se desactiva un chofer con viajes futuros (como principal o relevo)
    @Transactional
    public void desactivar(Long id) {
        Chofer chofer = buscar(id);
        long futuros = viajeRepositorio.contarFuturosDeChofer(id, LocalDateTime.now(), PENDIENTES);
        if (futuros > 0) {
            throw new ReglaNegocioExcepcion("Este chofer tiene " + futuros + (futuros == 1 ? " viaje programado" : " viajes programados")
                    + ". Reasígnalos antes de desactivarlo.");
        }
        chofer.setActivo(false);
        choferRepositorio.save(chofer);
    }

    @Transactional
    public void activar(Long id) {
        Chofer chofer = buscar(id);
        chofer.setActivo(true);
        choferRepositorio.save(chofer);
    }
}
