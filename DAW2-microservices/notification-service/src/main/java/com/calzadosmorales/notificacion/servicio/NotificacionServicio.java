package com.calzadosmorales.notificacion.servicio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.calzadosmorales.notificacion.evento.NotificacionVentaEvento;

@Service
public class NotificacionServicio {

	private static final Logger log = LoggerFactory.getLogger(NotificacionServicio.class);

	public void notificarVentaRegistrada(NotificacionVentaEvento evento) {
		log.info("=========== NOTIFICACION DE VENTA REGISTRADA ===========");
		log.info("idVenta: {}", evento.getIdVenta());
		log.info("Numero de comprobante: {}", evento.getNumeroComprobante());
		log.info("Vendedor (idUsuario {}): {}", evento.getIdUsuario(), evento.getNombreVendedor());
		log.info("Cliente: {}", evento.getClienteNombre());
		log.info("Total: {}", evento.getTotal());
		log.info("Fecha: {}", evento.getFecha());
		log.info("=======================================================");
	}
}