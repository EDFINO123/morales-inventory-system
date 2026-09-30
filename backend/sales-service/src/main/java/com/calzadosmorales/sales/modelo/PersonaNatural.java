package com.calzadosmorales.sales.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

@Entity
@Table(name = "persona_natural")
@Data
@PrimaryKeyJoinColumn(name = "id_cliente")
public class PersonaNatural extends Cliente {

	@Pattern(regexp = "[0-9]{8}", message = "El DNI es obligatorio y debe tener 8 dígitos.")
	@Column(unique = true, length = 8)
	private String dni;

	@Size(min = 2, message = "El nombre es obligatorio (min. 2 letras).")
	private String nombre;

	@Size(min = 2, message = "El apellido es obligatorio (min. 2 letras).")
	private String apellido;

	@NotNull(message = "Seleccione un género.")
	private Integer genero;
}