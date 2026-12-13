package com.joyfe.dealership.exception;

// Excepción base del dominio: todas las excepciones del proyecto heredan de ella.
// Es RuntimeException para no tener que declararla con throws en cada método.
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
