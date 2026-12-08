package com.sergiocuervo.restaurant.domain.exception;

/**
 * Se lanza cuando una operación viola una regla del negocio
 * (por ejemplo, pagar un pedido que todavía no se ha servido).
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
