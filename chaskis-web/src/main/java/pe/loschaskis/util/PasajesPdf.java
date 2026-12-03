package pe.loschaskis.util;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Boleto;
import pe.loschaskis.modelo.Venta;
import pe.loschaskis.modelo.Viaje;

// PDF de pasajes: una página por pasajero, con el QR del código de boleto
public final class PasajesPdf {

    private static final Color AZUL = new Color(0x0D, 0x1B, 0x2A);
    private static final Color DORADO = new Color(0xD4, 0xAF, 0x37);
    private static final Font MARCA = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, DORADO);
    private static final Font TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, AZUL);
    private static final Font ETIQUETA = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY);
    private static final Font VALOR = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.DARK_GRAY);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM yyyy, HH:mm", Locale.forLanguageTag("es-PE"));

    private PasajesPdf() {
    }

    public static byte[] generar(Venta venta, List<Boleto> boletos) {
        Viaje viaje = venta.getViaje();
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document documento = new Document(PageSize.A4, 40, 40, 40, 40);
        try {
            PdfWriter.getInstance(documento, salida);
            documento.open();
            boolean primero = true;
            for (Boleto boleto : boletos) {
                if (!primero) {
                    documento.newPage();
                }
                primero = false;
                escribirPasaje(documento, venta, viaje, boleto);
            }
            documento.close();
        } catch (DocumentException e) {
            throw new ReglaNegocioExcepcion("No se pudo generar el PDF de pasajes");
        }
        return salida.toByteArray();
    }

    private static void escribirPasaje(Document documento, Venta venta, Viaje viaje, Boleto boleto) throws DocumentException {
        // Franja azul con la marca
        PdfPTable cabecera = new PdfPTable(1);
        cabecera.setWidthPercentage(100);
        PdfPCell marca = new PdfPCell(new Phrase("Los Chaskis", MARCA));
        marca.setBackgroundColor(AZUL);
        marca.setPadding(14);
        marca.setBorder(Rectangle.NO_BORDER);
        cabecera.addCell(marca);
        documento.add(cabecera);

        Paragraph titulo = new Paragraph("Pasaje de viaje", TITULO);
        titulo.setSpacingBefore(14);
        titulo.setSpacingAfter(10);
        documento.add(titulo);

        PdfPTable datos = new PdfPTable(2);
        datos.setWidthPercentage(100);
        fila(datos, "Código de reserva", venta.getCodigo());
        fila(datos, "Código de boleto", boleto.getCodigo());
        fila(datos, "Pasajero", boleto.getNombres() + " " + boleto.getApellidos());
        fila(datos, "Documento", boleto.getTipoDocumento().getEtiqueta() + " " + boleto.getNumeroDocumento());
        String ruta = viaje.getRuta().getTerminalOrigen().getCiudad() + " → " + viaje.getRuta().getTerminalDestino().getCiudad();
        fila(datos, "Ruta", ruta);
        fila(datos, "Salida", FECHA.format(viaje.getSalida()));
        fila(datos, "Terminal de embarque", viaje.getRuta().getTerminalOrigen().getNombre() + ". "
                + viaje.getRuta().getTerminalOrigen().getDireccion());
        fila(datos, "Servicio", FormatoUtil.nombreServicio(viaje.getServicio().getNombre()) + " · "
                + viaje.getServicio().getAnguloAsiento() + "°");
        fila(datos, "Asiento", String.valueOf(boleto.getNumeroAsiento()));
        fila(datos, "Precio", FormatoUtil.soles(boleto.getPrecio()));
        documento.add(datos);

        Image qr = crearQr(boleto.getCodigo());
        qr.setAlignment(Element.ALIGN_CENTER);
        qr.setSpacingBefore(18);
        documento.add(qr);
        Paragraph leyenda = new Paragraph("Muestra este código al embarcar · " + boleto.getCodigo(), ETIQUETA);
        leyenda.setAlignment(Element.ALIGN_CENTER);
        documento.add(leyenda);
        Paragraph aviso = new Paragraph("Llega 45 minutos antes y lleva el documento original. Los pasajes no tienen devolución.", ETIQUETA);
        aviso.setAlignment(Element.ALIGN_CENTER);
        aviso.setSpacingBefore(8);
        documento.add(aviso);
    }

    private static void fila(PdfPTable tabla, String etiqueta, String valor) {
        PdfPCell izquierda = new PdfPCell(new Phrase(etiqueta, ETIQUETA));
        izquierda.setBorder(Rectangle.BOTTOM);
        izquierda.setBorderColor(Color.LIGHT_GRAY);
        izquierda.setPadding(6);
        PdfPCell derecha = new PdfPCell(new Phrase(valor, VALOR));
        derecha.setBorder(Rectangle.BOTTOM);
        derecha.setBorderColor(Color.LIGHT_GRAY);
        derecha.setPadding(6);
        tabla.addCell(izquierda);
        tabla.addCell(derecha);
    }

    private static Image crearQr(String contenido) {
        try {
            BitMatrix matriz = new QRCodeWriter().encode(contenido, BarcodeFormat.QR_CODE, 220, 220,
                    java.util.Map.of(EncodeHintType.MARGIN, 1));
            ByteArrayOutputStream png = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matriz, "PNG", png);
            return Image.getInstance(png.toByteArray());
        } catch (Exception e) {
            throw new ReglaNegocioExcepcion("No se pudo generar el código QR");
        }
    }
}
