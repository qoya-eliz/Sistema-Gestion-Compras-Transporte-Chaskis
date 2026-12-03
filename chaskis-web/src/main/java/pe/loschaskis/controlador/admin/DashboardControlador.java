package pe.loschaskis.controlador.admin;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pe.loschaskis.dto.SerieGraficoDto;
import pe.loschaskis.servicio.DashboardServicio;

// C1 Dashboard: indicadores, 3 gráficos, próximas salidas y alertas
@Controller
public class DashboardControlador {

    private final DashboardServicio dashboardServicio;

    public DashboardControlador(DashboardServicio dashboardServicio) {
        this.dashboardServicio = dashboardServicio;
    }

    @GetMapping({"/admin", "/admin/dashboard"})
    public String mostrarDashboard(Model model) {
        model.addAttribute("indicadores", dashboardServicio.indicadores());
        // Listas para Chart.js (se leen en la vista con th:inline="javascript")
        SerieGraficoDto ingresos = dashboardServicio.ingresosUltimosDias();
        model.addAttribute("ingresosEtiquetas", ingresos.getEtiquetas());
        model.addAttribute("ingresosValores", ingresos.getValores());
        SerieGraficoDto pagos = dashboardServicio.mediosDePagoDelMes();
        model.addAttribute("pagosEtiquetas", pagos.getEtiquetas());
        model.addAttribute("pagosValores", pagos.getValores());
        SerieGraficoDto ocupacion = dashboardServicio.ocupacionSemanal();
        model.addAttribute("ocupacionEtiquetas", ocupacion.getEtiquetas());
        model.addAttribute("ocupacionValores", ocupacion.getValores());
        model.addAttribute("proximas", dashboardServicio.proximasSalidas());
        model.addAttribute("alertas", dashboardServicio.alertas());
        return "admin/dashboard";
    }
}
