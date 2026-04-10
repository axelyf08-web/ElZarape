package mx.utleon.elzarape.controlador;

import mx.utleon.elzarape.modelo.Conexion;
import mx.utleon.elzarape.modelo.Usuario;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Archivo: UsuarioControlador.java Proyecto: El Zarape Autor: Axel Oliva
 */
public class UsuarioControlador {

    private Conexion conexion;

    public UsuarioControlador() {
        conexion = new Conexion();
    }

    /* ── LOGIN (RF01) ─────────────────────────────────────────────── */
    public Usuario login(String nombre, String contrasenia) {
        Usuario usuario = null;
        String sql = "SELECT idUsuario, nombre, contrasenia, activo "
                + "FROM usuario "
                + "WHERE nombre = ? AND contrasenia = ? AND activo = 1";
        conexion.open();
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            ps.setString(1, nombre);
            ps.setString(2, contrasenia);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                usuario = new Usuario();
                usuario.setIdUsuario(rs.getInt("idUsuario"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setContrasenia(rs.getString("contrasenia"));
                usuario.setActivo(rs.getInt("activo"));
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error login: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return usuario;
    }

    /* ── LISTAR (RDF0304) ─────────────────────────────────────────── */
    public List<Usuario> listar(String filtro) {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT idUsuario, nombre, contrasenia, activo FROM usuario";
        if (filtro != null && !filtro.isEmpty()) {
            sql = sql + " WHERE nombre LIKE ?";
        }
        conexion.open();
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            if (filtro != null && !filtro.isEmpty()) {
                ps.setString(1, "%" + filtro + "%");
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("idUsuario"));
                u.setNombre(rs.getString("nombre"));
                u.setContrasenia(rs.getString("contrasenia"));
                u.setActivo(rs.getInt("activo"));
                lista.add(u);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error listar usuarios: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return lista;
    }

    /* ── AGREGAR (RDF0301) ────────────────────────────────────────── */
    public boolean agregar(Usuario u) {
        String sql = "INSERT INTO usuario (nombre, contrasenia, activo) VALUES (?, ?, 1)";
        conexion.open();
        boolean resultado = false;
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getContrasenia());
            resultado = ps.executeUpdate() > 0;
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error agregar usuario: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return resultado;
    }

    /* ── MODIFICAR (RDF0303) ──────────────────────────────────────── */
    public boolean modificar(Usuario u) {
        String sql = "UPDATE usuario SET nombre = ?, contrasenia = ? WHERE idUsuario = ?";
        conexion.open();
        boolean resultado = false;
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getContrasenia());
            ps.setInt(3, u.getIdUsuario());
            resultado = ps.executeUpdate() > 0;
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error modificar usuario: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return resultado;
    }

    /* ── ELIMINAR o DESACTIVAR (RDF0302) ──────────────────────────── */
    public String eliminarODesactivar(int idUsuario) {
        // Verifica si tiene registros relacionados en empleado
        String sqlVerifica = "SELECT COUNT(*) FROM empleado WHERE idUsuario = ?";
        String resultado = "error";
        conexion.open();
        try {
            PreparedStatement psV = conexion.getConexion().prepareStatement(sqlVerifica);
            psV.setInt(1, idUsuario);
            ResultSet rs = psV.executeQuery();
            rs.next();
            int relacionados = rs.getInt(1);
            rs.close();
            psV.close();

            if (relacionados == 0) {
                // Elimina definitivamente
                PreparedStatement psDel = conexion.getConexion()
                        .prepareStatement("DELETE FROM usuario WHERE idUsuario = ?");
                psDel.setInt(1, idUsuario);
                psDel.executeUpdate();
                psDel.close();
                resultado = "eliminado";
            } else {
                // Solo desactiva
                PreparedStatement psDes = conexion.getConexion()
                        .prepareStatement("UPDATE usuario SET activo = 0 WHERE idUsuario = ?");
                psDes.setInt(1, idUsuario);
                psDes.executeUpdate();
                psDes.close();
                resultado = "desactivado";
            }
        } catch (SQLException e) {
            System.out.println("Error eliminar usuario: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return resultado;
    }

    /* ── GENERAR CONTRASEÑA ALEATORIA 12 caracteres (RF03) ─────────── */
    public static String generarContrasenia() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        // Inicia con una letra mayuscula
        sb.append((char) ('A' + (int) (Math.random() * 26)));
        for (int i = 1; i < 12; i++) {
            int idx = (int) (Math.random() * chars.length());
            sb.append(chars.charAt(idx));
        }
        return sb.toString();
    }
}
