package com.hecma.controller;

import java.net.URI;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hecma.dto.Requests.PedidoRequest;
import com.hecma.service.TransbankService;

@RestController
@RequestMapping("/api/pagos/transbank")
public class PagoController {
	private static final Logger logger = LoggerFactory.getLogger(PagoController.class);
	private final TransbankService transbankService;
	private final String frontendUrl;

	public PagoController(TransbankService transbankService,
			@Value("${hecma.frontend-url}") String frontendUrl) {
		this.transbankService = transbankService;
		this.frontendUrl = frontendUrl.replaceAll("/+$", "");
	}

	@PostMapping("/iniciar")
	public TransbankService.InicioPago iniciar(@RequestBody PedidoRequest request) {
		return transbankService.iniciar(request);
	}

	@RequestMapping(path = "/retorno", method = {RequestMethod.GET, RequestMethod.POST})
	public ResponseEntity<Void> retorno(
			@RequestParam(name = "token_ws", required = false) String token,
			@RequestParam(name = "TBK_TOKEN", required = false) String tokenCancelacion,
			@RequestParam(name = "TBK_ORDEN_COMPRA", required = false) String buyOrder) {
		boolean aprobado = false;
		if (token != null && !token.isBlank()) {
			try {
				aprobado = transbankService.confirmar(token);
			} catch (RuntimeException exception) {
				logger.warn("No se pudo confirmar el pago Transbank del token {}", token, exception);
				aprobado = false;
			}
		} else if (tokenCancelacion != null && buyOrder != null) {
			transbankService.cancelar(buyOrder);
		}
		URI destino = URI.create(frontendUrl + (aprobado ? "/compra-exito" : "/compra-error"));
		return ResponseEntity.status(HttpStatus.SEE_OTHER).location(destino).build();
	}
}