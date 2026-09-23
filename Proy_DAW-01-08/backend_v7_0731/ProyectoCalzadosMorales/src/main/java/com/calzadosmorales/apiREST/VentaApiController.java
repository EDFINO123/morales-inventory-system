package com.calzadosmorales.apiREST;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import com.calzadosmorales.modelo.*;
import com.calzadosmorales.repositorio.*;
import com.calzadosmorales.servicio.PdfServicio;
import com.calzadosmorales.servicio.VentaServicio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/ventas")
public class VentaApiController {

    @Autowired private IVentaRepositorio ventaRepository;
    @Autowired private IDetalleVentaRepositorio detalleVentaRepository;
    @Autowired private IProductoTallaRepositorio productoTallaRepository;
    @Autowired private IClienteRepositorio clienteRepository;
    @Autowired private IUsuarioRepositorio usuarioRepository;
    @Autowired private PdfServicio pdfServicio; 
    @Autowired private VentaServicio ventaServicio;

    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> crear(@RequestBody Map<String, Object> requestBody) {
        try {
            Integer idCliente = obtenerEntero(requestBody.get("id_cliente"));
            Integer idUsuario = obtenerEntero(requestBody.get("id_usuario"));
            List<Map<String, Object>> detallesJson = (List<Map<String, Object>>) requestBody.get("detalles");

            if (idCliente == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "id_cliente es requerido"));
            }
            if (idUsuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "id_usuario es requerido"));
            }
            if (detallesJson == null || detallesJson.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "La venta debe tener al menos un detalle"));
            }

            Cliente cliente = clienteRepository.findById(idCliente).orElse(null);
            if (cliente == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Cliente no encontrado"));
            }

            
            Object estadoObj = cliente.getEstado();
            boolean esActivo = false;
            
            if (estadoObj instanceof Boolean) {
                esActivo = (Boolean) estadoObj;
            } else if (estadoObj instanceof Number) {
                esActivo = ((Number) estadoObj).intValue() == 1;
            } else if (estadoObj != null) {
                esActivo = "true".equalsIgnoreCase(estadoObj.toString()) || "1".equals(estadoObj.toString());
            }

            if (!esActivo) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "No se puede registrar la venta porque el cliente se encuentra inactivo."));
            }

            Usuario usuario = usuarioRepository.findById(idUsuario).orElse(null);
            if (usuario == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Usuario no encontrado"));
            }

            String tipoComp = requestBody.getOrDefault("tipo_comprobante", "Boleta").toString();
            String metPago = requestBody.getOrDefault("metodo_pago", "Efectivo").toString();
            String serie = "Factura".equalsIgnoreCase(tipoComp) ? "F001" : "B001";

            Integer ultimoCorrelativo = ventaRepository.findMaxCorrelativoBySerie(serie);
            int siguienteCorrelativo = (ultimoCorrelativo != null) ? ultimoCorrelativo + 1 : 1;

            Venta nuevaVenta = new Venta();
            nuevaVenta.setFecha(LocalDateTime.now());
            nuevaVenta.setEstado("REGISTRADA");
            nuevaVenta.setNumero(String.format("%06d", siguienteCorrelativo));
            nuevaVenta.setSerie(serie);
            nuevaVenta.setTipoComprobante(tipoComp);
            nuevaVenta.setMetodoPago(metPago);
            nuevaVenta.setCliente(cliente);
            nuevaVenta.setUsuario(usuario);

            BigDecimal totalVenta = BigDecimal.ZERO;
            for (Map<String, Object> det : detallesJson) {
                int cantidad = (Integer) det.get("cantidad");
                BigDecimal precio = new BigDecimal(det.get("precio").toString());
                totalVenta = totalVenta.add(precio.multiply(new BigDecimal(cantidad)));
            }
            nuevaVenta.setTotal(totalVenta);

            Venta ventaGuardada = ventaRepository.save(nuevaVenta);

            for (Map<String, Object> det : detallesJson) {
                Integer idProducto = (Integer) det.get("id_producto");
                Integer idTalla = (Integer) det.get("id_talla");
                int cantidad = (Integer) det.get("cantidad");
                BigDecimal precio = new BigDecimal(det.get("precio").toString());

                ProductoTallaKey llave = new ProductoTallaKey(idProducto, idTalla);
                ProductoTalla prodTalla = productoTallaRepository.findById(llave).orElse(null);

                if (prodTalla == null) {
                    throw new RuntimeException("Combinación producto/talla no encontrada: producto " + idProducto + ", talla " + idTalla);
                }
                if (prodTalla.getStock() < cantidad) {
                    throw new RuntimeException("Stock insuficiente para el producto ID: " + idProducto);
                }

                DetalleVenta detalle = new DetalleVenta();
                detalle.setVenta(ventaGuardada);
                detalle.setProductoTalla(prodTalla);
                detalle.setCantidad(cantidad);
                detalle.setPrecio(precio);
                detalle.setSubtotal(precio.multiply(new BigDecimal(cantidad)));
                detalleVentaRepository.save(detalle);

                prodTalla.setStock(prodTalla.getStock() - cantidad);
                productoTallaRepository.save(prodTalla);
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id_venta", ventaGuardada.getId_venta(),
                "numero_comprobante", serie + "-" + ventaGuardada.getNumero(),
                "total", totalVenta
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> listar() {
        List<Venta> listaCompleta = ventaRepository.findAll();
        List<Map<String, Object>> respuesta = new ArrayList<>();

        for (Venta v : listaCompleta) {
            Map<String, Object> map = new HashMap<>();
            map.put("id_venta", v.getId_venta());

            String clienteNombre = "Cliente General";
            if (v.getCliente() instanceof PersonaNatural pn) {
                clienteNombre = pn.getNombre() + " " + pn.getApellido();
            } else if (v.getCliente() instanceof PersonaJuridica pj) {
                clienteNombre = pj.getRazonSocial();
            }

            map.put("cliente_nombre", clienteNombre);
            map.put("monto_total", v.getTotal());
            map.put("fecha", v.getFecha());
            map.put("numero_comprobante", v.getSerie() + "-" + v.getNumero());
            map.put("estado", v.getEstado());
            respuesta.add(map);
        }

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/comprobante/{id}")
    public ResponseEntity<byte[]> descargarComprobantePdf(@PathVariable Integer id) {
        try {
            Venta venta = ventaRepository.findById(id).orElse(null);
            if (venta == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }

            byte[] pdfBytes = pdfServicio.obtenerVentaPDFBytes(venta);
            if (pdfBytes == null || pdfBytes.length == 0) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "comprobante_" + venta.getSerie() + "-" + venta.getNumero() + ".pdf");
            headers.setContentLength(pdfBytes.length);

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    private Integer obtenerEntero(Object valor) {
        if (valor == null) return null;
        try {
            return Integer.parseInt(valor.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<?> listarVentasPorUsuario(@PathVariable int idUsuario) {
        return ResponseEntity.ok(ventaServicio.listarVentasPorUsuario(idUsuario));
    }
}