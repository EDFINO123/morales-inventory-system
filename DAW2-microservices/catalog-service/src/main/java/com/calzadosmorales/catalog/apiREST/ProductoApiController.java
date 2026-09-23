package com.calzadosmorales.catalog.apiREST;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.calzadosmorales.catalog.modelo.Producto;
import com.calzadosmorales.catalog.modelo.ProductoImagen;
import com.calzadosmorales.catalog.servicio.ProductoServicio;
import com.calzadosmorales.catalog.servicio.CloudinaryServicio;

@RestController
@RequestMapping("/api/productos")
public class ProductoApiController {

    @Autowired
    private ProductoServicio productoService;

    @Autowired
    private CloudinaryServicio cloudinaryService;

    @GetMapping
    public ResponseEntity<List<Producto>> listar() {
        return ResponseEntity.ok(productoService.listarProductos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> buscarPorId(@PathVariable Integer id) {
        Producto p = productoService.buscarProducto(id);
        return p != null ? ResponseEntity.ok(p) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Producto producto) {
        if (producto.getPrecio() == null || producto.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body("El precio debe ser mayor a 0.");
        }
        if (productoService.existeProductoIgual(producto.getNombre(), producto.getColor())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Ya existe un producto con ese nombre y color.");
        }
        producto.setId_producto(null);
        producto.setEstado(true);
        productoService.guardarProducto(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(producto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody Producto producto) {
        Producto existente = productoService.buscarProducto(id);
        if (existente == null) return ResponseEntity.notFound().build();

        if (producto.getPrecio() == null || producto.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body("El precio debe ser mayor a 0.");
        }

        existente.setNombre(producto.getNombre());
        existente.setDescripcion(producto.getDescripcion());
        existente.setPrecio(producto.getPrecio());
        existente.setCategoria(producto.getCategoria());
        existente.setColor(producto.getColor());
        existente.setMaterial(producto.getMaterial());
        if (producto.getTallas() != null) {
            existente.setTallas(producto.getTallas());
        }

        productoService.guardarProducto(existente);
        return ResponseEntity.ok(existente);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cambiarEstado(@PathVariable Integer id) {
        Producto p = productoService.buscarProducto(id);
        if (p == null) return ResponseEntity.notFound().build();
        p.setEstado(!p.getEstado());
        productoService.guardarProducto(p);
        return ResponseEntity.ok(p);
    }

    @PostMapping("/{id}/imagenes")
    public ResponseEntity<?> subirImagen(@PathVariable Integer id, @RequestParam("archivo") MultipartFile archivo) {
        Producto producto = productoService.buscarProducto(id);
        if (producto == null) return ResponseEntity.notFound().build();

        try {
            String url = cloudinaryService.subirFoto(archivo);
            if (url == null) {
                return ResponseEntity.badRequest().body("No se pudo subir la imagen.");
            }
            ProductoImagen imagen = new ProductoImagen(url, producto);
            producto.getImagenes().add(imagen);
            productoService.guardarProducto(producto);
            return ResponseEntity.status(HttpStatus.CREATED).body(imagen);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al subir la imagen: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}/imagenes/{idImagen}")
    public ResponseEntity<?> eliminarImagen(@PathVariable Integer id, @PathVariable Integer idImagen) {
        Producto producto = productoService.buscarProducto(id);
        if (producto == null) return ResponseEntity.notFound().build();

        ProductoImagen imagen = producto.getImagenes().stream()
                .filter(img -> img.getIdImagen() == idImagen)
                .findFirst()
                .orElse(null);

        if (imagen == null) return ResponseEntity.notFound().build();

        cloudinaryService.eliminarFoto(imagen.getImagenUrl());
        producto.getImagenes().remove(imagen);
        productoService.guardarProducto(producto);
        return ResponseEntity.ok().build();
    }
}