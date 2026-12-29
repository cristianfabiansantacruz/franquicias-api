package com.franquicias.api.infrastructure.web.dto;

import java.util.UUID;

public record BranchResponse(UUID id, UUID franchiseId, String name) {
}
