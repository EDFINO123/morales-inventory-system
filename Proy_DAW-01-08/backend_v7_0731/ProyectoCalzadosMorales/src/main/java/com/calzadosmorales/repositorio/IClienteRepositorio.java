package com.calzadosmorales.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import com.calzadosmorales.modelo.Cliente;

public interface IClienteRepositorio extends JpaRepository<Cliente, Integer> {
	
    Cliente findByEmail(String email);
    
    Cliente findByTelefono(String telefono);

    @Query("SELECT c FROM Cliente c WHERE c.id_cliente IN " +
           "(SELECT pn.id_cliente FROM PersonaNatural pn WHERE pn.dni = :numDocumento) OR " +
           "c.id_cliente IN (SELECT pj.id_cliente FROM PersonaJuridica pj WHERE pj.ruc = :numDocumento)")
    Optional<Cliente> findByNumDocumento(@Param("numDocumento") String numDocumento);	
    
    @Query(value = "SELECT c.* FROM cliente c " +
                   "LEFT JOIN persona_natural pn ON c.id_cliente = pn.id_cliente " +
                   "LEFT JOIN persona_juridica pj ON c.id_cliente = pj.id_cliente " +
                   "WHERE (:filtro = '' OR pn.nombre LIKE CONCAT('%', :filtro, '%') " +
                   "OR pn.apellido LIKE CONCAT('%', :filtro, '%') " +
                   "OR pn.dni LIKE CONCAT('%', :filtro, '%') " +
                   "OR pj.ruc LIKE CONCAT('%', :filtro, '%') " +
                   "OR pj.razon_social LIKE CONCAT('%', :filtro, '%'))", 
           nativeQuery = true)
    List<Cliente> buscarPorFiltro(@Param("filtro") String filtro);

}