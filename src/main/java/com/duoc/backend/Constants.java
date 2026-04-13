package com.duoc.backend;

/**
 * Valores fijos compartidos por seguridad y JWT (sin secretos).
 */
public final class Constants {

    private Constants() {
    }

    public static final String LOGIN_URL = "/login";

    /** Nombre de la cabecera HTTP donde viaja el token (estándar "Authorization"). */
    public static final String HEADER_AUTHORIZATION = "Authorization";

    public static final String TOKEN_BEARER_PREFIX = "Bearer ";
}
