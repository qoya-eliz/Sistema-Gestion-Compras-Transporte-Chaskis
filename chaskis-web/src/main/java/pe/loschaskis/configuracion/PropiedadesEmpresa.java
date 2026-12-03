package pe.loschaskis.configuracion;

import org.springframework.boot.context.properties.ConfigurationProperties;

// Datos de la empresa que salen en los comprobantes
@ConfigurationProperties(prefix = "empresa")
public class PropiedadesEmpresa {

    private String ruc;
    private String razonSocial;
    private String direccion;

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String ruc) {
        this.ruc = ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
}
