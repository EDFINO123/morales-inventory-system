package com.calzadosmorales.sales.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "cliente")
@Data
@Inheritance(strategy = InheritanceType.JOINED)
public class Cliente {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id_cliente;

	@NotBlank(message = "La dirección es obligatoria.")
	@Column(length = 100)
	private String direccion;

	@Pattern(regexp = "[0-9]{9}", message = "El teléfono es obligatorio y debe tener 9 dígitos.")
	@Column(unique = true, length = 9)
	private String telefono;

	@NotBlank(message = "El email es obligatorio.")
	@Email(message = "Formato inválido (ejemplo@correo.com).")
	@Column(unique = true, length = 50)
	private String email;

	private LocalDate fecha_registro;
	private Boolean estado;

	@PrePersist
	public void prePersist() {
		this.fecha_registro = LocalDate.now();
		this.estado = true;
	}
}