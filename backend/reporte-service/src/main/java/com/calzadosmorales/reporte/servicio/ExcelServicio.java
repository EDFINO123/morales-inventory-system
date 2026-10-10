package com.calzadosmorales.reporte.servicio;

import java.io.ByteArrayOutputStream;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class ExcelServicio {

	public byte[] crearExcel(String nombreHoja, String[] encabezados, List<List<Object>> filas) {
		try (XSSFWorkbook libro = new XSSFWorkbook();
				ByteArrayOutputStream salida = new ByteArrayOutputStream()) {

			Sheet hoja = libro.createSheet(sanitizar(nombreHoja));

			CellStyle estiloCabecera = libro.createCellStyle();
			estiloCabecera.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
			estiloCabecera.setFillPattern(FillPatternType.SOLID_FOREGROUND);
			estiloCabecera.setAlignment(HorizontalAlignment.CENTER);
			Font fuente = libro.createFont();
			fuente.setColor(IndexedColors.WHITE.getIndex());
			fuente.setBold(true);
			estiloCabecera.setFont(fuente);

			Row filaCabecera = hoja.createRow(0);
			for (int i = 0; i < encabezados.length; i++) {
				Cell celda = filaCabecera.createCell(i);
				celda.setCellValue(encabezados[i]);
				celda.setCellStyle(estiloCabecera);
			}

			int filaIdx = 1;
			for (List<Object> fila : filas) {
				Row filaDatos = hoja.createRow(filaIdx++);
				for (int i = 0; i < fila.size(); i++) {
					Object valor = fila.get(i);
					Cell celda = filaDatos.createCell(i);
					if (valor instanceof Number numero) {
						celda.setCellValue(numero.doubleValue());
					} else {
						celda.setCellValue(valor == null ? "" : String.valueOf(valor));
					}
				}
			}

			for (int i = 0; i < encabezados.length; i++) {
				hoja.autoSizeColumn(i);
			}
			hoja.createFreezePane(0, 1);

			libro.write(salida);
			return salida.toByteArray();
		} catch (Exception e) {
			throw new RuntimeException("No se pudo generar el archivo Excel: " + e.getMessage(), e);
		}
	}

	private String sanitizar(String nombre) {
		String limpio = nombre == null ? "Reporte" : nombre.replaceAll("[\\\\/*?:\\[\\]]", "");
		return limpio.length() > 31 ? limpio.substring(0, 31) : limpio;
	}
}