package io.github.tempjunior.rat_gatekeeper_api.domain.exceptions;

import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class FaceEngineErrorDecoder implements ErrorDecoder {

    private final ObjectMapper mapper;

    @Override
    public Exception decode(String method, Response response) {
        if (response.status() < 500 && response.body() != null) {
            try (var body = response.body().asInputStream()) {
                ErrorResponse erro = mapper.readValue(body, ErrorResponse.class);
                if (erro.codigo() != null) {
                    return new ApiException(response.status(), erro.codigo(), erro.message());
                }
            } catch (Exception e) {
                // o corpo não veio no formato combinado: cai no erro genérico abaixo
            }
        }
        return new ApiException(502, "ERRO_NO_MOTOR", "O motor facial respondeu com um erro inesperado.");
    }
}
