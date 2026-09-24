package com.calzadosmorales.sales.rabbit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.calzadosmorales.sales.evento.NotificacionVentaEvento;

@Component
public class VentaMensajeProductor {

	private static final Logger log = LoggerFactory.getLogger(VentaMensajeProductor.class);

	@Autowired
	private RabbitTemplate rabbitTemplate;

	@Value("${venta.evento.exchange}")
	private String exchangeName;

	@Value("${venta.evento.routing}")
	private String routingKey;

	public void publicarVentaRegistrada(NotificacionVentaEvento evento) {
		try {
			rabbitTemplate.convertAndSend(exchangeName, routingKey, evento);
			log.info("Evento de venta publicada en RabbitMQ: comprobante={}", evento.getNumeroComprobante());
		} catch (Exception e) {
			log.error("No se pudo publicar el evento de venta en RabbitMQ: {}", e.getMessage(), e);
		}
	}
}