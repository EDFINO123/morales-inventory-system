package com.calzadosmorales.notificacion.rabbit;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.calzadosmorales.notificacion.evento.NotificacionVentaEvento;
import com.calzadosmorales.notificacion.servicio.NotificacionServicio;

@Component
public class VentaNotificacionListener {

	@Autowired
	private NotificacionServicio notificacionServicio;

	@RabbitListener(queues = "${venta.evento.queue}")
	public void onVentaRegistrada(NotificacionVentaEvento evento) {
		notificacionServicio.notificarVentaRegistrada(evento);
	}
}