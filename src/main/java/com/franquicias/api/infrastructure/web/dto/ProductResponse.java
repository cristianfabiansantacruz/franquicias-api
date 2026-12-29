package com.franquicias.api.infrastructure.web.dto;

import java.util.UUID;

public record ProductResponse(UUID id, UUID branchId, String name, int stock) {
}
