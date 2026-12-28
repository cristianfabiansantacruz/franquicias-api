package com.franquicias.api.application.service.impl;

import java.util.UUID;

import com.franquicias.api.application.service.BranchService;
import com.franquicias.api.domain.exception.NotFoundException;
import com.franquicias.api.domain.model.Branch;
import com.franquicias.api.domain.model.Name;
import com.franquicias.api.domain.repository.BranchRepository;
import com.franquicias.api.domain.repository.FranchiseRepository;
import reactor.core.publisher.Mono;

import org.springframework.stereotype.Service;

@Service
class BranchServiceImpl implements BranchService {

	private final FranchiseRepository franchises;

	private final BranchRepository branches;

	BranchServiceImpl(FranchiseRepository franchises, BranchRepository branches) {
		this.franchises = franchises;
		this.branches = branches;
	}

	@Override
	public Mono<Branch> add(UUID franchiseId, String name) {
		return Mono.fromSupplier(() -> Branch.create(franchiseId, new Name(name)))
			.flatMap(branch -> franchises.exists(franchiseId)
				.filter(Boolean::booleanValue)
				.switchIfEmpty(Mono.error(() -> NotFoundException.franchise(franchiseId)))
				.flatMap(found -> branches.insert(branch)));
	}

	@Override
	public Mono<Branch> rename(UUID franchiseId, UUID id, String name) {
		return Mono.fromSupplier(() -> new Name(name))
			.flatMap(newName -> branches.updateName(franchiseId, id, newName))
			.switchIfEmpty(Mono.error(() -> NotFoundException.branch(franchiseId, id)));
	}

}
