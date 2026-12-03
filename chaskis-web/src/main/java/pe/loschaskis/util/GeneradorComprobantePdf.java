package pe.loschaskis.util;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import pe.loschaskis.configuracion.PropiedadesEmpresa;
import pe.loschaskis.modelo.Boleto;
import pe.loschaskis.modelo.Comprobante;
import pe.loschaskis.modelo.Venta;
import pe.loschaskis.modelo.enumeracion.TipoComprobante;

// Boleta o factura de una venta, con el IGV desglosado (la usan el panel y, luego, el portal)
public final class GeneradorComprobantePdf {

    private static final Color AZUL = new Color(0x0D, 0x1B, 0x2A);
    private static final Color DORADO = new Color(0xD4, 0xAF, 0x37);
    private static final Font NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);
    private static final Font NEGRITA = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, AZUL);
    private static final Font ENCABEZADO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);

    private GeneradorComprobantePdf() {
    }

    public static byte[] generar(Venta venta, Comprobante comprobante, List<Boleto> boletos, PropiedadesEmpresa empresa) {
        Document documento = new Document(PageSize.A4, 40, 40, 40, 40);
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            PdfWriter.getInstance(documento, salida);
            documento.open();
            agregarCabecera(documento, comprobante, empresa);
            agregarCliente(documento, venta, comprobante);
            agregarDetalle(documento, boletos);
            agregarTotales(documento, comprobante);
            Paragraph pie = new Paragraph("Representación impresa del comprobante. Los precios incluyen IGV (18 %). "
                    + "Pasajes sin devolución; reprogramación por fuerza mayor.", FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY));
            pie.setSpacingBefore(24);
            documento.add(pie);
            documento.close();
        } catch (DocumentException e) {
            throw new IllegalStateException("No se pudo crear el comprobante", e);
        }
        return salida.toByteArray();
    }

    // Datos de la empresa a la izquierda y el recuadro con el tipo y número a la derecha
    private static void agregarCabecera(Document documento, Comprobante comprobante, PropiedadesEmpresa empresa)
            throws DocumentException {
        PdfPTable cabecera = new PdfPTable(new float[] {3, 2});
        cabecera.setWidthPercentage(100);

        PdfPCell datos = sinBorde();
        datos.addElement(new Paragraph("Los Chaskis", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, DORADO)));
        datos.addElement(new Paragraph(empresa.getRazonSocial(), NEGRITA));
        datos.addElement(new Paragraph(empresa.getDireccion(), NORMAL));
        cabecera.addCell(datos);

        PdfPCell recuadro = new PdfPCell();
        recuadro.setBorderColor(AZUL);
        recuadro.setBorderWidth(1.5f);
        recuadro.setPadding(8);
        Paragraph ruc = new Paragraph("R.U.C. " + empresa.getRuc(), NEGRITA);
        ruc.setAlignment(Element.ALIGN_CENTER);
        recuadro.addElement(ruc);
        String titulo = comprobante.getTipo() == TipoComprobante.FACTURA ? "FACTURA ELECTRÓNICA" : "BOLETA DE VENTA ELECTRÓNICA";
        Paragraph tipo = new Paragraph(titulo, NEGRITA);
        tipo.setAlignment(Element.ALIGN_CENTER);
        recuadro.addElement(tipo);
        Paragraph numero = new Paragraph(comprobante.getSerie() + "-" + String.format("%06d", comprobante.getNumero()),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, AZUL));
        numero.setAlignment(Element.ALIGN_CENTER);
        recuadro.addElement(numero);
        cabecera.addCell(recuadro);
        documento.add(cabecera);
    }

    private static void agregarCliente(Document documento, Venta venta, Comprobante comprobante) throws DocumentException {
        PdfPTable tabla = new PdfPTable(new float[] {1, 3});
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(16);
        fila(tabla, "Cliente", comprobante.getNombreCliente());
        fila(tabla, comprobante.getTipoDocumentoCliente(), comprobante.getDocumentoCliente());
        if (comprobante.getDireccionFiscal() != null && !comprobante.getDireccionFiscal().isBlank()) {
            fila(tabla, "Dirección", comprobante.getDireccionFiscal());
        }
        fila(tabla, "Fecha de emisión", FormatoUtil.fechaHora(comprobante.getEmitidoEn()));
        fila(tabla, "Compra", venta.getCodigo() + " · " + venta.getMetodoPago().getEtiqueta());
        fila(tabla, "Viaje", venta.getViaje().getRuta().getTerminalOrigen().getCiudad() + " → "
                + venta.getViaje().getRuta().getTerminalDestino().getCiudad() + " · "
                + FormatoUtil.fechaHora(venta.getViaje().getSalida()));
        documento.add(tabla);
    }

    private static void agregarDetalle(Document documento, List<Boleto> boletos) throws DocumentException {
        PdfPTable tabla = new PdfPTable(new float[] {5, 1});
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(16);
        for (String titulo : new String[] {"Descripción", "Importe"}) {
            PdfPCell celda = new PdfPCell(new Phrase(titulo, ENCABEZADO));
            celda.setBackgroundColor(AZUL);
            celda.setPadding(5);
            tabla.addCell(celda);
        }
        for (Boleto boleto : boletos) {
            PdfPCell descripcion = new PdfPCell(new Phrase("Pasaje " + boleto.getViaje().getRuta().getCodigo()
                    + " · Asiento " + boleto.getNumeroAsiento() + " · " + boleto.getNombres() + " "
                    + boleto.getApellidos() + " (" + boleto.getCodigo() + ")", NORMAL));
            descripcion.setPadding(4);
            tabla.addCell(descripcion);
            PdfPCell importe = new PdfPCell(new Phrase(FormatoUtil.soles(boleto.getPrecio()), NORMAL));
            importe.setPadding(4);
            importe.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tabla.addCell(importe);
        }
        documento.add(tabla);
    }

    private static void agregarTotales(Document documento, Comprobante comprobante) throws DocumentException {
        PdfPTable tabla = new PdfPTable(new float[] {3, 2});
        tabla.setWidthPercentage(40);
        tabla.setHorizontalAlignment(Element.ALIGN_RIGHT);
        tabla.setSpacingBefore(10);
        total(tabla, "Op. gravada", FormatoUtil.soles(comprobante.getSubtotal()));
        total(tabla, "IGV (18 %)", FormatoUtil.soles(comprobante.getIgv()));
        total(tabla, "Total", FormatoUtil.soles(comprobante.getTotal()));
        documento.add(tabla);
    }

    private static void fila(PdfPTable tabla, String etiqueta, String valor) {
        PdfPCell izquierda = sinBorde();
        izquierda.addElement(new Phrase(etiqueta, NEGRITA));
        tabla.addCell(izquierda);
        PdfPCell derecha = sinBorde();
        derecha.addElement(new Phrase(valor == null ? "" : valor, NORMAL));
        tabla.addCell(derecha);
    }

    private static void total(PdfPTable tabla, String etiqueta, String valor) {
        PdfPCell izquierda = sinBorde();
        izquierda.addElement(new Phrase(etiqueta, NEGRITA));
        tabla.addCell(izquierda);
        PdfPCell derecha = sinBorde();
        derecha.setHorizontalAlignment(Element.ALIGN_RIGHT);
        derecha.addElement(new Phrase(valor, NEGRITA));
        tabla.addCell(derecha);
    }

    private static PdfPCell sinBorde() {
        PdfPCell celda = new PdfPCell();
        celda.setBorder(Rectangle.NO_BORDER);
        celda.setPadding(3);
        return celda;
    }
}
