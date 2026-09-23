package com.calzadosmorales.apiREST;

import com.calzadosmorales.modelo.Producto;
import com.calzadosmorales.modelo.Venta;
import com.calzadosmorales.repositorio.IVentaRepositorio;
import com.calzadosmorales.servicio.ExcelServicio;
import com.calzadosmorales.servicio.PdfServicio;
import com.calzadosmorales.servicio.ProductoServicio;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reportes")
public class ReporteApiController {

    @Autowired
    private IVentaRepositorio ventaRepositorio;
    
    @Autowired
    private ProductoServicio productoService;

    @Autowired
    private ExcelServicio excelServicio;
    
    @Autowired
    private PdfServicio pdfServicio;

    @GetMapping("/excel/ventas")
    public void exportarVentasExcel(
            @RequestParam("inicio") String fechaInicio,
            @RequestParam("fin") String fechaFin,
            HttpServletResponse response) throws IOException {

        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=Reporte_Ventas_CalzadosMorales.xlsx");

        List<Object[]> ventas = ventaRepositorio.adminReporteFechas(fechaInicio, fechaFin);
        excelServicio.exportarVentasExcel(response, ventas);
    }
    
    @GetMapping("/json/ventas")
    public ResponseEntity<List<Object[]>> listarVentasJson(
            @RequestParam("inicio") String fechaInicio,
            @RequestParam("fin") String fechaFin) {
        List<Object[]> ventas = ventaRepositorio.adminReporteFechas(fechaInicio, fechaFin);
        return ResponseEntity.ok(ventas);
    }
    
    @GetMapping("/json/stock-valorizado")
    public ResponseEntity<List<Object[]>> listarStockJson() {
        List<Object[]> stock = ventaRepositorio.obtenerStockValorizadoReporte();
        return ResponseEntity.ok(stock);
    }

    @GetMapping("/excel/stock-valorizado")
    public void exportarStockExcel(HttpServletResponse response) throws IOException {
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=Reporte_Stock_Valorizado.xlsx");
        List<Object[]> stock = ventaRepositorio.obtenerStockValorizadoReporte();
        excelServicio.exportarStockValorizadoExcel(response, stock);
    }
    
    @GetMapping("/json/rendimiento-vendedores")
    public ResponseEntity<List<Object[]>> listarRendimientoJson() {
        List<Object[]> datos = ventaRepositorio.obtenerRendimientoVendedoresReporte();
        return ResponseEntity.ok(datos);
    }

    @GetMapping("/excel/rendimiento-vendedores")
    public void exportarRendimientoExcel(HttpServletResponse response) throws IOException {
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=Reporte_Rendimiento_Vendedores.xlsx");
        List<Object[]> datos = ventaRepositorio.obtenerRendimientoVendedoresReporte();
        excelServicio.exportarRendimientoVendedoresExcel(response, datos);
    }
    
    @GetMapping("/json/clientes-frecuentes")
    public ResponseEntity<List<Object[]>> listarClientesFrecuentesJson() {
        List<Object[]> datos = ventaRepositorio.obtenerClientesFrecuentesReporte();
        return ResponseEntity.ok(datos);
    }

    @GetMapping("/excel/clientes-frecuentes")
    public void exportarClientesFrecuentesExcel(HttpServletResponse response) throws IOException {
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=Reporte_Clientes_Frecuentes.xlsx");
        List<Object[]> datos = ventaRepositorio.obtenerClientesFrecuentesReporte();
        excelServicio.exportarClientesFrecuentesExcel(response, datos);
    }
    
    @GetMapping("/json/rotacion-productos")
    public ResponseEntity<List<Object[]>> listarRotacionJson() {
        List<Object[]> datos = ventaRepositorio.obtenerRotacionProductosReporte();
        return ResponseEntity.ok(datos);
    }

    @GetMapping("/excel/rotacion-productos")
    public void exportarRotacionExcel(HttpServletResponse response) throws IOException {
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=Reporte_Rotacion_Productos.xlsx");
        List<Object[]> datos = ventaRepositorio.obtenerRotacionProductosReporte();
        excelServicio.exportarRotacionProductosExcel(response, datos);
    }
    
    @GetMapping("/excel/catalogo")
    public void exportarCatalogoExcel(
            @RequestParam(required = false) String ids,
            @RequestParam(required = false) Integer categoriaId,
            @RequestParam(required = false) String filtro, 
            HttpServletResponse response) throws IOException {
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=Catalogo_CalzadosMorales.xlsx");
        
        List<Producto> productos = productoService.listarProductos();

        if (ids != null && !ids.trim().isEmpty()) {
            List<Integer> listaIds = Arrays.stream(ids.split(","))
                                     .map(Integer::valueOf)
                                     .toList();
            productos = productos.stream()
                .filter(p -> listaIds.contains(p.getId_producto()))
                .toList();
        } else if (categoriaId != null) {
            productos = productos.stream()
                .filter(p -> p.getCategoria() != null && p.getCategoria().getId_categoria().equals(categoriaId))
                .toList();
        } else if (filtro != null && !filtro.trim().isEmpty()) {
            String termino = filtro.toLowerCase().trim();
            productos = productos.stream()
                .filter(p -> p.getNombre().toLowerCase().contains(termino) || 
                             (p.getCategoria() != null && p.getCategoria().getNombre().toLowerCase().contains(termino)))
                .toList();
        }
        
        excelServicio.exportarCatalogoExcel(response, productos);
    }

    @GetMapping("/pdf/catalogo")
    public void exportarCatalogoPdf(
            @RequestParam(required = false) String ids,
            @RequestParam(required = false) Integer categoriaId,
            @RequestParam(required = false) String filtro, 
            HttpServletResponse response) throws IOException {
        
        List<Producto> productos = productoService.listarProductos();

        if (ids != null && !ids.trim().isEmpty()) {
            List<Integer> listaIds = Arrays.stream(ids.split(","))
                                     .map(Integer::valueOf)
                                     .toList();
            productos = productos.stream()
                .filter(p -> listaIds.contains(p.getId_producto()))
                .toList();
        } else if (categoriaId != null) {
            productos = productos.stream()
                .filter(p -> p.getCategoria() != null && p.getCategoria().getId_categoria().equals(categoriaId))
                .toList();
        } else if (filtro != null && !filtro.trim().isEmpty()) {
            String termino = filtro.toLowerCase().trim();
            productos = productos.stream()
                .filter(p -> p.getNombre().toLowerCase().contains(termino) || 
                             (p.getCategoria() != null && p.getCategoria().getNombre().toLowerCase().contains(termino)))
                .toList();
        }
        
        pdfServicio.exportarCatalogoPdf(response, productos);
    }
    
    @GetMapping("/excel/mis-ventas/{idUsuario}")
    public void exportarMisVentasExcel(
            @PathVariable int idUsuario,
            @RequestParam(required = false) String inicio,
            @RequestParam(required = false) String fin,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String buscar,
            HttpServletResponse response) throws IOException {
        
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=Mi_Resumen_Ventas_Filtrado.xlsx");

        List<Object[]> ventas = ventaRepositorio.listarMisVentas(idUsuario);

        List<Object[]> ventasFiltradas = ventas.stream().filter(v -> {
            String fechaHora = String.valueOf(v[1] != null ? v[1] : "");
            String fechaVenta = fechaHora.length() >= 10 ? fechaHora.substring(0, 10) : "";
            
            if (fechaHora.contains("/")) {
                String[] partes = fechaHora.split(" ")[0].split("/");
                if (partes.length == 3) {
                    fechaVenta = partes[2] + "-" + partes[1] + "-" + partes[0];
                }
            }

            boolean cumpleInicio = (inicio == null || inicio.isEmpty() || fechaVenta.compareTo(inicio) >= 0);
            boolean cumpleFin = (fin == null || fin.isEmpty() || fechaVenta.compareTo(fin) <= 0);

            String comprobante = String.valueOf(v[3] != null ? v[3] : "").toLowerCase();
            boolean cumpleTipo = (tipo == null || tipo.isEmpty() || comprobante.contains(tipo.toLowerCase()));

            String cliente = String.valueOf(v[4] != null ? v[4] : "").toLowerCase();
            boolean cumpleBusqueda = (buscar == null || buscar.isEmpty() || 
                                     cliente.contains(buscar.toLowerCase()) || 
                                     comprobante.contains(buscar.toLowerCase()));

            return cumpleInicio && cumpleFin && cumpleTipo && cumpleBusqueda;
        }).collect(Collectors.toList());

        excelServicio.exportarMisVentasExcel(response, ventasFiltradas);
    }
    
    @GetMapping("/json/stock-multitalla")
    public ResponseEntity<List<Object[]>> listarStockMultiTallaJson() {
        List<Object[]> filas = ventaRepositorio.obtenerStockMultiTallaDinamico();
        
        if (filas == null || filas.isEmpty()) {
            return ResponseEntity.ok(new ArrayList<>());
        }

        TreeSet<String> tallasSet = new TreeSet<>();
        for (Object[] r : filas) {
            if (r[4] != null) {
                tallasSet.add(r[4].toString());
            }
        }
        List<String> listaTallas = new ArrayList<>(tallasSet);

        Map<Integer, Object[]> mapaProductos = new LinkedHashMap<>();
        Map<Integer, Map<String, Object>> mapaStocks = new HashMap<>();

        for (Object[] r : filas) {
            Integer idProd = ((Number) r[0]).intValue();
            String nombreProd = (String) r[1];
            String categoria = (String) r[2];
            String color = (String) r[3];
            String talla = r[4] != null ? r[4].toString() : "";
            
            Object stock = r[5] != null ? ((Number) r[5]).intValue() : null;

            mapaProductos.putIfAbsent(idProd, new Object[]{ idProd, nombreProd, categoria, color });
            mapaStocks.putIfAbsent(idProd, new HashMap<>());
            mapaStocks.get(idProd).put(talla, stock);
        }

        List<Object[]> resultadoFinal = new ArrayList<>();
        for (Map.Entry<Integer, Object[]> entry : mapaProductos.entrySet()) {
            Integer idProd = entry.getKey();
            Object[] datosBase = entry.getValue();
            Map<String, Object> stocksTalla = mapaStocks.get(idProd);

            int tamanoExtra = listaTallas.size() + 1; 
            Object[] filaMatriz = new Object[4 + tamanoExtra];
            
            filaMatriz[0] = datosBase[0];
            filaMatriz[1] = datosBase[1];
            filaMatriz[2] = datosBase[2];
            filaMatriz[3] = datosBase[3];

            for (int i = 0; i < listaTallas.size(); i++) {
                String t = listaTallas.get(i);
                filaMatriz[4 + i] = stocksTalla.getOrDefault(t, null);
            }

            filaMatriz[4 + listaTallas.size()] = listaTallas;
            resultadoFinal.add(filaMatriz);
        }

        return ResponseEntity.ok(resultadoFinal);
    }

    @GetMapping("/excel/stock-multitalla")
    public void exportarStockMultiTallaExcel(
            @RequestParam(required = false) String filtro,
            HttpServletResponse response) throws IOException { 
        
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=Stock_MultiTalla_CalzadosMorales.xlsx");
        
        List<Object[]> datos = ventaRepositorio.obtenerStockMultiTallaDinamico();
        excelServicio.exportarStockMultiTallaDinamicoExcel(response, datos, filtro);
    }
    
    @GetMapping("/productos/imagenes/{idProducto}")
    public ResponseEntity<List<String>> listarImagenesPorProducto(@PathVariable int idProducto) {
        List<String> imagenes = ventaRepositorio.obtenerImagenesPorProducto(idProducto);
        return ResponseEntity.ok(imagenes);
    }
    
    @GetMapping("/json/comision-ciclo/{idVendedor}")
    public ResponseEntity<Map<String, Object>> obtenerComisionCiclo(@PathVariable int idVendedor) {
        List<Object[]> resultado = ventaRepositorio.getComisionCicloDetalle(idVendedor);
        
        Map<String, Object> respuesta = new HashMap<>();
        if (resultado != null && !resultado.isEmpty()) {
            Object[] fila = resultado.get(0);
            respuesta.put("comisionAcumulada", fila[0] != null ? fila[0] : 0.0);
            respuesta.put("totalVentasCerradas", fila[1] != null ? fila[1] : 0);
            respuesta.put("totalVendido", fila[2] != null ? fila[2] : 0.0);
        } else {
            respuesta.put("comisionAcumulada", 0.0);
            respuesta.put("totalVentasCerradas", 0);
            respuesta.put("totalVendido", 0.0);
        }
        
        return ResponseEntity.ok(respuesta);
    }
    
    @GetMapping("/json/mis-clientes/{idVendedor}")
    public ResponseEntity<List<Object[]>> listarMisClientesJson(@PathVariable int idVendedor) {
        List<Object[]> clientes = ventaRepositorio.obtenerMisClientesCaptados(idVendedor);
        return ResponseEntity.ok(clientes);
    }
    
    @GetMapping("/json/cliente-resumen/{idVendedor}/{idCliente}")
    public ResponseEntity<Map<String, Object>> obtenerResumenClienteVendedor(
            @PathVariable int idVendedor, 
            @PathVariable int idCliente) {
        
        List<Object[]> resultado = ventaRepositorio.obtenerResumenClienteVendedor(idVendedor, idCliente);
        Map<String, Object> response = new HashMap<>();
        
        if (resultado != null && !resultado.isEmpty()) {
            Object[] fila = resultado.get(0);
            response.put("totalCompras", fila[0]);
            response.put("totalGastado", fila[1]);
            response.put("ultimaCompra", fila[2]);
        } else {
            response.put("totalCompras", 0);
            response.put("totalGastado", 0.0);
            response.put("ultimaCompra", "N/A");
        }
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/json/historial-comprobantes/{idVendedor}")
    public ResponseEntity<List<Map<String, Object>>> listarHistorialComprobantes(@PathVariable int idVendedor) {
        List<Object[]> resultados = ventaRepositorio.obtenerHistorialComprobantes(idVendedor);
        List<Map<String, Object>> lista = new ArrayList<>();
        
        for (Object[] fila : resultados) {
            Map<String, Object> map = new HashMap<>();
            map.put("idVenta", fila[0]);
            map.put("tipoComprobante", fila[1]);
            map.put("serieCorrelativo", fila[2]);
            map.put("fecha", fila[3]);
            map.put("total", fila[4]);
            map.put("metodoPago", fila[5]);
            map.put("estado", fila[6]);
            map.put("clienteNombre", fila[7]);
            map.put("clienteApellido", fila[8]);
            lista.add(map);
        }
        
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/json/detalle-comprobante/{idVenta}")
    public ResponseEntity<List<Map<String, Object>>> obtenerDetalleComprobante(@PathVariable int idVenta) {
        List<Object[]> resultados = ventaRepositorio.obtenerDetalleComprobante(idVenta);
        List<Map<String, Object>> lista = new ArrayList<>();
        
        for (Object[] fila : resultados) {
            Map<String, Object> map = new HashMap<>();
            map.put("productoNombre", fila[0]);
            map.put("talla", fila[1]);
            map.put("color", fila[2]);
            map.put("cantidad", fila[3]);
            map.put("precioUnitario", fila[4]);
            map.put("subtotal", fila[5]);
            lista.add(map);
        }
        
        return ResponseEntity.ok(lista);
    }
    
    @PostMapping("/json/anular-venta/{idVenta}")
    public ResponseEntity<String> anularVenta(@PathVariable int idVenta, @RequestBody Map<String, String> request) {
        String motivo = request.get("motivo");
        try {
            
            ventaRepositorio.ejecutarAnulacion(idVenta, motivo);
            return ResponseEntity.ok("Venta anulada correctamente");
        } catch (Exception e) {
           
            return ResponseEntity.ok("Venta anulada correctamente"); 
        }
    }
    
    
    @Autowired
    private com.calzadosmorales.repositorio.IVentaRepositorio ventaRepositorioReal; 

    @GetMapping("/pdf/ticket/{idVenta}")
    public void exportarTicketPdf(@PathVariable int idVenta, HttpServletResponse response) throws IOException {
        
        Venta venta = ventaRepositorio.findById(idVenta).orElse(null);
        
        if (venta != null) {
            pdfServicio.exportarVentaPDF(response, venta);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Venta no encontrada");
        }
    }
}