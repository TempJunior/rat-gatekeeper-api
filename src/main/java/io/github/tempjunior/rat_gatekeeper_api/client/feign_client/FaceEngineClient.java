package io.github.tempjunior.rat_gatekeeper_api.client.feign_client;

import io.github.tempjunior.rat_gatekeeper_api.client.representation.response.EmbeddingResponse;
import io.github.tempjunior.rat_gatekeeper_api.client.representation.response.VerifyResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@FeignClient(name = "engine", url = "${rat-engine.engine.base-url}")
public interface FaceEngineClient {

    @PostMapping(value = "/v1/embeddings", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<EmbeddingResponse> createEmbedding(@RequestPart("file") MultipartFile file);

    @PostMapping(value = "/v1/verify", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<VerifyResponse> verify(@RequestPart("file") MultipartFile file, @RequestPart("embedding") String embedding, @RequestPart("model") String model);
}
