package pe.loschaskis.util;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

// Una sola clase para todos los listados en PDF del sistema
public class GeneradorPdf {

    private static final Color AZUL = new Color(0x0D, 0x1B, 0x2A);
    private static final Color DORADO = new Color(0xD4, 0xAF, 0x37);
    private static final Color FILA_ALTERNA = new Color(0xF1, 0xEF, 0xE8);
    private static final Font LETRA_TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, AZUL);
    private static final Font LETRA_SUBTITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, AZUL);
    private static final Font LETRA_NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, Color.DARK_GRAY);
    private static final Font LETRA_ENCABEZADO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, Color.WHITE);
    private static final Font LETRA_CHICA = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY);

    private final String titulo;
    private final String generadoPor;
    private final String filtros;
    // Cada bloque se agrega en orden: subtítulo, tabla, totales o texto
    private final List<Object[]> bloques = new ArrayList<>();
    private int maximoColumnas = 0;

    public GeneradorPdf(String titulo, String generadoPor, String filtros) {
        this.titulo = titulo;
        this.generadoPor = generadoPor;
        this.filtros = filtros;
    }

    // Tabla con encabezado azul y filas alternadas; el subtítulo es opcional
    public GeneradorPdf tabla(String subtitulo, List<String> columnas, List<List<String>> filas) {
        // Se guarda una copia: quien llama puede reutilizar su lista
        bloques.add(new Object[] {"tabla", subtitulo, new ArrayList<>(columnas), new ArrayList<>(filas)});
        maximoColumnas = Math.max(maximoColumnas, columnas.size());
        return this;
    }

    // Pares «etiqueta, valor» al final de una tabla (cantidad, total, IGV…)
    public GeneradorPdf totales(List<String[]> pares) {
        bloques.add(new Object[] {"totales", pares});
        return this;
    }

    public GeneradorPdf texto(String contenido) {
        bloques.add(new Object[] {"texto", contenido});
        return this;
    }

    public byte[] generar() {
        boolean ancho = maximoColumnas > 6;
        Document documento = new Document(ancho ? PageSize.A4.rotate() : PageSize.A4, 36, 36, 36, 52);
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            PdfWriter escritor = PdfWriter.getInstance(documento, salida);
            escritor.setPageEvent(new PieDePagina());
            documento.open();
            agregarEncabezado(documento);
            for (Object[] bloque : bloques) {
                switch ((String) bloque[0]) {
                    case "tabla" -> agregarTabla(documento, (String) bloque[1], castColumnas(bloque[2]), castFilas(bloque[3]));
                    case "totales" -> agregarTotales(documento, castPares(bloque[1]));
                    default -> documento.add(new Paragraph((String) bloque[1], LETRA_NORMAL));
                }
            }
            documento.close();
        } catch (DocumentException e) {
            throw new IllegalStateException("No se pudo crear el PDF", e);
        }
        return salida.toByteArray();
    }

    // Respuesta HTTP que abre el PDF en la pestaña del navegador
    public static ResponseEntity<byte[]> respuesta(byte[] contenido, String nombreArchivo) {
        HttpHeaders cabecera = new HttpHeaders();
        cabecera.setContentType(MediaType.APPLICATION_PDF);
        cabecera.setContentDisposition(ContentDisposition.inline()
                .filename(URLEncoder.encode(nombreArchivo, StandardCharsets.UTF_8)).build());
        return ResponseEntity.ok().headers(cabecera).body(contenido);
    }

    // ---------- Partes del documento ----------

    private void agregarEncabezado(Document documento) throws DocumentException {
        PdfPTable cabecera = new PdfPTable(new float[] {1, 2});
        cabecera.setWidthPercentage(100);

        PdfPCell izquierda = celdaSinBorde();
        izquierda.addElement(logo());
        cabecera.addCell(izquierda);

        PdfPCell derecha = celdaSinBorde();
        Paragraph nombre = new Paragraph(titulo, LETRA_TITULO);
        nombre.setAlignment(Element.ALIGN_RIGHT);
        derecha.addElement(nombre);
        Paragraph meta = new Paragraph("Generado el " + FormatoUtil.fechaHora(LocalDateTime.now())
                + " por " + generadoPor, LETRA_CHICA);
        meta.setAlignment(Element.ALIGN_RIGHT);
        derecha.addElement(meta);
        cabecera.addCell(derecha);
        documento.add(cabecera);

        // Línea dorada y filtros aplicados
        PdfPTable linea = new PdfPTable(1);
        linea.setWidthPercentage(100);
        PdfPCell raya = new PdfPCell(new Phrase(" ", LETRA_CHICA));
        raya.setBorder(Rectangle.BOTTOM);
        raya.setBorderColorBottom(DORADO);
        raya.setBorderWidthBottom(2);
        linea.addCell(raya);
        documento.add(linea);

        if (filtros != null && !filtros.isBlank()) {
            Paragraph texto = new Paragraph("Filtros: " + filtros, LETRA_NORMAL);
            texto.setSpacingBefore(6);
            documento.add(texto);
        }
        documento.add(new Paragraph(" ", LETRA_CHICA));
    }

    // Logo del sistema; si el archivo todavía no existe se escribe el nombre
    private Element logo() {
        try (InputStream entrada = new ClassPathResource("static/img/logo-color.png").getInputStream()) {
            Image imagen = Image.getInstance(entrada.readAllBytes());
            imagen.scaleToFit(120, 40);
            return imagen;
        } catch (Exception e) {
            return new Paragraph("Los Chaskis", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, DORADO));
        }
    }

    private void agregarTabla(Document documento, String subtitulo, List<String> columnas,
                              List<List<String>> filas) throws DocumentException {
        if (subtitulo != null && !subtitulo.isBlank()) {
            Paragraph encabezado = new Paragraph(subtitulo, LETRA_SUBTITULO);
            encabezado.setSpacingBefore(10);
            encabezado.setSpacingAfter(4);
            documento.add(encabezado);
        }
        PdfPTable tabla = new PdfPTable(columnas.size());
        tabla.setWidthPercentage(100);
        tabla.setHeaderRows(1);
        for (String columna : columnas) {
            PdfPCell celda = new PdfPCell(new Phrase(columna, LETRA_ENCABEZADO));
            celda.setBackgroundColor(AZUL);
            celda.setPadding(5);
            celda.setBorderColor(AZUL);
            tabla.addCell(celda);
        }
        if (filas.isEmpty()) {
            PdfPCell vacia = new PdfPCell(new Phrase("Sin datos para los filtros elegidos", LETRA_NORMAL));
            vacia.setColspan(columnas.size());
            vacia.setPadding(6);
            tabla.addCell(vacia);
        }
        int numero = 0;
        for (List<String> fila : filas) {
            for (String valor : fila) {
                PdfPCell celda = new PdfPCell(new Phrase(valor == null ? "" : valor, LETRA_NORMAL));
                celda.setPadding(4);
                celda.setBorderColor(new Color(0xDD, 0xDA, 0xD0));
                if (numero % 2 == 1) {
                    celda.setBackgroundColor(FILA_ALTERNA);
                }
                tabla.addCell(celda);
            }
            numero++;
        }
        documento.add(tabla);
    }

    private void agregarTotales(Document documento, List<String[]> pares) throws DocumentException {
        PdfPTable tabla = new PdfPTable(new float[] {3, 1.5f});
        tabla.setWidthPercentage(40);
        tabla.setHorizontalAlignment(Element.ALIGN_RIGHT);
        tabla.setSpacingBefore(6);
        Font negrita = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, AZUL);
        for (String[] par : pares) {
            PdfPCell etiqueta = new PdfPCell(new Phrase(par[0], negrita));
            etiqueta.setBorder(Rectangle.NO_BORDER);
            tabla.addCell(etiqueta);
            PdfPCell valor = new PdfPCell(new Phrase(par[1], negrita));
            valor.setBorder(Rectangle.NO_BORDER);
            valor.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tabla.addCell(valor);
        }
        documento.add(tabla);
    }

    private PdfPCell celdaSinBorde() {
        PdfPCell celda = new PdfPCell();
        celda.setBorder(Rectangle.NO_BORDER);
        return celda;
    }

    @SuppressWarnings("unchecked")
    private List<String> castColumnas(Object valor) {
        return (List<String>) valor;
    }

    @SuppressWarnings("unchecked")
    private List<List<String>> castFilas(Object valor) {
        return (List<List<String>>) valor;
    }

    @SuppressWarnings("unchecked")
    private List<String[]> castPares(Object valor) {
        return (List<String[]>) valor;
    }

    // Pie de cada página: «Página X de Y»
    private static class PieDePagina extends PdfPageEventHelper {

        private PdfTemplate totalPaginas;
        private BaseFont letra;

        @Override
        public void onOpenDocument(PdfWriter escritor, Document documento) {
            try {
                letra = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, false);
                totalPaginas = escritor.getDirectContent().createTemplate(30, 12);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }

        @Override
        public void onEndPage(PdfWriter escritor, Document documento) {
            PdfContentByte lienzo = escritor.getDirectContent();
            float y = documento.bottom() - 22;
            lienzo.setColorStroke(DORADO);
            lienzo.moveTo(documento.left(), y + 12);
            lienzo.lineTo(documento.right(), y + 12);
            lienzo.stroke();

            lienzo.beginText();
            lienzo.setFontAndSize(letra, 8);
            lienzo.setColorFill(Color.GRAY);
            lienzo.setTextMatrix(documento.left(), y);
            lienzo.showText("Los Chaskis S.A.C. · Documento generado por el sistema");
            String texto = "Página " + escritor.getPageNumber() + " de ";
            float ancho = letra.getWidthPoint(texto, 8);
            lienzo.setTextMatrix(documento.right() - ancho - 14, y);
            lienzo.showText(texto);
            lienzo.endText();
            lienzo.addTemplate(totalPaginas, documento.right() - 14, y);
        }

        @Override
        public void onCloseDocument(PdfWriter escritor, Document documento) {
            totalPaginas.beginText();
            totalPaginas.setFontAndSize(letra, 8);
            totalPaginas.setColorFill(Color.GRAY);
            totalPaginas.setTextMatrix(0, 0);
            totalPaginas.showText(String.valueOf(escritor.getPageNumber() - 1));
            totalPaginas.endText();
        }
    }
}
