package com.example.demo.seguridad;

/** Fila de la lista de usuarios. Nunca incluye la contraseña (ni cifrada). */
public record UsuarioResumen(int id, String nombre, String correo, String rol) {
    /** Nombre legible del rol (Administrador / Personal de ventas); si no se reconoce, el código tal cual. */
    public String rolEtiqueta() {
        return Rol.esValido(rol) ? Rol.valueOf(rol).getEtiqueta() : rol;
    }
}
