package pe.loschaskis.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Contadores de códigos de venta y series
@Entity
@Table(name = "correlativo")
public class Correlativo {

    @Id
    @Column(length = 20)
    private String clave;

    @Column(nullable = false)
    private Integer ultimoValor;

    public Correlativo() {
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public Integer getUltimoValor() {
        return ultimoValor;
    }

    public void setUltimoValor(Integer ultimoValor) {
        this.ultimoValor = ultimoValor;
    }
}
