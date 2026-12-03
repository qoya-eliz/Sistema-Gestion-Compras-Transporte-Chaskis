package pe.loschaskis.dto;

// Respuesta de la consulta de DNI o RUC que ve el navegador
public class ConsultaDocumentoDto {

    // ENCONTRADO: hay datos. NO_ENCONTRADO: el número no existe. NO_DISPONIBLE: falló la consulta
    public enum Estado {
        ENCONTRADO, NO_ENCONTRADO, NO_DISPONIBLE
    }

    private Estado estado;
    private String nombres;
    private String apellidos;
    private String razonSocial;
    private String direccion;

    public ConsultaDocumentoDto() {
    }

    public ConsultaDocumentoDto(Estado estado) {
        this.estado = estado;
    }

    // Resultado de un DNI encontrado
    public static ConsultaDocumentoDto persona(String nombres, String apellidos) {
        ConsultaDocumentoDto dto = new ConsultaDocumentoDto(Estado.ENCONTRADO);
        dto.nombres = nombres;
        dto.apellidos = apellidos;
        return dto;
    }

    // Resultado de un RUC encontrado
    public static ConsultaDocumentoDto empresa(String razonSocial, String direccion) {
        ConsultaDocumentoDto dto = new ConsultaDocumentoDto(Estado.ENCONTRADO);
        dto.razonSocial = razonSocial;
        dto.direccion = direccion;
        return dto;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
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
