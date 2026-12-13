package com.finansmart.security;

public record UsuarioPrincipal(Long id, String correo, String nombre, String rol) {
    public boolean isAdministrador() {
        return "administrador".equalsIgnoreCase(rol);
    }
}
