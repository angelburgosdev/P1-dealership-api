package com.joyfe.dealership.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DealershipAlreadyExistsException extends DomainException {

    public DealershipAlreadyExistsException(String name) {
        super("Ya existe un concesionario con el nombre '" + name + "'");
    }
}
