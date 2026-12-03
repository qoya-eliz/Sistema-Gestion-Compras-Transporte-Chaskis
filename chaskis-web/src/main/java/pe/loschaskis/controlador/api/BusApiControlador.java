package pe.loschaskis.controlador.api;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import jakarta.validation.groups.Default;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.loschaskis.dto.BusDto;
import pe.loschaskis.dto.FormularioBus;
import pe.loschaskis.excepcion.ManejadorErroresApi;
import pe.loschaskis.modelo.Bus;
import pe.loschaskis.modelo.Servicio;
import pe.loschaskis.repositorio.ServicioRepositorio;
import pe.loschaskis.servicio.BusServicio;

// CRUD REST de buses: usa el mismo BusServicio que el panel
@RestController
@RequestMapping("/api/buses")
public class BusApiControlador {

    private final BusServicio busServicio;
    private final ServicioRepositorio servicioRepositorio;

    public BusApiControlador(BusServicio busServicio, ServicioRepositorio servicioRepositorio) {
        this.busServicio = busServicio;
        this.servicioRepositorio = servicioRepositorio;
    }

    // Solo activos; con ?todos=true también los inactivos
    @GetMapping("/listar")
    public List<BusDto> listar(@RequestParam(defaultValue = "false") boolean todos) {
        return busServicio.listar(null, null, todos ? null : true, Pageable.unpaged()).getContent().stream()
                .map(b -> new BusDto(b.getId(), b.getPlaca(), b.getServicio(), b.getMarca(), b.getModelo(),
                        b.getAnio(), b.getCapacidad(), b.getEstado(), b.isActivo()))
                .toList();
    }

    @GetMapping("/busca/{placa}")
    public BusDto busca(@PathVariable String placa) {
        return aDto(busServicio.buscarPorPlaca(placa));
    }

    @PostMapping("/save")
    public ResponseEntity<?> save(@RequestBody @Validated({Default.class, BusDto.Creacion.class}) BusDto bus,
                                  BindingResult resultado) {
        Servicio servicio = null;
        if (bus.servicio() != null && !bus.servicio().isBlank()) {
            servicio = servicioRepositorio.findByNombreIgnoreCase(bus.servicio().trim()).orElse(null);
            if (servicio == null) {
                resultado.rejectValue("servicio", "invalido", "Ese servicio no existe");
            }
        }
        validarAnio(bus.anio(), resultado);
        if (resultado.hasErrors()) {
            return ManejadorErroresApi.erroresDe(resultado);
        }
        FormularioBus formulario = new FormularioBus();
        formulario.setPlaca(bus.placa());
        formulario.setServicioId(servicio.getId());
        formulario.setMarca(bus.marca());
        formulario.setModelo(bus.modelo());
        formulario.setAnio(bus.anio());
        formulario.setEstado(bus.estado());
        return ResponseEntity.status(HttpStatus.CREATED).body(aDto(busServicio.guardar(formulario)));
    }

    // Cambia marca, modelo, año y estado; la placa y el servicio no se tocan
    @PutMapping("/actualiza/{id}")
    public ResponseEntity<?> actualiza(@PathVariable Long id, @RequestBody @Validated BusDto bus,
                                       BindingResult resultado) {
        Bus actual = busServicio.buscar(id);
        validarAnio(bus.anio(), resultado);
        if (resultado.hasErrors()) {
            return ManejadorErroresApi.erroresDe(resultado);
        }
        FormularioBus formulario = busServicio.formularioDe(id);
        formulario.setMarca(bus.marca());
        formulario.setModelo(bus.modelo());
        formulario.setAnio(bus.anio());
        formulario.setEstado(bus.estado());
        return ResponseEntity.ok(aDto(busServicio.guardar(formulario)));
    }

    // Eliminación lógica
    @DeleteMapping("/anula/{id}")
    public Map<String, String> anula(@PathVariable Long id) {
        Bus bus = busServicio.buscar(id);
        busServicio.desactivar(id);
        return Map.of("mensaje", "Bus " + bus.getPlaca() + " desactivado");
    }

    // El año va de 2010 al año que viene (error 400, no 409)
    private void validarAnio(Integer anio, BindingResult resultado) {
        int maximo = LocalDate.now().getYear() + 1;
        if (anio != null && (anio < 2010 || anio > maximo) && !resultado.hasFieldErrors("anio")) {
            resultado.rejectValue("anio", "rango", "El año debe estar entre 2010 y " + maximo);
        }
    }

    private BusDto aDto(Bus bus) {
        return new BusDto(bus.getId(), bus.getPlaca(), bus.getServicio().getNombre(), bus.getMarca(),
                bus.getModelo(), bus.getAnio(), bus.getServicio().getCapacidad(), bus.getEstado(), bus.isActivo());
    }
}
