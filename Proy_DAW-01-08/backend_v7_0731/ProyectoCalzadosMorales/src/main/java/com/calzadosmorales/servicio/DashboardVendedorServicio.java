package com.calzadosmorales.servicio;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.calzadosmorales.repositorio.IVentaRepositorio;

@Service
public class DashboardVendedorServicio {

    @Autowired
    private IVentaRepositorio ventaRepo;

    public Map<String, Object> obtenerDatosDashboardVendedor(int idUsuario) {
        Map<String, Object> datos = new HashMap<>();

        Double ventasMes = ventaRepo.getVentasMes(idUsuario);
        datos.put("ventasMes", ventasMes != null ? ventasMes : 0.0);
        
        Double comision = ventaRepo.getComisionMes(idUsuario);
        datos.put("comision", comision != null ? comision : 0.0);
        
        Integer pares = ventaRepo.getParesVendidos(idUsuario);
        datos.put("paresVendidos", pares != null ? pares : 0);
        
        String producto = ventaRepo.getProductoEstrella(idUsuario);
        datos.put("productoStar", producto != null ? producto : "Sin ventas");
        
        String mejorCliente = ventaRepo.getMejorCliente(idUsuario);
        datos.put("mejorCliente", (mejorCliente != null && !mejorCliente.isEmpty()) 
                                   ? mejorCliente : "Sin registros");

        datos.put("datosBarras", ventaRepo.getRendimientoComparativo(idUsuario));        
     
        List<Object[]> datosGenero = ventaRepo.getVentasPorGenero(idUsuario);
        datos.put("categoriasTop", datosGenero);

        datos.put("ultimasVentasVendedor", ventaRepo.getUltimosSieteClientes(idUsuario));

        return datos;
    }
}