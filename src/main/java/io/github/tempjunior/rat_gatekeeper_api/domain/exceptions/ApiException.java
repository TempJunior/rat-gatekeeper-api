package io.github.tempjunior.rat_gatekeeper_api.domain.exceptions;

import lombok.Getter;

@Getter
public class ApiException extends RuntimeException {

    private final int status;
    private final String codigo;

    public ApiException(int status, String codigo, String message){
        super(message);
        this.status = status;
        this.codigo = codigo;
    }


}
