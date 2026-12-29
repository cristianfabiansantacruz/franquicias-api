package com.franquicias.api.infrastructure.web.handler;

import java.util.LinkedHashMap;
import java.util.Map;

import com.franquicias.api.domain.exception.DuplicateNameException;
import com.franquicias.api.domain.exception.InvalidDataException;
import com.franquicias.api.domain.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.reactive.result.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;

/**
 * Convierte las excepciones en respuestas con el formato estándar Problem Details.
 * La clase base resuelve los errores propios de HTTP, como 405 o 415.
 */
@RestControllerAdvice
class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(NotFoundException.class)
	ProblemDetail handleNotFound(NotFoundException ex) {
		log.warn("Recurso no encontrado: {}", ex.getMessage());
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler(DuplicateNameException.class)
	ProblemDetail handleDuplicateName(DuplicateNameException ex) {
		log.warn("Nombre repetido: {}", ex.getMessage());
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
	}

	@ExceptionHandler(InvalidDataException.class)
	ProblemDetail handleInvalidData(InvalidDataException ex) {
		log.warn("Datos inválidos: {}", ex.getMessage());
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	@ExceptionHandler(Exception.class)
	ProblemDetail handleUnexpected(Exception ex) {
		log.error("Error inesperado", ex);
		return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado");
	}

	/** Falló la validación de algún campo del body. */
	@Override
	protected Mono<ResponseEntity<Object>> handleWebExchangeBindException(WebExchangeBindException ex,
			HttpHeaders headers, HttpStatusCode status, ServerWebExchange exchange) {
		Map<String, String> errors = new LinkedHashMap<>();
		ex.getFieldErrors().forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
		log.warn("Datos inválidos: {}", errors);
		var problem = ProblemDetail.forStatusAndDetail(status, "Hay campos con datos inválidos");
		problem.setProperty("errors", errors);
		return handleExceptionInternal(ex, problem, headers, status, exchange);
	}

	/** El body no se puede leer o un parámetro no tiene el formato esperado. */
	@Override
	protected Mono<ResponseEntity<Object>> handleServerWebInputException(ServerWebInputException ex,
			HttpHeaders headers, HttpStatusCode status, ServerWebExchange exchange) {
		log.warn("Solicitud mal formada: {}", ex.getReason());
		var problem = ProblemDetail.forStatusAndDetail(status, "El body o los parámetros no tienen un formato válido");
		return handleExceptionInternal(ex, problem, headers, status, exchange);
	}

	/** Falló la validación de un parámetro de la URL, como la paginación. */
	@Override
	protected Mono<ResponseEntity<Object>> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
			HttpHeaders headers, HttpStatusCode status, ServerWebExchange exchange) {
		Map<String, String> errors = new LinkedHashMap<>();
		ex.getParameterValidationResults()
			.forEach(result -> errors.putIfAbsent(result.getMethodParameter().getParameterName(),
					result.getResolvableErrors().getFirst().getDefaultMessage()));
		log.warn("Parámetros inválidos: {}", errors);
		var problem = ProblemDetail.forStatusAndDetail(status, "Hay parámetros con datos inválidos");
		problem.setProperty("errors", errors);
		return handleExceptionInternal(ex, problem, headers, status, exchange);
	}

}
