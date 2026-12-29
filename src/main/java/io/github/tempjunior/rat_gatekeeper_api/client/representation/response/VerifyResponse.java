package io.github.tempjunior.rat_gatekeeper_api.client.representation.response;

public record VerifyResponse(
        boolean match,
        double similarity,
        double threshold,
        String model
) {
}
