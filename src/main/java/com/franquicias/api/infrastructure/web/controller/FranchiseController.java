package com.franquicias.api.infrastructure.web.controller;

import java.util.List;
import java.util.UUID;

import com.franquicias.api.application.service.FranchiseService;
import com.franquicias.api.infrastructure.web.dto.CreateFranchiseRequest;
import com.franquicias.api.infrastructure.web.dto.FranchiseResponse;
import com.franquicias.api.infrastructure.web.dto.TopStockProductResponse;
import com.franquicias.api.infrastructure.web.dto.UpdateNameRequest;
import com.franquicias.api.infrastructure.web.mapper.FranchiseDtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import org.hibernate.validator.constraints.Range;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Franquicias")
@RestController
@RequestMapping("/api/franchises")
class FranchiseController {

	private static final Logger log = LoggerFactory.getLogger(FranchiseController.class);

	private static final String TOTAL_COUNT_HEADER = "X-Total-Count";

	private final FranchiseService franchiseService;

	FranchiseController(FranchiseService franchiseService) {
		this.franchiseService = franchiseService;
	}

	@Operation(summary = "Agregar una franquicia")
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	Mono<FranchiseResponse> create(@Valid @RequestBody CreateFranchiseRequest request) {
		return franchiseService.create(request.name())
			.doOnNext(franchise -> log.info("Franquicia creada: id={}", franchise.id()))
			.map(FranchiseDtoMapper::toResponse);
	}

	@Operation(summary = "Cambiar el nombre de una franquicia")
	@PatchMapping("/{franchiseId}/name")
	Mono<FranchiseResponse> rename(@PathVariable UUID franchiseId, @Valid @RequestBody UpdateNameRequest request) {
		return franchiseService.rename(franchiseId, request.name())
			.doOnNext(franchise -> log.info("Franquicia renombrada: id={}", franchise.id()))
			.map(FranchiseDtoMapper::toResponse);
	}

	/** Devuelve la página solicitada; el total de resultados viaja en el encabezado X-Total-Count. */
	@Operation(summary = "Consultar el producto con más stock de cada sucursal")
	@GetMapping("/{franchiseId}/top-stock-products")
	Mono<ResponseEntity<List<TopStockProductResponse>>> findTopStockProducts(@PathVariable UUID franchiseId,
			@RequestParam(defaultValue = "0") @PositiveOrZero(message = "La página no puede ser negativa") int page,
			@RequestParam(defaultValue = "20") @Range(min = 1, max = 100,
					message = "El tamaño debe estar entre {min} y {max}") int size) {
		return franchiseService.findTopStockProducts(franchiseId, page, size)
			.map(result -> ResponseEntity.ok()
				.header(TOTAL_COUNT_HEADER, String.valueOf(result.total()))
				.body(result.items().stream().map(FranchiseDtoMapper::toResponse).toList()));
	}

}
