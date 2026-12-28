package com.franquicias.api.application.service;

import java.util.UUID;

import com.franquicias.api.domain.model.Branch;
import reactor.core.publisher.Mono;

public interface BranchService {

	Mono<Branch> add(UUID franchiseId, String name);

	Mono<Branch> rename(UUID franchiseId, UUID id, String name);

}
