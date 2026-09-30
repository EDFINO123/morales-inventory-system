package com.calzadosmorales.sales.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

@Entity
@Table(name = "persona_juridica")
@Data
@PrimaryKeyJoinColumn(name = "id_cliente")
public class PersonaJuridica extends Cliente {

	@Pattern(regexp = "[0-9]{11}", message = "El RUC es obligatorio y debe tener 11 dígitos.")
	@Column(unique = true, length = 11)
	private String ruc;

	@NotBlank(message = "La Razón Social es obligatoria.")
	@Column(unique = true, length = 60)
	private String razonSocial;

	@NotBlank(message = "El Representante Legal es obligatorio.")
	private String repreLegal;
}