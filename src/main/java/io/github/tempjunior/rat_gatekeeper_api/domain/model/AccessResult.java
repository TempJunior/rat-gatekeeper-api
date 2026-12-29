package io.github.tempjunior.rat_gatekeeper_api.domain.model;

public record AccessResult(boolean allowed, String reason) {
}
