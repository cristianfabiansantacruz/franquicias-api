package com.franquicias.api.infrastructure.web.controller;

import com.franquicias.api.application.service.FranchiseService;
import com.franquicias.api.infrastructure.web.dto.CreateFranchiseRequest;
import com.franquicias.api.infrastructure.web.dto.FranchiseResponse;
import com.franquicias.api.infrastructure.web.mapper.FranchiseDtoMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/franchises")
class FranchiseController {

	private static final Logger log = LoggerFactory.getLogger(FranchiseController.class);

	private final FranchiseService franchiseService;

	FranchiseController(FranchiseService franchiseService) {
		this.franchiseService = franchiseService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	Mono<FranchiseResponse> create(@Valid @RequestBody CreateFranchiseRequest request) {
		return franchiseService.create(request.name())
			.doOnNext(franchise -> log.info("Franquicia creada: id={}", franchise.id()))
			.map(FranchiseDtoMapper::toResponse);
	}

}
