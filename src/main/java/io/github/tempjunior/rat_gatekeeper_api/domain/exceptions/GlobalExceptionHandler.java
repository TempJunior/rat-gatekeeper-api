package io.github.tempjunior.rat_gatekeeper_api.domain.exceptions;

import feign.RetryableException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ErrorResponse> handleApi(ApiException e){
        return build(e.getStatus(), e.getCodigo(), e.getMessage());
    }

    @ExceptionHandler(RetryableException.class)   // motor desligado ou lento demais
    ResponseEntity<ErrorResponse> handleEngineOffline(RetryableException e) {
        return build(503, "MOTOR_INDISPONIVEL", "O motor facial não respondeu. Tente de novo.");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<ErrorResponse> handleTooLarge(MaxUploadSizeExceededException e) {
        return build(413, "IMAGEM_GRANDE_DEMAIS", "Envie uma foto de até 5 MB.");
    }

    private ResponseEntity<ErrorResponse> build(int status, String codigo, String mensagem) {
        return ResponseEntity.status(status).body(new ErrorResponse(codigo, mensagem));
    }
}
