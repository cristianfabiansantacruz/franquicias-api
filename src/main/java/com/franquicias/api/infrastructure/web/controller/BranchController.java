package com.franquicias.api.infrastructure.web.controller;

import java.util.UUID;

import com.franquicias.api.application.service.BranchService;
import com.franquicias.api.infrastructure.web.dto.BranchResponse;
import com.franquicias.api.infrastructure.web.dto.CreateBranchRequest;
import com.franquicias.api.infrastructure.web.dto.UpdateNameRequest;
import com.franquicias.api.infrastructure.web.mapper.BranchDtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Sucursales")
@RestController
@RequestMapping("/api/franchises/{franchiseId}/branches")
class BranchController {

	private static final Logger log = LoggerFactory.getLogger(BranchController.class);

	private final BranchService branchService;

	BranchController(BranchService branchService) {
		this.branchService = branchService;
	}

	@Operation(summary = "Agregar una sucursal")
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	Mono<BranchResponse> add(@PathVariable UUID franchiseId, @Valid @RequestBody CreateBranchRequest request) {
		return branchService.add(franchiseId, request.name())
			.doOnNext(branch -> log.info("Sucursal agregada: id={}, franquicia={}", branch.id(), franchiseId))
			.map(BranchDtoMapper::toResponse);
	}

	@Operation(summary = "Cambiar el nombre de una sucursal")
	@PatchMapping("/{branchId}/name")
	Mono<BranchResponse> rename(@PathVariable UUID franchiseId, @PathVariable UUID branchId,
			@Valid @RequestBody UpdateNameRequest request) {
		return branchService.rename(franchiseId, branchId, request.name())
			.doOnNext(branch -> log.info("Sucursal renombrada: id={}, franquicia={}", branch.id(), franchiseId))
			.map(BranchDtoMapper::toResponse);
	}

}
