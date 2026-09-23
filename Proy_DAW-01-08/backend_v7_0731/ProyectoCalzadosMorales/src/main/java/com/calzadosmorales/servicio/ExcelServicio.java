package com.calzadosmorales.servicio;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.AreaReference;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFTable;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTTableStyleInfo;
import org.springframework.stereotype.Service;

import com.calzadosmorales.modelo.Producto;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Service
public class ExcelServicio {

	public void exportarVentasExcel(HttpServletResponse response, List<Object[]> ventas) throws IOException {
	    XSSFWorkbook workbook = new XSSFWorkbook();
	    XSSFSheet sheet = workbook.createSheet("Historial de Ventas");

	    
	    String[] headers = {"Fecha / Hora", "Vendedor", "Cliente", "Comprobante", "Total", "Estado"};
	    Row headerRow = sheet.createRow(0);
	    for (int i = 0; i < headers.length; i++) {
	        headerRow.createCell(i).setCellValue(headers[i]);
	    }

	    int rowCount = 1;
	    for (Object[] v : ventas) {
	        Row dataRow = sheet.createRow(rowCount++);
	        dataRow.createCell(0).setCellValue(v[0] != null ? v[0].toString() : ""); 
	        dataRow.createCell(1).setCellValue(v[1] != null ? v[1].toString() : ""); 
	        dataRow.createCell(2).setCellValue(v[2] != null ? v[2].toString() : ""); 
	        dataRow.createCell(3).setCellValue(v[3] != null ? v[3].toString() : ""); 
	        
	
	        if (v[4] != null) {
	            try {
	                dataRow.createCell(4).setCellValue(Double.parseDouble(v[4].toString()));
	            } catch (Exception e) {
	                dataRow.createCell(4).setCellValue(v[4].toString());
	            }
	        }
	        
	        dataRow.createCell(5).setCellValue(v[5] != null ? v[5].toString() : ""); 
	    }

	    int lastRow = sheet.getLastRowNum();
	    if (lastRow > 0) { 
	        AreaReference reference = workbook.getCreationHelper().createAreaReference(
	                new CellReference(0, 0), 
	                new CellReference(lastRow, headers.length - 1)
	        );

	        XSSFTable table = sheet.createTable(reference);
	        table.setName("VentasMorales");
	        table.getCTTable().addNewAutoFilter();

	        table.getCTTable().addNewTableStyleInfo();
	        table.getCTTable().getTableStyleInfo().setName("TableStyleMedium2");
	        table.getCTTable().getTableStyleInfo().setShowRowStripes(true);
	    }

	    for (int i = 0; i < headers.length; i++) {
	        sheet.autoSizeColumn(i);
	    }

	    ServletOutputStream outputStream = response.getOutputStream();
	    workbook.write(outputStream);
	    workbook.close();
	    outputStream.close();
	}
	
	
	
	public void exportarStockValorizadoExcel(HttpServletResponse response, List<Object[]> stockList) throws IOException {
	    XSSFWorkbook workbook = new XSSFWorkbook();
	    XSSFSheet sheet = workbook.createSheet("Stock y Valorización");

	    String[] headers = {"ID", "Producto", "Categoría", "Color", "Talla", "Stock", "Precio Unitario", "Valor Total", "Estado"};
	    Row headerRow = sheet.createRow(0);
	    for (int i = 0; i < headers.length; i++) {
	        headerRow.createCell(i).setCellValue(headers[i]);
	    }

	    int rowCount = 1;
	    for (Object[] row : stockList) {
	        Row dataRow = sheet.createRow(rowCount++);
	        dataRow.createCell(0).setCellValue(row[0] != null ? row[0].toString() : ""); 
	        dataRow.createCell(1).setCellValue(row[1] != null ? row[1].toString() : ""); 
	        dataRow.createCell(2).setCellValue(row[2] != null ? row[2].toString() : ""); 
	        dataRow.createCell(3).setCellValue(row[3] != null ? row[3].toString() : ""); 
	        dataRow.createCell(4).setCellValue(row[4] != null ? row[4].toString() : ""); 
	        

	        if (row[5] != null) {
	            dataRow.createCell(5).setCellValue(Double.parseDouble(row[5].toString()));
	        }
	 
	        if (row[6] != null) {
	            dataRow.createCell(6).setCellValue(Double.parseDouble(row[6].toString()));
	        }
	  
	        if (row[7] != null) {
	            dataRow.createCell(7).setCellValue(Double.parseDouble(row[7].toString()));
	        }
	        
	        dataRow.createCell(8).setCellValue(row[8] != null ? row[8].toString() : "");
	    }

	    int lastRow = sheet.getLastRowNum();
	    if (lastRow > 0) { 
	        AreaReference reference = workbook.getCreationHelper().createAreaReference(
	                new CellReference(0, 0), 
	                new CellReference(lastRow, headers.length - 1)
	        );
	        XSSFTable table = sheet.createTable(reference);
	        table.setName("StockValorizadoMorales");
	        table.getCTTable().addNewAutoFilter();
	        table.getCTTable().addNewTableStyleInfo();
	        table.getCTTable().getTableStyleInfo().setName("TableStyleMedium2");
	        table.getCTTable().getTableStyleInfo().setShowRowStripes(true);
	    }

	    for (int i = 0; i < headers.length; i++) {
	        sheet.autoSizeColumn(i);
	    }

	    ServletOutputStream outputStream = response.getOutputStream();
	    workbook.write(outputStream);
	    workbook.close();
	    outputStream.close();
	}
	
	
	public void exportarRendimientoVendedoresExcel(HttpServletResponse response, List<Object[]> lista) throws IOException {
	    XSSFWorkbook workbook = new XSSFWorkbook();
	    XSSFSheet sheet = workbook.createSheet("Rendimiento Vendedores");

	    String[] headers = {"ID Vendedor", "Nombre del Vendedor", "Usuario", "Total Operaciones", "Monto Total Vendido", "Comisión Estimada (5%)"};
	    Row headerRow = sheet.createRow(0);
	    for (int i = 0; i < headers.length; i++) {
	        headerRow.createCell(i).setCellValue(headers[i]);
	    }

	    int rowCount = 1;
	    for (Object[] row : lista) {
	        Row dataRow = sheet.createRow(rowCount++);
	        dataRow.createCell(0).setCellValue(row[0] != null ? row[0].toString() : ""); 
	        dataRow.createCell(1).setCellValue(row[1] != null ? row[1].toString() : ""); 
	        dataRow.createCell(2).setCellValue(row[2] != null ? row[2].toString() : ""); 
	        
	        if (row[3] != null) {
	            dataRow.createCell(3).setCellValue(Double.parseDouble(row[3].toString())); 
	        }
	        if (row[4] != null) {
	            dataRow.createCell(4).setCellValue(Double.parseDouble(row[4].toString())); 
	        }
	        if (row[5] != null) {
	            dataRow.createCell(5).setCellValue(Double.parseDouble(row[5].toString())); 
	        }
	    }

	    int lastRow = sheet.getLastRowNum();
	    if (lastRow > 0) { 
	        AreaReference reference = workbook.getCreationHelper().createAreaReference(
	                new CellReference(0, 0), 
	                new CellReference(lastRow, headers.length - 1)
	        );
	        XSSFTable table = sheet.createTable(reference);
	        table.setName("RendimientoVendedoresMorales");
	        table.getCTTable().addNewAutoFilter();
	        table.getCTTable().addNewTableStyleInfo();
	        table.getCTTable().getTableStyleInfo().setName("TableStyleMedium2");
	        table.getCTTable().getTableStyleInfo().setShowRowStripes(true);
	    }

	    for (int i = 0; i < headers.length; i++) {
	        sheet.autoSizeColumn(i);
	    }

	    ServletOutputStream outputStream = response.getOutputStream();
	    workbook.write(outputStream);
	    workbook.close();
	    outputStream.close();
	}
	
	public void exportarClientesFrecuentesExcel(HttpServletResponse response, List<Object[]> lista) throws IOException {
	    XSSFWorkbook workbook = new XSSFWorkbook();
	    XSSFSheet sheet = workbook.createSheet("Clientes Frecuentes");

	    String[] headers = {"ID Cliente", "Cliente / Razón Social", "Documento (DNI/RUC)", "Total Visitas", "Total Gastado", "Ticket Promedio", "Última Compra"};
	    Row headerRow = sheet.createRow(0);
	    for (int i = 0; i < headers.length; i++) {
	        headerRow.createCell(i).setCellValue(headers[i]);
	    }

	    int rowCount = 1;
	    for (Object[] row : lista) {
	        Row dataRow = sheet.createRow(rowCount++);
	        dataRow.createCell(0).setCellValue(row[0] != null ? row[0].toString() : ""); 
	        dataRow.createCell(1).setCellValue(row[1] != null ? row[1].toString() : ""); 
	        dataRow.createCell(2).setCellValue(row[2] != null ? row[2].toString() : ""); 
	        
	        if (row[3] != null) {
	            dataRow.createCell(3).setCellValue(Double.parseDouble(row[3].toString())); 
	        }
	        if (row[4] != null) {
	            dataRow.createCell(4).setCellValue(Double.parseDouble(row[4].toString())); 
	        }
	        if (row[5] != null) {
	            dataRow.createCell(5).setCellValue(Double.parseDouble(row[5].toString())); 
	        }
	        dataRow.createCell(6).setCellValue(row[6] != null ? row[6].toString() : ""); 
	    }

	    int lastRow = sheet.getLastRowNum();
	    if (lastRow > 0) { 
	        AreaReference reference = workbook.getCreationHelper().createAreaReference(
	                new CellReference(0, 0), 
	                new CellReference(lastRow, headers.length - 1)
	        );
	        XSSFTable table = sheet.createTable(reference);
	        table.setName("ClientesFrecuentesMorales");
	        table.getCTTable().addNewAutoFilter();
	        table.getCTTable().addNewTableStyleInfo();
	        table.getCTTable().getTableStyleInfo().setName("TableStyleMedium2");
	        table.getCTTable().getTableStyleInfo().setShowRowStripes(true);
	    }

	    for (int i = 0; i < headers.length; i++) {
	        sheet.autoSizeColumn(i);
	    }

	    ServletOutputStream outputStream = response.getOutputStream();
	    workbook.write(outputStream);
	    workbook.close();
	    outputStream.close();
	}
	
	
	public void exportarRotacionProductosExcel(HttpServletResponse response, List<Object[]> lista) throws IOException {
	    XSSFWorkbook workbook = new XSSFWorkbook();
	    XSSFSheet sheet = workbook.createSheet("Rotación de Productos");

	    String[] headers = {"ID Producto", "Nombre del Calzado", "Categoría", "Color", "Precio Unit.", "Total Pares Vendidos", "Clasificación"};
	    Row headerRow = sheet.createRow(0);
	    for (int i = 0; i < headers.length; i++) {
	        headerRow.createCell(i).setCellValue(headers[i]);
	    }

	    int rowCount = 1;
	    for (Object[] row : lista) {
	        Row dataRow = sheet.createRow(rowCount++);
	        dataRow.createCell(0).setCellValue(row[0] != null ? row[0].toString() : ""); 
	        dataRow.createCell(1).setCellValue(row[1] != null ? row[1].toString() : ""); 
	        dataRow.createCell(2).setCellValue(row[2] != null ? row[2].toString() : "");
	        dataRow.createCell(3).setCellValue(row[3] != null ? row[3].toString() : ""); 
	        
	        if (row[4] != null) {
	            dataRow.createCell(4).setCellValue(Double.parseDouble(row[4].toString())); 
	        }
	        if (row[5] != null) {
	            dataRow.createCell(5).setCellValue(Double.parseDouble(row[5].toString())); 
	        }
	        dataRow.createCell(6).setCellValue(row[6] != null ? row[6].toString() : ""); 
	    }

	    int lastRow = sheet.getLastRowNum();
	    if (lastRow > 0) { 
	        AreaReference reference = workbook.getCreationHelper().createAreaReference(
	                new CellReference(0, 0), 
	                new CellReference(lastRow, headers.length - 1)
	        );
	        XSSFTable table = sheet.createTable(reference);
	        table.setName("RotacionProductosMorales");
	        table.getCTTable().addNewAutoFilter();
	        table.getCTTable().addNewTableStyleInfo();
	        table.getCTTable().getTableStyleInfo().setName("TableStyleMedium2");
	        table.getCTTable().getTableStyleInfo().setShowRowStripes(true);
	    }

	    for (int i = 0; i < headers.length; i++) {
	        sheet.autoSizeColumn(i);
	    }

	    ServletOutputStream outputStream = response.getOutputStream();
	    workbook.write(outputStream);
	    workbook.close();
	    outputStream.close();
	}
	
	
	
	public void exportarCatalogoExcel(HttpServletResponse response, List<Producto> productos) throws IOException {
	    XSSFWorkbook workbook = new XSSFWorkbook();
	    XSSFSheet sheet = workbook.createSheet("Catálogo de Productos");

	    String[] headers = {"ID", "Nombre del Calzado", "Categoría", "Color", "Material", "Precio Unitario", "Estado"};
	    Row headerRow = sheet.createRow(0);
	    for (int i = 0; i < headers.length; i++) {
	        headerRow.createCell(i).setCellValue(headers[i]);
	    }

	    int rowCount = 1;
	    for (Producto p : productos) {
	        Row dataRow = sheet.createRow(rowCount++);
	        dataRow.createCell(0).setCellValue(p.getId_producto() != null ? p.getId_producto() : 0);
	        dataRow.createCell(1).setCellValue(p.getNombre() != null ? p.getNombre() : "");
	        dataRow.createCell(2).setCellValue(p.getCategoria() != null ? p.getCategoria().getNombre() : "");
	        dataRow.createCell(3).setCellValue(p.getColor() != null ? p.getColor().getNombre() : "");
	        

	        dataRow.createCell(4).setCellValue(p.getMaterial() != null ? p.getMaterial().getNombre() : "");
	        
	        if (p.getPrecio() != null) {
	            dataRow.createCell(5).setCellValue(p.getPrecio().doubleValue());
	        }
	        
	        dataRow.createCell(6).setCellValue((p.getEstado() != null && p.getEstado()) ? "ACTIVO" : "INACTIVO");
	    }

	    int lastRow = sheet.getLastRowNum();
	    if (lastRow > 0) { 
	        AreaReference reference = workbook.getCreationHelper().createAreaReference(
	                new CellReference(0, 0), 
	                new CellReference(lastRow, headers.length - 1)
	        );
	        XSSFTable table = sheet.createTable(reference);
	        table.setName("CatalogoMorales");
	        table.getCTTable().addNewAutoFilter();
	        table.getCTTable().addNewTableStyleInfo();
	        table.getCTTable().getTableStyleInfo().setName("TableStyleMedium2");
	        table.getCTTable().getTableStyleInfo().setShowRowStripes(true);
	    }

	    for (int i = 0; i < headers.length; i++) {
	        sheet.autoSizeColumn(i);
	    }

	    ServletOutputStream outputStream = response.getOutputStream();
	    workbook.write(outputStream);
	    workbook.close();
	    outputStream.close();
	}
	
	
	public void exportarMisVentasExcel(HttpServletResponse response, List<Object[]> ventas) throws IOException {
	    XSSFWorkbook workbook = new XSSFWorkbook();
	    XSSFSheet sheet = workbook.createSheet("Mi Resumen de Ventas");


	    String[] headers = {"Fecha / Hora", "Vendedor", "Cliente", "Comprobante", "Total", "Estado"};
	    Row headerRow = sheet.createRow(0);
	    for (int i = 0; i < headers.length; i++) {
	        headerRow.createCell(i).setCellValue(headers[i]);
	    }

	    int rowCount = 1;
	    for (Object[] v : ventas) {
	        Row dataRow = sheet.createRow(rowCount++);
	        
	        dataRow.createCell(0).setCellValue(v[1] != null ? v[1].toString() : ""); 
	        dataRow.createCell(1).setCellValue(v[2] != null ? v[2].toString() : ""); 
	        dataRow.createCell(2).setCellValue(v[4] != null ? v[4].toString() : ""); 
	        dataRow.createCell(3).setCellValue(v[3] != null ? v[3].toString() : ""); 
	        
	   
	        if (v[5] != null) {
	            try {
	                dataRow.createCell(4).setCellValue(Double.parseDouble(v[5].toString()));
	            } catch (Exception e) {
	                dataRow.createCell(4).setCellValue(v[5].toString());
	            }
	        }
	        
	        dataRow.createCell(5).setCellValue(v[6] != null ? v[6].toString() : ""); 
	    }

	    int lastRow = sheet.getLastRowNum();
	    if (lastRow > 0) {  
	        AreaReference reference = workbook.getCreationHelper().createAreaReference(
	                new CellReference(0, 0),  
	                new CellReference(lastRow, headers.length - 1)
	        );

	        XSSFTable table = sheet.createTable(reference);
	        table.setName("MisVentasMorales");
	        table.getCTTable().addNewAutoFilter();
	        table.getCTTable().addNewTableStyleInfo();
	        table.getCTTable().getTableStyleInfo().setName("TableStyleMedium2");
	        table.getCTTable().getTableStyleInfo().setShowRowStripes(true);
	    }

	    for (int i = 0; i < headers.length; i++) {
	        sheet.autoSizeColumn(i);
	    }

	    ServletOutputStream outputStream = response.getOutputStream();
	    workbook.write(outputStream);
	    workbook.close();
	    outputStream.close();
	}
	
	
	public void exportarStockMultiTallaDinamicoExcel(HttpServletResponse response, List<Object[]> filas, String filtro) throws IOException {
	    XSSFWorkbook workbook = new XSSFWorkbook();
	    XSSFSheet sheet = workbook.createSheet("Stock Multi-Talla");

	    if (filas == null || filas.isEmpty()) return;

	   
	    String termino = filtro != null ? filtro.toLowerCase().trim() : "";
	    List<Object[]> filasFiltradas = filas.stream().filter(r -> {
	        if (termino.isEmpty()) return true;
	        String prod = r[1] != null ? r[1].toString().toLowerCase() : "";
	        String cat = r[2] != null ? r[2].toString().toLowerCase() : "";
	        String col = r[3] != null ? r[3].toString().toLowerCase() : "";
	        return prod.contains(termino) || cat.contains(termino) || col.contains(termino);
	    }).collect(Collectors.toList());

	    TreeSet<String> tallasSet = new TreeSet<>();
	    for (Object[] r : filas) {
	        if (r[4] != null) tallasSet.add(r[4].toString());
	    }
	    List<String> listaTallas = new ArrayList<>(tallasSet);

	    List<String> headersList = new ArrayList<>();
	    headersList.add("Modelo de Calzado");
	    headersList.add("Categoría");
	    headersList.add("Color");
	    headersList.addAll(listaTallas);

	    Row headerRow = sheet.createRow(0);
	    for (int i = 0; i < headersList.size(); i++) {
	        headerRow.createCell(i).setCellValue(headersList.get(i));
	    }

	    Map<Integer, Object[]> mapaProductos = new LinkedHashMap<>();
	    Map<Integer, Map<String, Integer>> mapaStocks = new HashMap<>();

	    for (Object[] r : filasFiltradas) {
	        Integer idProd = ((Number) r[0]).intValue();
	        String nombreProd = (String) r[1];
	        String categoria = (String) r[2];
	        String color = (String) r[3];
	        String talla = r[4] != null ? r[4].toString() : "";
	        Integer stock = r[5] != null ? ((Number) r[5]).intValue() : 0;

	        mapaProductos.putIfAbsent(idProd, new Object[]{ nombreProd, categoria, color });
	        mapaStocks.putIfAbsent(idProd, new HashMap<>());
	        mapaStocks.get(idProd).put(talla, stock);
	    }

	    int rowCount = 1;
	    for (Map.Entry<Integer, Object[]> entry : mapaProductos.entrySet()) {
	        Object[] datosBase = entry.getValue();
	        Map<String, Integer> stocksTalla = mapaStocks.get(entry.getKey());

	        Row dataRow = sheet.createRow(rowCount++);
	        dataRow.createCell(0).setCellValue(datosBase[0] != null ? datosBase[0].toString() : "");
	        dataRow.createCell(1).setCellValue(datosBase[1] != null ? datosBase[1].toString() : "");
	        dataRow.createCell(2).setCellValue(datosBase[2] != null ? datosBase[2].toString() : "");

	        for (int i = 0; i < listaTallas.size(); i++) {
	            String t = listaTallas.get(i);
	            int stockVal = stocksTalla.getOrDefault(t, 0);
	            dataRow.createCell(3 + i).setCellValue(stockVal);
	        }
	    }

	    int lastRow = sheet.getLastRowNum();
	    if (lastRow > 0) {  
	        AreaReference reference = workbook.getCreationHelper().createAreaReference(
	                new CellReference(0, 0),  
	                new CellReference(lastRow, headersList.size() - 1)
	        );
	        XSSFTable table = sheet.createTable(reference);
	        table.setName("StockMultiTallaMorales");
	        table.getCTTable().addNewAutoFilter();
	        table.getCTTable().addNewTableStyleInfo();
	        table.getCTTable().getTableStyleInfo().setName("TableStyleMedium2");
	        table.getCTTable().getTableStyleInfo().setShowRowStripes(true);
	    }

	    for (int i = 0; i < headersList.size(); i++) {
	        sheet.autoSizeColumn(i);
	    }

	    ServletOutputStream outputStream = response.getOutputStream();
	    workbook.write(outputStream);
	    workbook.close();
	    outputStream.close();
	}
	
	
}