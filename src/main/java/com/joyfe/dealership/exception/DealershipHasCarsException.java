package com.joyfe.dealership.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DealershipHasCarsException extends DomainException {

    public DealershipHasCarsException(Long id, long carCount) {
        super("No se puede borrar el concesionario " + id + ": todavía tiene " + carCount + " coche(s)");
    }
}
