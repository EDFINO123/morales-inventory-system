package com.calzadosmorales.notificacion.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfig {

	@Value("${venta.evento.exchange}")
	private String exchangeName;

	@Value("${venta.evento.queue}")
	private String queueName;

	@Value("${venta.evento.routing}")
	private String routingKey;

	@Bean
	public DirectExchange ventaEventoExchange() {
		return new DirectExchange(exchangeName, true, false);
	}

	@Bean
	public Queue ventaNotificacionQueue() {
		return new Queue(queueName, true);
	}

	@Bean
	public Binding ventaEventoBinding(Queue ventaNotificacionQueue, DirectExchange ventaEventoExchange) {
		return BindingBuilder.bind(ventaNotificacionQueue).to(ventaEventoExchange).with(routingKey);
	}

	@Bean
	public MessageConverter jsonMessageConverter() {
		return new JacksonJsonMessageConverter();
	}
}