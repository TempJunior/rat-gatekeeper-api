package io.github.tempjunior.rat_gatekeeper_api.domain.exceptions;

public record ErrorResponse(
        String codigo,
        String message
) {
}
