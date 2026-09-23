package com.calzadosmorales.apiREST;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.calzadosmorales.excepcion.ClienteInactivoException;
import com.calzadosmorales.excepcion.RecursoNoEncontradoException;
import com.calzadosmorales.modelo.*;
import com.calzadosmorales.repositorio.IVentaRepositorio;
import com.calzadosmorales.servicio.PdfServicio;
import com.calzadosmorales.servicio.VentaServicio;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/ventas")
public class VentaApiController {

    @Autowired private IVentaRepositorio ventaRepository;
    @Autowired private PdfServicio pdfServicio; 
    @Autowired private VentaServicio ventaServicio;

    @PostMapping
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> crear(@RequestBody Map<String, Object> requestBody) {
        try {
            Integer idCliente = obtenerEntero(requestBody.get("id_cliente"));
            Integer idUsuario = obtenerEntero(requestBody.get("id_usuario"));
            List<Map<String, Object>> detallesJson = (List<Map<String, Object>>) requestBody.get("detalles");

            String tipoComp = requestBody.getOrDefault("tipo_comprobante", "Boleta").toString();
            String metPago = requestBody.getOrDefault("metodo_pago", "Efectivo").toString();

            Venta venta = new Venta();
            venta.setTipoComprobante(tipoComp);
            venta.setMetodoPago(metPago);
            venta.setOrigen("WEB");

            Cliente cliente = new Cliente();
            if (idCliente != null) {
                cliente.setId_cliente(idCliente);
            }
            venta.setCliente(cliente);

            Usuario usuario = new Usuario();
            if (idUsuario != null) {
                usuario.setId_usuario(idUsuario);
            }
            venta.setUsuario(usuario);

            if (detallesJson != null) {
                for (Map<String, Object> det : detallesJson) {
                    DetalleVenta dv = new DetalleVenta();
                    ProductoTalla pt = new ProductoTalla();
                    pt.getId().setId_producto(obtenerEntero(det.get("id_producto")));
                    pt.getId().setId_talla(obtenerEntero(det.get("id_talla")));
                    dv.setProductoTalla(pt);

                    Object cantidad = det.get("cantidad");
                    dv.setCantidad(cantidad == null ? null : Integer.parseInt(cantidad.toString()));

                    Object precio = det.get("precio");
                    dv.setPrecio(precio == null ? null : new BigDecimal(precio.toString()));

                    venta.agregarDetalle(dv);
                }
            }

            Venta ventaGuardada = ventaServicio.registrarVenta(venta);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id_venta", ventaGuardada.getId_venta(),
                "numero_comprobante", ventaGuardada.getSerie() + "-" + ventaGuardada.getNumero(),
                "total", ventaGuardada.getTotal()
            ));

        } catch (RecursoNoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (ClienteInactivoException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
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