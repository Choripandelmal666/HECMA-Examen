package com.hecma.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.hecma.dto.Requests.PedidoRequest;
import com.hecma.dto.Responses.PedidoResponse;

@Service
public class TransbankService {
	private static final String API_PATH = "/rswebpaytransaction/api/webpay/v1.2/transactions";

	private final HecmaService hecmaService;
	private final EmailNotificationService emailNotificationService;
	private final ObjectMapper objectMapper;
	private final HttpClient httpClient = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(10))
			.build();

	@Value("${transbank.commerce-code}")
	private String commerceCode;

	@Value("${transbank.api-key}")
	private String apiKey;

	@Value("${transbank.environment}")
	private String environment;

	@Value("${transbank.return-url}")
	private String returnUrl;

	public TransbankService(HecmaService hecmaService, EmailNotificationService emailNotificationService,
			ObjectMapper objectMapper) {
		this.hecmaService = hecmaService;
		this.emailNotificationService = emailNotificationService;
		this.objectMapper = objectMapper;
	}

	public InicioPago iniciar(PedidoRequest request) {
		validarConfiguracion();
		PedidoResponse pedido = hecmaService.crearPedidoPendiente(request);
		String buyOrder = "HECMA-" + pedido.id;
		ObjectNode body = objectMapper.createObjectNode();
		body.put("buy_order", buyOrder);
		body.put("session_id", "hecma-" + UUID.randomUUID());
		body.put("amount", pedido.total.longValueExact());
		body.put("return_url", returnUrl);

		JsonNode respuesta = enviar("POST", API_PATH, body);
		String token = respuesta.path("token").asText();
		String url = respuesta.path("url").asText();
		if (token.isBlank() || url.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Transbank devolvió una respuesta incompleta.");
		}
		hecmaService.registrarTransbank(pedido.id, token, buyOrder);
		return new InicioPago(url, token);
	}

	public boolean confirmar(String token) {
		PedidoResponse pedidoExistente = hecmaService.buscarPedidoPorToken(token);
		if (pedidoExistente != null && "pagado".equals(pedidoExistente.estado)) {
			return true;
		}
		String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8);
		JsonNode respuesta;
		try {
			respuesta = enviar("PUT", API_PATH + "/" + encodedToken, null);
		} catch (ResponseStatusException exception) {
			if (exception.getReason() != null && exception.getReason().contains("aborted")) {
				hecmaService.cancelarTransbankPorToken(token);
			}
			throw exception;
		}
		JsonNode amount = respuesta.get("amount");
		boolean aprobado = hecmaService.confirmarTransbank(
				token,
				respuesta.path("buy_order").asText(),
				amount == null || amount.isNull() ? null : amount.decimalValue(),
				respuesta.path("response_code").asInt(Integer.MIN_VALUE),
				respuesta.path("status").asText());
		if (aprobado) {
			emailNotificationService.notificarPagoConfirmado(hecmaService.datosConfirmacionPedido(token));
		}
		return aprobado;
	}

	public void cancelar(String buyOrder) {
		hecmaService.cancelarTransbank(buyOrder);
	}

	private JsonNode enviar(String metodo, String path, JsonNode body) {
		try {
			HttpRequest.BodyPublisher contenido = body == null
					? HttpRequest.BodyPublishers.noBody()
					: HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body));
			HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl() + path))
				.timeout(Duration.ofSeconds(20))
				.header("Tbk-Api-Key-Id", commerceCode)
				.header("Tbk-Api-Key-Secret", apiKey)
				.header("Content-Type", "application/json")
				.method(metodo, contenido)
				.build();
			HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() < 200 || response.statusCode() >= 300) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
						"Transbank respondió HTTP " + response.statusCode() + ": " + response.body());
			}
			return objectMapper.readTree(response.body());
		} catch (IOException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No fue posible comunicarse con Transbank.");
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "La comunicación con Transbank fue interrumpida.");
		}
	}

	private void validarConfiguracion() {
		if (commerceCode.isBlank() || apiKey.isBlank()) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Transbank no está configurado.");
		}
		baseUrl();
	}

	private String baseUrl() {
		return switch (environment.toLowerCase()) {
			case "integration", "sandbox" -> "https://webpay3gint.transbank.cl";
			case "production", "produccion" -> "https://webpay3g.transbank.cl";
			default -> throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Entorno de Transbank inválido.");
		};
	}

	public record InicioPago(String url, String token) {}
}