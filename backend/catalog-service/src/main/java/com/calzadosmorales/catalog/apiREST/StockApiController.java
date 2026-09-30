package com.calzadosmorales.catalog.apiREST;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.calzadosmorales.catalog.modelo.Producto;
import com.calzadosmorales.catalog.modelo.ProductoTalla;
import com.calzadosmorales.catalog.modelo.Talla;
import com.calzadosmorales.catalog.servicio.ProductoServicio;

@RestController
@RequestMapping("/api/stock")
public class StockApiController {

    @Autowired
    private ProductoServicio productoService;

    @GetMapping("/consultar/{idProducto}/{idTalla}")
    public ResponseEntity<?> consultar(@PathVariable Integer idProducto, @PathVariable Integer idTalla) {
        ProductoTalla pt = productoService.buscarProductoTalla(idProducto, idTalla);
        if (pt == null || pt.getProducto() == null || pt.getTalla() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "Combinacion producto/talla no encontrada: producto " + idProducto + ", talla " + idTalla));
        }

        Producto p = pt.getProducto();
        Talla t = pt.getTalla();

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("id_producto", p.getId_producto());
        respuesta.put("nombre", p.getNombre());
        respuesta.put("precio", p.getPrecio());
        respuesta.put("estado", p.getEstado());
        respuesta.put("id_talla", t.getId_talla());
        respuesta.put("talla", t.getNombre());
        respuesta.put("stock", pt.getStock());
        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/descontar")
    public ResponseEntity<?> descontar(@RequestBody Map<String, Object> cuerpo) {
        Integer idProducto = entero(cuerpo.get("id_producto"));
        Integer idTalla = entero(cuerpo.get("id_talla"));
        Integer cantidad = entero(cuerpo.get("cantidad"));
        if (idProducto == null || idTalla == null || cantidad == null || cantidad <= 0) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "id_producto, id_talla y cantidad (mayor a 0) son requeridos"));
        }

        try {
            ProductoTalla pt = productoService.descontarStock(idProducto, idTalla, cantidad);
            return ResponseEntity.ok(Map.of("id_producto", idProducto, "id_talla", idTalla, "stock", pt.getStock()));
        } catch (RuntimeException e) {
            String msg = e.getMessage() != null ? e.getMessage() : "Error al descontar stock";
            if (msg.toLowerCase().contains("insuficiente")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", msg));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", msg));
        }
    }

    @PostMapping("/reponer")
    public ResponseEntity<?> reponer(@RequestBody Map<String, Object> cuerpo) {
        Integer idProducto = entero(cuerpo.get("id_producto"));
        Integer idTalla = entero(cuerpo.get("id_talla"));
        Integer cantidad = entero(cuerpo.get("cantidad"));
        if (idProducto == null || idTalla == null || cantidad == null || cantidad <= 0) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "id_producto, id_talla y cantidad (mayor a 0) son requeridos"));
        }

        try {
            productoService.reponerStock(idProducto, idTalla, cantidad);
            ProductoTalla pt = productoService.buscarProductoTalla(idProducto, idTalla);
            return ResponseEntity.ok(Map.of("id_producto", idProducto, "id_talla", idTalla,
                    "stock", pt != null && pt.getStock() != null ? pt.getStock() : 0));
        } catch (RuntimeException e) {
            String msg = e.getMessage() != null ? e.getMessage() : "Error al reponer stock";
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", msg));
        }
    }

    private Integer entero(Object valor) {
        if (valor == null) return null;
        try {
            int n = Integer.parseInt(valor.toString());
            return n;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}