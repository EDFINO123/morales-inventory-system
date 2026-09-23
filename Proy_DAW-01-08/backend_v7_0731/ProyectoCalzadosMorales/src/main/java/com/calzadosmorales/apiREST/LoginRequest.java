package com.calzadosmorales.apiREST;

import lombok.Data;

@Data
public class LoginRequest {
    private String usuario;
    private String clave;
}