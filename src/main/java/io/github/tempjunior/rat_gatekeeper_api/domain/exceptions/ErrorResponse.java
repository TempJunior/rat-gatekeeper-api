package io.github.tempjunior.rat_gatekeeper_api.domain.exceptions;

import com.fasterxml.jackson.annotation.JsonAlias;

public record ErrorResponse(
        String codigo,
        @JsonAlias("mensagem")
        String message
) {
}
