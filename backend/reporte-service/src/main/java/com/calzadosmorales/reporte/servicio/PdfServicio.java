package com.calzadosmorales.reporte.servicio;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.calzadosmorales.reporte.integracion.dto.ProductoResumen;
import com.calzadosmorales.reporte.integracion.dto.ProductoResumen.CategoriaResumen;
import com.calzadosmorales.reporte.integracion.dto.ProductoResumen.ColorResumen;
import com.calzadosmorales.reporte.integracion.dto.ProductoResumen.MaterialResumen;
import com.calzadosmorales.reporte.integracion.dto.ProductoResumen.ProductoTallaResumen;
import com.calzadosmorales.reporte.integracion.dto.ProductoResumen.TallaResumen;
import com.lowagie.text.Document;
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

@Service
public class PdfServicio {

	private static final Color COLOR_NEGRO = new Color(0, 0, 0);
	private static final Color COLOR_GRIS = new Color(80, 80, 80);
	private static final Color COLOR_HEADER = new Color(225, 225, 225);
	private static final Color COLOR_FILA_PAR = new Color(245, 245, 245);

	private static final Font FONT_TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, COLOR_NEGRO);
	private static final Font FONT_SUBTITULO = FontFactory.getFont(FontFactory.HELVETICA, 10, COLOR_GRIS);
	private static final Font FONT_HEADER = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, COLOR_NEGRO);
	private static final Font FONT_BODY = FontFactory.getFont(FontFactory.HELVETICA, 9, COLOR_NEGRO);
	private static final Font FONT_PIE = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, COLOR_GRIS);

	public byte[] generarCatalogo(List<ProductoResumen> productos) {
		try {
			System.setProperty("java.awt.headless", "true");

			ByteArrayOutputStream salida = new ByteArrayOutputStream();
			Document documento = new Document(PageSize.A4.rotate(), 30, 30, 30, 50);
			PdfWriter.getInstance(documento, salida);
			documento.open();

			Paragraph titulo = new Paragraph("CATÁLOGO DE PRODUCTOS", FONT_TITULO);
			titulo.setAlignment(Element.ALIGN_CENTER);
			titulo.setSpacingAfter(4f);
			documento.add(titulo);

			Paragraph subtitulo = new Paragraph("Calzados Morales  -  " + LocalDate.now()
					.format(DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy", new Locale("es", "PE"))), FONT_SUBTITULO);
			subtitulo.setAlignment(Element.ALIGN_CENTER);
			subtitulo.setSpacingAfter(12f);
			documento.add(subtitulo);

			PdfPTable tabla = new PdfPTable(8);
			tabla.setWidthPercentage(100);
			tabla.setWidths(new float[]{8f, 22f, 16f, 12f, 14f, 12f, 10f, 6f});
			tabla.setHeaderRows(1);

			String[] encabezados = {"Código", "Producto", "Categoría", "Color", "Tallas (stock)", "Material", "Precio", "Estado"};
			for (String h : encabezados) {
				tabla.addCell(celdaHeader(h));
			}

			if (productos != null) {
				int filaIdx = 0;
				for (ProductoResumen p : productos) {
					Color bg = (filaIdx++ % 2 == 0) ? Color.WHITE : COLOR_FILA_PAR;
					tabla.addCell(celdaBody(String.valueOf(p.getId_producto() == null ? "" : p.getId_producto()), bg));
					tabla.addCell(celdaBody(texto(p.getNombre()), bg));
					tabla.addCell(celdaBody(nombreCategoria(p), bg));
					tabla.addCell(celdaBody(nombreColor(p), bg));
					tabla.addCell(celdaBody(tallasResumen(p.getTallas()), bg));
					tabla.addCell(celdaBody(nombreMaterial(p), bg));
					tabla.addCell(celdaBody(precioFormateado(p.getPrecio()), bg));
					tabla.addCell(celdaBody(Boolean.TRUE.equals(p.getEstado()) ? "ACTIVO" : "INACTIVO", bg));
				}
			}
			documento.add(tabla);

			Paragraph pie = new Paragraph("Documento generado por el sistema Calzados Morales (DAW2).", FONT_PIE);
			pie.setAlignment(Element.ALIGN_CENTER);
			pie.setSpacingBefore(12f);
			documento.add(pie);

			documento.close();
			return salida.toByteArray();
		} catch (Exception e) {
			throw new RuntimeException("No se pudo generar el PDF de catálogo: " + e.getMessage(), e);
		}
	}

	private String tallasResumen(List<ProductoTallaResumen> tallas) {
		if (tallas == null || tallas.isEmpty()) {
			return "Sin tallas";
		}
		StringBuilder sb = new StringBuilder();
		for (ProductoTallaResumen t : tallas) {
			if (sb.length() > 0) {
				sb.append(", ");
			}
			TallaResumen talla = t.getTalla();
			if (talla != null && talla.getNombre() != null) {
				sb.append(talla.getNombre());
			} else {
				sb.append("?");
			}
			sb.append(": ").append(t.getStock() == null ? "0" : t.getStock());
		}
		return sb.toString();
	}

	private String nombreCategoria(ProductoResumen p) {
		CategoriaResumen c = p.getCategoria();
		return c != null && c.getNombre() != null ? c.getNombre() : "";
	}

	private String nombreColor(ProductoResumen p) {
		ColorResumen c = p.getColor();
		return c != null && c.getNombre() != null ? c.getNombre() : "";
	}

	private String nombreMaterial(ProductoResumen p) {
		MaterialResumen m = p.getMaterial();
		return m != null && m.getNombre() != null ? m.getNombre() : "";
	}

	private String precioFormateado(BigDecimal precio) {
		return "S/ " + (precio == null ? "0.00" : precio.toPlainString());
	}

	private String texto(String s) {
		return s == null ? "" : s;
	}

	private PdfPCell celdaHeader(String texto) {
		PdfPCell cell = new PdfPCell(new Phrase(texto, FONT_HEADER));
		cell.setBackgroundColor(COLOR_HEADER);
		cell.setHorizontalAlignment(Element.ALIGN_CENTER);
		cell.setPadding(6f);
		cell.setBorderColor(COLOR_NEGRO);
		cell.setBorderWidth(0.5f);
		return cell;
	}

	private PdfPCell celdaBody(String texto, Color bg) {
		PdfPCell cell = new PdfPCell(new Phrase(texto, FONT_BODY));
		cell.setBackgroundColor(bg);
		cell.setPadding(5f);
		cell.setBorderColor(new Color(210, 210, 210));
		cell.setBorderWidth(0.3f);
		return cell;
	}
}