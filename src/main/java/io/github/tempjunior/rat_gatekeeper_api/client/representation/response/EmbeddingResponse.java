package io.github.tempjunior.rat_gatekeeper_api.client.representation.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record EmbeddingResponse(
        float[] embedding,
        String model,
        @JsonProperty("det_score")
        double detScore
) {
}
