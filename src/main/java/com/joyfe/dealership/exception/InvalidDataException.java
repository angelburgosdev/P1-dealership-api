package com.joyfe.dealership.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// 400: los datos enviados no cumplen una regla del negocio (precio, km, año...).
// Las reglas se comprueban a mano en el servicio (Bean Validation se verá en el módulo 07).
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidDataException extends DomainException {

    public InvalidDataException(String message) {
        super(message);
    }
}
