package com.calzadosmorales.catalog.servicio;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.calzadosmorales.catalog.modelo.*;
import com.calzadosmorales.catalog.repositorio.*;

@Service
public class ProductoServicio {

    @Autowired
    private IProductoRepositorio productoRepo;
    @Autowired
    private ICategoriaRepositorio categoriaRepo;
    @Autowired
    private ITallaRepositorio tallaRepo;
    @Autowired
    private IColorRepositorio colorRepo;
    @Autowired
    private IMaterialRepositorio materialRepo;
    @Autowired
    private IProductoTallaRepositorio productoTallaRepo;

    public List<Producto> listarProductos() {
        return productoRepo.findAll();
    }

    @Transactional
    public void guardarProducto(Producto p) {

        List<ProductoTalla> tallasTemporales = p.getTallas();
        p.setTallas(new ArrayList<>());

        if (p.getImagenes() != null) {
            p.getImagenes().forEach(img -> img.setProducto(p));
        }

        Producto productoPersistido = productoRepo.save(p);

        if (tallasTemporales != null) {
            for (ProductoTalla pt : tallasTemporales) {
                pt.setProducto(productoPersistido);

                pt.getId().setId_producto(productoPersistido.getId_producto());
                productoTallaRepo.save(pt);
                productoPersistido.getTallas().add(pt);
            }
        }
    }

    public Producto buscarProducto(Integer id) {
        return productoRepo.findById(id).orElse(null);
    }

    public boolean existeProductoIgual(String nombre, Color color) {
        if (color == null || color.getId_color() == null) {
            return false;
        }
        return productoRepo.existsByNombreYColorId(nombre, color.getId_color());
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepo.findByEstado(true);
    }

    public List<Talla> listarTallas() {
        return tallaRepo.findByEstado(true);
    }

    public List<Color> listarColores() {
        return colorRepo.findByEstado(true);
    }

    public List<Material> listarMateriales() {
        return materialRepo.findByEstado(true);
    }

    public ProductoTalla buscarProductoTalla(Integer idProducto, Integer idTalla) {
        return productoTallaRepo.findById(new ProductoTallaKey(idProducto, idTalla)).orElse(null);
    }

    public ProductoTalla descontarStock(Integer idProducto, Integer idTalla, int cantidad) {
        ProductoTalla pt = buscarProductoTalla(idProducto, idTalla);
        if (pt == null) {
            throw new RuntimeException("Combinación producto/talla no encontrada: producto " + idProducto + ", talla " + idTalla);
        }
        if (pt.getStock() == null || pt.getStock() < cantidad) {
            throw new RuntimeException("Stock insuficiente para el producto ID: " + idProducto);
        }
        pt.setStock(pt.getStock() - cantidad);
        productoTallaRepo.save(pt);
        return pt;
    }

    public void reponerStock(Integer idProducto, Integer idTalla, int cantidad) {
        ProductoTalla pt = buscarProductoTalla(idProducto, idTalla);
        if (pt == null) {
            throw new RuntimeException("Combinación producto/talla no encontrada: producto " + idProducto + ", talla " + idTalla);
        }
        pt.setStock((pt.getStock() == null ? 0 : pt.getStock()) + cantidad);
        productoTallaRepo.save(pt);
    }
}