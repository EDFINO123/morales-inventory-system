package com.calzadosmorales.reporte;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"eureka.client.enabled=false",
		"jwt.secret=claveJwtDeCalzadosMoralesFase5SecretaSuperSegura123"})
class ReporteServiceApplicationTests {

	@Test
	void contextLoads() {
	}
}