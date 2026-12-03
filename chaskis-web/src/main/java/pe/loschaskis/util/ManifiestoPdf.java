package pe.loschaskis.util;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Boleto;
import pe.loschaskis.modelo.Chofer;
import pe.loschaskis.modelo.Viaje;

// Manifiesto de pasajeros de una salida
public final class ManifiestoPdf {

    private static final Color AZUL = new Color(0x0D, 0x1B, 0x2A);
    private static final Font TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, AZUL);
    private static final Font NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);
    private static final Font NEGRITA = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.DARK_GRAY);
    private static final Font ENCABEZADO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, Color.WHITE);

    private ManifiestoPdf() {
    }

    public static byte[] generar(Viaje viaje, List<Boleto> boletos) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document documento = new Document(PageSize.A4.rotate(), 30, 30, 30, 30);
        try {
            PdfWriter.getInstance(documento, salida);
            documento.open();
            String ruta = viaje.getRuta().getTerminalOrigen().getCiudad() + " → " + viaje.getRuta().getTerminalDestino().getCiudad();
            documento.add(new Paragraph("Los Chaskis · Manifiesto de pasajeros", TITULO));
            documento.add(new Paragraph(ruta + " · " + FormatoUtil.fechaHora(viaje.getSalida())
                    + " · " + FormatoUtil.nombreServicio(viaje.getServicio().getNombre()), NEGRITA));

            PdfPTable datos = new PdfPTable(2);
            datos.setWidthPercentage(100);
            datos.setSpacingBefore(8);
            datos.setSpacingAfter(8);
            dato(datos, "Bus", viaje.getBus().getPlaca() + " · " + viaje.getBus().getMarca() + " " + viaje.getBus().getModelo());
            dato(datos, "Chofer principal", nombre(viaje.getChoferPrincipal()));
            dato(datos, "Chofer de relevo", nombre(viaje.getChoferRelevo()));
            dato(datos, "Salida real", viaje.getSalidaReal() == null ? "Aún no registrada" : FormatoUtil.fechaHora(viaje.getSalidaReal()));
            documento.add(datos);

            PdfPTable tabla = new PdfPTable(new float[] {1, 3.2f, 3.5f, 2.4f, 1.8f, 3});
            tabla.setWidthPercentage(100);
            for (String titulo : new String[] {"Asiento", "Código de boleto", "Pasajero", "Documento", "Estado", "Marcado por"}) {
                PdfPCell celda = new PdfPCell(new Phrase(titulo, ENCABEZADO));
                celda.setBackgroundColor(AZUL);
                celda.setPadding(4);
                tabla.addCell(celda);
            }
            for (Boleto b : boletos) {
                celda(tabla, String.valueOf(b.getNumeroAsiento()));
                celda(tabla, b.getCodigo());
                celda(tabla, b.getNombres() + " " + b.getApellidos());
                celda(tabla, b.getTipoDocumento().getEtiqueta() + " " + b.getNumeroDocumento());
                celda(tabla, b.getEstadoEmbarque().getEtiqueta());
                celda(tabla, b.getMarcadoEn() == null ? "—" : (b.getMarcadoPor() == null ? "Sistema"
                        : b.getMarcadoPor().getNombres().split("\\s+")[0] + " " + b.getMarcadoPor().getApellidos().split("\\s+")[0])
                        + " · " + b.getMarcadoEn().toLocalTime().withSecond(0).withNano(0));
            }
            documento.add(tabla);
            documento.close();
        } catch (DocumentException e) {
            throw new ReglaNegocioExcepcion("No se pudo generar el manifiesto");
        }
        return salida.toByteArray();
    }

    private static String nombre(Chofer chofer) {
        return chofer.getNombres() + " " + chofer.getApellidos();
    }

    private static void dato(PdfPTable tabla, String etiqueta, String valor) {
        Phrase frase = new Phrase();
        frase.add(new com.lowagie.text.Chunk(etiqueta + ": ", NEGRITA));
        frase.add(new com.lowagie.text.Chunk(valor, NORMAL));
        PdfPCell celda = new PdfPCell(frase);
        celda.setBorder(Rectangle.NO_BORDER);
        tabla.addCell(celda);
    }

    private static void celda(PdfPTable tabla, String texto) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, NORMAL));
        celda.setPadding(3);
        celda.setBorderColor(Color.LIGHT_GRAY);
        tabla.addCell(celda);
    }
}
