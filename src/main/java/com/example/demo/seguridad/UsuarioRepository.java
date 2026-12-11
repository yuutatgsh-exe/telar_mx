package com.example.demo.seguridad;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioRepository {
    private final JdbcTemplate jdbc;

    public UsuarioRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Optional<UsuarioAcceso> buscarPorCorreo(String correo) {
        List<UsuarioAcceso> usuarios = jdbc.query("""
            SELECT nombre, correo, contrasena, rol
            FROM usuario WHERE correo = ? LIMIT 1
            """, (rs, rowNum) -> new UsuarioAcceso(
                rs.getString("nombre"), rs.getString("correo"),
                rs.getString("contrasena"), rs.getString("rol")), correo);
        return usuarios.stream().findFirst();
    }

    public boolean existeCorreo(String correo) {
        Integer total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM usuario WHERE correo = ?", Integer.class, correo);
        return total != null && total > 0;
    }

    /** Lista las cuentas (sin contraseña). Si hay texto, filtra por nombre o correo. */
    public List<UsuarioResumen> listar(String busqueda) {
        String sql = "SELECT id_usuario, nombre, correo, rol FROM usuario";
        org.springframework.jdbc.core.RowMapper<UsuarioResumen> mapa = (rs, n) -> new UsuarioResumen(
                rs.getInt("id_usuario"), rs.getString("nombre"), rs.getString("correo"), rs.getString("rol"));
        if (busqueda == null || busqueda.isBlank()) {
            return jdbc.query(sql + " ORDER BY nombre", mapa);
        }
        String patron = "%" + busqueda.trim() + "%";
        return jdbc.query(sql + " WHERE nombre LIKE ? OR correo LIKE ? ORDER BY nombre", mapa, patron, patron);
    }

    public int contar() {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM usuario", Integer.class);
        return total == null ? 0 : total;
    }

    public void crear(String nombre, String correo, String contrasenaCifrada, String rol) {
        jdbc.update("INSERT INTO usuario (nombre, correo, contrasena, rol) VALUES (?, ?, ?, ?)",
                nombre, correo, contrasenaCifrada, rol);
    }
}
