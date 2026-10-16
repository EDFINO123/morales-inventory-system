package com.calzadosmorales.sales.apiREST;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.calzadosmorales.sales.excepcion.ClienteInactivoException;
import com.calzadosmorales.sales.excepcion.RecursoNoEncontradoException;
import com.calzadosmorales.sales.modelo.*;
import com.calzadosmorales.sales.repositorio.IVentaRepositorio;
import com.calzadosmorales.sales.seguridad.ActorSeguridad;
import com.calzadosmorales.sales.servicio.PdfServicio;
import com.calzadosmorales.sales.servicio.VentaServicio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@RestController
@RequestMapping("/api/ventas")
public class VentaApiController {

    @Autowired
    private IVentaRepositorio ventaRepository;
    @Autowired
    private PdfServicio pdfServicio;
    @Autowired
    private VentaServicio ventaServicio;
    @Autowired
    private ActorSeguridad actorSeguridad;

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
            venta.setIdUsuario(idUsuario);
            venta.setNombreVendedor(requestBody.get("nombre_vendedor") != null
                    ? requestBody.get("nombre_vendedor").toString() : null);

            Cliente cliente = new Cliente();
            if (idCliente != null) {
                cliente.setId_cliente(idCliente);
            }
            venta.setCliente(cliente);

            if (detallesJson != null) {
                for (Map<String, Object> det : detallesJson) {
                    DetalleVenta dv = new DetalleVenta();
                    dv.setIdProducto(obtenerEntero(det.get("id_producto")));
                    dv.setIdTalla(obtenerEntero(det.get("id_talla")));
                    dv.setNombreProducto(det.get("nombre_producto") != null ? det.get("nombre_producto").toString() : null);
                    dv.setTalla(det.get("talla") != null ? det.get("talla").toString() : null);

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
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(cuerpoError(e.getMessage()));
        } catch (ClienteInactivoException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cuerpoError(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cuerpoError(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(cuerpoError(e.getMessage()));
        }
    }

    @PatchMapping("/{id}/anular")
    public ResponseEntity<?> anular(@PathVariable Integer id,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        try {
            // idUsuario y rol se obtienen del JWT validado, no de datos del cliente.
            ActorSeguridad.Actor actor = actorSeguridad.obtener(authorization);
            Venta venta = ventaServicio.anularVenta(id, actor.idUsuario(), actor.rol());

            return ResponseEntity.ok(Map.of(
                    "id_venta", venta.getId_venta(),
                    "estado", venta.getEstado(),
                    "mensaje", "Comprobante anulado correctamente"));

        } catch (RecursoNoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(cuerpoError(e.getMessage()));
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(cuerpoError(e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(cuerpoError(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cuerpoError(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(cuerpoError(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> listar() {
        List<Venta> listaCompleta = ventaRepository.findAll();
        List<Map<String, Object>> respuesta = new ArrayList<>();

        for (Venta v : listaCompleta) {
            respuesta.add(mapResumen(v));
        }

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<?> listarVentasPorUsuario(@PathVariable int idUsuario) {
        List<Venta> lista = ventaServicio.listarVentasPorUsuario(idUsuario);
        List<Map<String, Object>> respuesta = new ArrayList<>();
        for (Venta v : lista) {
            respuesta.add(mapConsulta(v));
        }
        return ResponseEntity.ok(respuesta);
    }

    // Endpoint de consulta completo para reportes (consumido por reporte-service via Feign).
    // Devuelve cada venta con su cliente, comprobante y detalle (productos y tallas).
    @GetMapping("/consulta")
    public ResponseEntity<?> consultarVentas(@RequestParam(required = false) String inicio,
            @RequestParam(required = false) String fin) {
        LocalDate fechaInicio = parseFecha(inicio);
        LocalDate fechaFin = parseFecha(fin);
        List<Venta> ventas = ventaServicio.listarVentasConsulta(fechaInicio, fechaFin);
        List<Map<String, Object>> respuesta = new ArrayList<>();
        for (Venta v : ventas) {
            respuesta.add(mapConsulta(v));
        }
        return ResponseEntity.ok(respuesta);
    }

    private LocalDate parseFecha(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(valor);
        } catch (Exception e) {
            return null;
        }
    }

    private Map<String, Object> mapConsulta(Venta v) {
        Map<String, Object> map = new HashMap<>();
        map.put("id_venta", v.getId_venta());
        map.put("fecha", v.getFecha());
        map.put("total", v.getTotal());
        map.put("estado", v.getEstado());
        map.put("tipo_comprobante", v.getTipoComprobante());
        map.put("serie", v.getSerie());
        map.put("numero", v.getNumero());
        map.put("metodo_pago", v.getMetodoPago());
        map.put("id_usuario", v.getIdUsuario());
        map.put("vendedor", v.getNombreVendedor());

        Map<String, Object> cliente = new HashMap<>();
        String nombreCliente = "Cliente General";
        String documento = null;
        if (v.getCliente() instanceof PersonaNatural pn) {
            nombreCliente = pn.getNombre() + " " + pn.getApellido();
            documento = pn.getDni();
        } else if (v.getCliente() instanceof PersonaJuridica pj) {
            nombreCliente = pj.getRazonSocial();
            documento = pj.getRuc();
        }
        cliente.put("id_cliente", v.getCliente() != null ? v.getCliente().getId_cliente() : null);
        cliente.put("nombre", nombreCliente);
        cliente.put("documento", documento);
        cliente.put("telefono", v.getCliente() != null ? v.getCliente().getTelefono() : null);
        cliente.put("email", v.getCliente() != null ? v.getCliente().getEmail() : null);
        map.put("cliente", cliente);

        List<Map<String, Object>> detalles = new ArrayList<>();
        if (v.getDetalles() != null) {
            for (DetalleVenta d : v.getDetalles()) {
                Map<String, Object> det = new HashMap<>();
                det.put("id_producto", d.getIdProducto());
                det.put("id_talla", d.getIdTalla());
                det.put("nombre_producto", d.getNombreProducto());
                det.put("talla", d.getTalla());
                det.put("cantidad", d.getCantidad());
                det.put("precio", d.getPrecio());
                det.put("subtotal", d.getSubtotal());
                detalles.add(det);
            }
        }
        map.put("detalles", detalles);
        return map;
    }

    private Map<String, Object> mapResumen(Venta v) {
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
        map.put("vendedor", v.getNombreVendedor());
        return map;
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

    // Map.of lanzaria NullPointerException si el mensaje es nulo, y esa
    // excepcion escaparia del catch terminando enmascarada en /error.
    private Map<String, Object> cuerpoError(String mensaje) {
        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("error", mensaje != null ? mensaje : "Error interno del servidor");
        return cuerpo;
    }
}