package com.calzadosmorales.sales.excepcion;

public class ClienteInactivoException extends RuntimeException {

    public ClienteInactivoException(String mensaje) {
        super(mensaje);
    }
}