package com.hecma.service;

import java.text.NumberFormat;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.hecma.dto.Responses.MensajeResponse;
import com.hecma.dto.Responses.PedidoItemResponse;
import com.hecma.dto.Responses.PedidoResponse;

@Service
public class EmailNotificationService {
	private static final Logger logger = LoggerFactory.getLogger(EmailNotificationService.class);

	private final JavaMailSender mailSender;
	private final String mailUsername;
	private final String mailFrom;
	private final String contactRecipient;

	public EmailNotificationService(
			JavaMailSender mailSender,
			@Value("${spring.mail.username:}") String mailUsername,
			@Value("${hecma.mail.from:}") String mailFrom,
			@Value("${hecma.mail.contact-to}") String contactRecipient) {
		this.mailSender = mailSender;
		this.mailUsername = mailUsername;
		this.mailFrom = mailFrom;
		this.contactRecipient = contactRecipient;
	}

	public void notificarContacto(MensajeResponse mensaje) {
		SimpleMailMessage correo = nuevoCorreo();
		correo.setTo(contactRecipient);
		correo.setSubject("Nuevo mensaje desde el formulario de HECMA");
		correo.setText("Nombre: " + mensaje.nombre
				+ "\nCorreo de respuesta: " + (mensaje.correo == null ? "No informado" : mensaje.correo)
				+ "\n\nMensaje:\n" + mensaje.comentario);
		if (mensaje.correo != null && !mensaje.correo.isBlank()) {
			correo.setReplyTo(mensaje.correo);
		}
		enviar(correo, "aviso de contacto");
	}

	public void notificarPagoConfirmado(HecmaService.DatosConfirmacionPedido datos) {
		if (datos.correo() == null || datos.correo().isBlank()) {
			logger.warn("El pedido {} no tiene correo para enviar confirmación.", datos.pedido().id);
			return;
		}
		PedidoResponse pedido = datos.pedido();
		SimpleMailMessage correo = nuevoCorreo();
		correo.setTo(datos.correo());
		correo.setSubject("Pago confirmado - Pedido HECMA #" + pedido.id);
		StringBuilder detalle = new StringBuilder()
				.append("Hola ").append(pedido.nombre).append(",\n\n")
				.append("Confirmamos la recepción de tu pago. Estos son los datos de tu pedido:\n")
				.append("Pedido: #").append(pedido.id).append('\n')
				.append("Dirección de entrega: ").append(pedido.direccion).append("\n\n")
				.append("Productos:\n");
		for (PedidoItemResponse item : pedido.items) {
			detalle.append("- ").append(item.nombre)
					.append(" x ").append(item.cantidad)
					.append(": ").append(formatearMonto(item.precio.multiply(java.math.BigDecimal.valueOf(item.cantidad))))
					.append('\n');
		}
		detalle.append("\nTotal pagado: ").append(formatearMonto(pedido.total))
				.append("\nEstado: Pagado\n\nGracias por comprar en HECMA.");
		correo.setText(detalle.toString());
		enviar(correo, "confirmación de pago");
	}

	private SimpleMailMessage nuevoCorreo() {
		SimpleMailMessage correo = new SimpleMailMessage();
		String remitente = mailFrom.isBlank() ? mailUsername : mailFrom;
		if (!remitente.isBlank()) {
			correo.setFrom(remitente);
		}
		return correo;
	}

	private String formatearMonto(java.math.BigDecimal monto) {
		return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).format(monto);
	}

	private void enviar(SimpleMailMessage correo, String tipo) {
		try {
			mailSender.send(correo);
		} catch (MailException | IllegalArgumentException exception) {
			logger.error("No fue posible enviar el {}.", tipo, exception);
		}
	}
}
