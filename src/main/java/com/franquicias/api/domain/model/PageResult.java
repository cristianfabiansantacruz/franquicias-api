package com.franquicias.api.domain.model;

import java.util.List;

/** Una página de resultados y el total disponible sin paginar. */
public record PageResult<T>(List<T> items, long total) {
}
