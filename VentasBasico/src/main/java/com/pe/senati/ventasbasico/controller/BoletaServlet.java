package com.pe.senati.ventasbasico.controller;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.Locale;

import com.pe.senati.ventasbasico.model.FilaBoleta;

/**
 * Genera una boleta de venta en PDF usando OpenPDF.
 * Soporta dos modos:
 *  - Multi-producto (POS): lee "boletaFilas" (List<FilaBoleta>) de la sesión.
 *  - Simple (ventas.xhtml): lee campos sueltos de la sesión.
 */
@WebServlet("/boleta.pdf")
public class BoletaServlet extends HttpServlet {

    private static final Color COLOR_PRIMARIO   = new Color(123, 44, 191);
    private static final Color COLOR_SECUNDARIO = new Color(245, 240, 255);
    private static final Color COLOR_TEXTO      = new Color(30, 30, 30);
    private static final Color COLOR_GRIS       = new Color(100, 100, 100);
    private static final Color COLOR_LINEA      = new Color(220, 210, 240);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/views/productos/lista.xhtml");
            return;
        }

        String clienteNombre    = texto(session.getAttribute("boletaClienteNombre"),    "Cliente");
        String clienteDocumento = texto(session.getAttribute("boletaClienteDocumento"), "");
        String usuario          = texto(session.getAttribute("boletaUsuario"),          "usuario");
        String fecha            = texto(session.getAttribute("boletaFecha"),            "Sin fecha");
        String numero           = texto(session.getAttribute("boletaNumero"),           String.valueOf(System.currentTimeMillis()));

        @SuppressWarnings("unchecked")
        List<FilaBoleta> filas = (List<FilaBoleta>) session.getAttribute("boletaFilas");

        byte[] pdf;
        if (filas != null && !filas.isEmpty()) {
            double total    = filas.stream().mapToDouble(FilaBoleta::getSubtotal).sum();
            double igv      = total * 0.18;
            double subtotal = total - igv;
            pdf = pdfMulti(numero, usuario, fecha, clienteNombre, clienteDocumento,
                    filas, subtotal, igv, total);
        } else {
            String producto       = texto(session.getAttribute("boletaProducto"),         "Producto");
            int    cantidad       = entero(session.getAttribute("boletaCantidad"),        0);
            double precioUnitario = decimal(session.getAttribute("boletaPrecioUnitario"), 0d);
            double total          = decimal(session.getAttribute("boletaTotal"),          0d);
            double igv            = total * 0.18;
            double subtotal       = total - igv;
            pdf = pdfSimple(numero, usuario, fecha, clienteNombre, clienteDocumento,
                    producto, cantidad, precioUnitario, subtotal, igv, total);
        }

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=\"boleta-" + numero + ".pdf\"");
        response.setContentLength(pdf.length);
        try (OutputStream out = response.getOutputStream()) {
            out.write(pdf);
            out.flush();
        }
    }

    // ── Boleta simple (ventas.xhtml) ──────────────────────────────────────────

    private byte[] pdfSimple(String numero, String usuario, String fecha,
                              String clienteNombre, String clienteDocumento,
                              String producto, int cantidad,
                              double precioUnitario, double subtotal,
                              double igv, double total) throws IOException {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(new Rectangle(PageSize.A5), 36, 36, 36, 36);
        PdfWriter.getInstance(doc, baos);
        doc.open();

        BaseFont bf     = BaseFont.createFont(BaseFont.HELVETICA,      BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
        BaseFont bfBold = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
        Font fTitulo    = new Font(bfBold, 20, Font.NORMAL, Color.WHITE);
        Font fSub       = new Font(bfBold, 10, Font.NORMAL, COLOR_PRIMARIO);
        Font fNormal    = new Font(bf,      9, Font.NORMAL, COLOR_TEXTO);
        Font fGris      = new Font(bf,      9, Font.NORMAL, COLOR_GRIS);
        Font fBold      = new Font(bfBold,  9, Font.NORMAL, COLOR_TEXTO);
        Font fBlanco    = new Font(bfBold,  9, Font.NORMAL, Color.WHITE);
        Font fTotal     = new Font(bfBold, 11, Font.NORMAL, COLOR_PRIMARIO);
        Font fNum       = new Font(bfBold, 10, Font.NORMAL, Color.WHITE);

        doc.add(cabecera(bf, fTitulo, fBlanco, fNum, numero, fecha));
        doc.add(new Paragraph("DATOS DEL CLIENTE", fSub));
        doc.add(linea());
        doc.add(datosCliente(fGris, fBold, fNormal, clienteNombre, clienteDocumento, usuario, fecha));
        doc.add(new Paragraph("DETALLE", fSub));
        doc.add(linea());

        PdfPTable t = tablaDetalle(fBlanco, fNormal, fBold);
        t.addCell(celda(producto,                    fNormal, Element.ALIGN_LEFT,   COLOR_SECUNDARIO));
        t.addCell(celda(String.valueOf(cantidad),     fNormal, Element.ALIGN_CENTER, COLOR_SECUNDARIO));
        t.addCell(celda("S/ " + fmt(precioUnitario), fNormal, Element.ALIGN_RIGHT,  COLOR_SECUNDARIO));
        t.addCell(celda("S/ " + fmt(precioUnitario * cantidad), fBold, Element.ALIGN_RIGHT, COLOR_SECUNDARIO));
        doc.add(t);

        doc.add(totales(fNormal, fTotal, subtotal, igv, total));
        doc.add(linea());
        doc.add(pie(fGris));
        doc.close();
        return baos.toByteArray();
    }

    // ── Boleta multi-producto (POS) ───────────────────────────────────────────

    private byte[] pdfMulti(String numero, String usuario, String fecha,
                             String clienteNombre, String clienteDocumento,
                             List<FilaBoleta> filas,
                             double subtotal, double igv, double total) throws IOException {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(new Rectangle(PageSize.A5), 36, 36, 36, 36);
        PdfWriter.getInstance(doc, baos);
        doc.open();

        BaseFont bf     = BaseFont.createFont(BaseFont.HELVETICA,      BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
        BaseFont bfBold = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
        Font fTitulo    = new Font(bfBold, 20, Font.NORMAL, Color.WHITE);
        Font fSub       = new Font(bfBold, 10, Font.NORMAL, COLOR_PRIMARIO);
        Font fNormal    = new Font(bf,      9, Font.NORMAL, COLOR_TEXTO);
        Font fGris      = new Font(bf,      9, Font.NORMAL, COLOR_GRIS);
        Font fBold      = new Font(bfBold,  9, Font.NORMAL, COLOR_TEXTO);
        Font fBlanco    = new Font(bfBold,  9, Font.NORMAL, Color.WHITE);
        Font fTotal     = new Font(bfBold, 11, Font.NORMAL, COLOR_PRIMARIO);
        Font fNum       = new Font(bfBold, 10, Font.NORMAL, Color.WHITE);

        doc.add(cabecera(bf, fTitulo, fBlanco, fNum, numero, fecha));
        doc.add(new Paragraph("DATOS DEL CLIENTE", fSub));
        doc.add(linea());
        doc.add(datosCliente(fGris, fBold, fNormal, clienteNombre, clienteDocumento, usuario, fecha));
        doc.add(new Paragraph("DETALLE", fSub));
        doc.add(linea());

        PdfPTable t = tablaDetalle(fBlanco, fNormal, fBold);
        for (FilaBoleta f : filas) {
            t.addCell(celda(f.getNombreProducto(),           fNormal, Element.ALIGN_LEFT,   COLOR_SECUNDARIO));
            t.addCell(celda(String.valueOf(f.getCantidad()), fNormal, Element.ALIGN_CENTER, COLOR_SECUNDARIO));
            t.addCell(celda("S/ " + fmt(f.getPrecioUnitario()), fNormal, Element.ALIGN_RIGHT, COLOR_SECUNDARIO));
            t.addCell(celda("S/ " + fmt(f.getSubtotal()),    fBold,   Element.ALIGN_RIGHT,  COLOR_SECUNDARIO));
        }
        doc.add(t);

        doc.add(totales(fNormal, fTotal, subtotal, igv, total));
        doc.add(linea());
        doc.add(pie(fGris));
        doc.close();
        return baos.toByteArray();
    }

    // ── Helpers de construcción ───────────────────────────────────────────────

    private PdfPTable cabecera(BaseFont bf, Font fTitulo, Font fBlanco, Font fNum,
                                String numero, String fecha) throws IOException {
        PdfPTable h = new PdfPTable(2);
        h.setWidthPercentage(100);
        h.setWidths(new float[]{60f, 40f});
        h.setSpacingAfter(12f);

        PdfPCell izq = new PdfPCell();
        izq.setBackgroundColor(COLOR_PRIMARIO);
        izq.setBorder(Rectangle.NO_BORDER);
        izq.setPadding(12f);
        Paragraph p = new Paragraph("VentasBasico", fTitulo);
        p.setSpacingAfter(2f);
        izq.addElement(p);
        izq.addElement(new Paragraph("Sistema de ventas SENATI",
                new Font(bf, 8, Font.NORMAL, new Color(220, 200, 255))));
        h.addCell(izq);

        PdfPCell der = new PdfPCell();
        der.setBackgroundColor(new Color(90, 20, 150));
        der.setBorder(Rectangle.NO_BORDER);
        der.setPadding(12f);
        der.setHorizontalAlignment(Element.ALIGN_RIGHT);
        der.addElement(new Paragraph("BOLETA DE VENTA", fBlanco));
        der.addElement(new Paragraph("N° " + numero, fNum));
        der.addElement(new Paragraph(fecha, new Font(bf, 8, Font.NORMAL, new Color(220, 200, 255))));
        h.addCell(der);
        return h;
    }

    private PdfPTable datosCliente(Font fGris, Font fBold, Font fNormal,
                                    String nombre, String documento,
                                    String usuario, String fecha) {
        PdfPTable t = new PdfPTable(4);
        t.setWidthPercentage(100);
        try { t.setWidths(new float[]{20f, 30f, 20f, 30f}); } catch (Exception ignored) {}
        t.setSpacingAfter(10f);
        t.addCell(lbl("Nombre:",       fGris));   t.addCell(val(nombre,    fBold));
        t.addCell(lbl("Documento:",    fGris));   t.addCell(val(documento, fBold));
        t.addCell(lbl("Atendido por:", fGris));   t.addCell(val(usuario,   fNormal));
        t.addCell(lbl("Fecha:",        fGris));   t.addCell(val(fecha,     fNormal));
        return t;
    }

    private PdfPTable tablaDetalle(Font fBlanco, Font fNormal, Font fBold) {
        PdfPTable t = new PdfPTable(4);
        t.setWidthPercentage(100);
        try { t.setWidths(new float[]{40f, 15f, 22f, 23f}); } catch (Exception ignored) {}
        t.setSpacingAfter(10f);
        for (String col : new String[]{"Descripción", "Cant.", "P. Unitario", "Subtotal"}) {
            PdfPCell th = new PdfPCell(new Phrase(col, fBlanco));
            th.setBackgroundColor(COLOR_PRIMARIO);
            th.setBorder(Rectangle.NO_BORDER);
            th.setPadding(6f);
            th.setHorizontalAlignment(Element.ALIGN_CENTER);
            t.addCell(th);
        }
        return t;
    }

    private PdfPTable totales(Font fNormal, Font fTotal,
                               double subtotal, double igv, double total) {
        PdfPTable t = new PdfPTable(2);
        t.setWidthPercentage(55);
        t.setHorizontalAlignment(Element.ALIGN_RIGHT);
        try { t.setWidths(new float[]{50f, 50f}); } catch (Exception ignored) {}
        t.setSpacingAfter(16f);
        fila(t, "Subtotal (sin IGV):", "S/ " + fmt(subtotal), fNormal, fNormal, false);
        fila(t, "IGV (18%):",          "S/ " + fmt(igv),      fNormal, fNormal, false);
        fila(t, "TOTAL:",              "S/ " + fmt(total),    fTotal,  fTotal,  true);
        return t;
    }

    private Paragraph pie(Font fGris) {
        Paragraph p = new Paragraph(
                "Gracias por su compra. Este documento es una boleta de venta electronica simplificada.",
                fGris);
        p.setAlignment(Element.ALIGN_CENTER);
        return p;
    }

    // ── Helpers de celdas ────────────────────────────────────────────────────

    private Chunk linea() {
        return new Chunk(new com.lowagie.text.pdf.draw.LineSeparator(
                0.5f, 100f, COLOR_LINEA, Element.ALIGN_CENTER, -2));
    }

    private PdfPCell lbl(String texto, Font font) {
        PdfPCell c = new PdfPCell(new Phrase(texto, font));
        c.setBorder(Rectangle.NO_BORDER);
        c.setPaddingBottom(4f);
        return c;
    }

    private PdfPCell val(String texto, Font font) {
        PdfPCell c = new PdfPCell(new Phrase(texto, font));
        c.setBorder(Rectangle.NO_BORDER);
        c.setPaddingBottom(4f);
        return c;
    }

    private PdfPCell celda(String texto, Font font, int align, Color bg) {
        PdfPCell c = new PdfPCell(new Phrase(texto, font));
        c.setBackgroundColor(bg);
        c.setBorderColor(COLOR_LINEA);
        c.setBorderWidth(0.5f);
        c.setPadding(5f);
        c.setHorizontalAlignment(align);
        return c;
    }

    private void fila(PdfPTable t, String label, String valor,
                      Font fLabel, Font fValor, boolean destacar) {
        PdfPCell cL = new PdfPCell(new Phrase(label, fLabel));
        PdfPCell cV = new PdfPCell(new Phrase(valor, fValor));
        cL.setBorder(Rectangle.NO_BORDER);
        cV.setBorder(Rectangle.NO_BORDER);
        cV.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cL.setPaddingBottom(3f);
        cV.setPaddingBottom(3f);
        if (destacar) {
            cL.setBackgroundColor(COLOR_SECUNDARIO);
            cV.setBackgroundColor(COLOR_SECUNDARIO);
            cL.setPadding(5f);
            cV.setPadding(5f);
        }
        t.addCell(cL);
        t.addCell(cV);
    }

    // ── Helpers de conversión ────────────────────────────────────────────────

    private String fmt(double valor) {
        return String.format(Locale.US, "%.2f", valor);
    }

    private String texto(Object valor, String defecto) {
        if (valor == null) return defecto;
        String s = String.valueOf(valor).trim();
        return s.isEmpty() ? defecto : s;
    }

    private int entero(Object valor, int defecto) {
        if (valor instanceof Number n) return n.intValue();
        try { return Integer.parseInt(texto(valor, String.valueOf(defecto))); }
        catch (NumberFormatException e) { return defecto; }
    }

    private double decimal(Object valor, double defecto) {
        if (valor instanceof Number n) return n.doubleValue();
        try { return Double.parseDouble(texto(valor, String.valueOf(defecto))); }
        catch (NumberFormatException e) { return defecto; }
    }
}
