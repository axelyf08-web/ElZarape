package mx.utleon.elzarape.controlador;

import mx.utleon.elzarape.modelo.Bebida;
import mx.utleon.elzarape.modelo.Conexion;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Archivo: BebidaControlador.java Proyecto: El Zarape Autor: Axel Oliva
 * Descripcion: CRUD de bebidas (RF05 / RDF0501-RDF0504). Agregar hace INSERT en
 * producto y luego INSERT en bebida. Modificar actualiza solo la tabla
 * producto. Eliminar/Desactivar revisa detalle_combo y detalle_ticket.
 */
public class BebidaControlador {

    private Conexion conexion;

    public BebidaControlador() {
        conexion = new Conexion();
    }

    /* ── LISTAR (RDF0504) ─────────────────────────────────────────── */
    public List<Bebida> listar(String filtro) {
        List<Bebida> lista = new ArrayList<>();
        String sql = "SELECT b.idBebida, b.idProducto, p.nombre, p.descripcion, "
                + "p.foto, p.precio, p.idCategoria, p.activo, c.descripcion AS nombreCategoria "
                + "FROM bebida b "
                + "INNER JOIN producto p ON b.idProducto = p.idProducto "
                + "INNER JOIN categoria c ON p.idCategoria = c.idCategoria";

        if (filtro != null && !filtro.isEmpty()) {
            sql = sql + " WHERE p.nombre LIKE ? OR CAST(p.precio AS CHAR) LIKE ? OR c.descripcion LIKE ?";
        }

        conexion.open();
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            if (filtro != null && !filtro.isEmpty()) {
                String like = "%" + filtro + "%";
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, like);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Bebida b = new Bebida();
                b.setIdBebida(rs.getInt("idBebida"));
                b.setIdProducto(rs.getInt("idProducto"));
                b.setNombre(rs.getString("nombre"));
                b.setDescripcion(rs.getString("descripcion"));
                b.setFoto(rs.getString("foto"));
                b.setPrecio(rs.getDouble("precio"));
                b.setIdCategoria(rs.getInt("idCategoria"));
                b.setActivo(rs.getInt("activo"));
                b.setNombreCategoria(rs.getString("nombreCategoria"));
                lista.add(b);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error listar bebidas: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return lista;
    }

    /* ── AGREGAR (RDF0501) ────────────────────────────────────────── */
    public boolean agregar(Bebida b) {
        boolean resultado = false;
        conexion.open();
        try {
            // 1. INSERT en producto
            String sqlProducto = "INSERT INTO producto (nombre, descripcion, foto, precio, idCategoria, activo) "
                    + "VALUES (?, ?, ?, ?, ?, 1)";
            PreparedStatement psP = conexion.getConexion()
                    .prepareStatement(sqlProducto, Statement.RETURN_GENERATED_KEYS);
            psP.setString(1, b.getNombre());
            psP.setString(2, b.getDescripcion());
            psP.setString(3, b.getFoto());
            psP.setDouble(4, b.getPrecio());
            psP.setInt(5, b.getIdCategoria());
            psP.executeUpdate();

            // Obtener el ID generado
            ResultSet keys = psP.getGeneratedKeys();
            int idProductoNuevo = 0;
            if (keys.next()) {
                idProductoNuevo = keys.getInt(1);
            }
            keys.close();
            psP.close();

            // 2. INSERT en bebida con el ID obtenido
            if (idProductoNuevo > 0) {
                String sqlBebida = "INSERT INTO bebida (idProducto) VALUES (?)";
                PreparedStatement psB = conexion.getConexion().prepareStatement(sqlBebida);
                psB.setInt(1, idProductoNuevo);
                resultado = psB.executeUpdate() > 0;
                psB.close();
            }

        } catch (SQLException e) {
            System.out.println("Error agregar bebida: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return resultado;
    }

    /* ── MODIFICAR (RDF0503) ──────────────────────────────────────── */
    public boolean modificar(Bebida b) {
        String sql = "UPDATE producto SET nombre = ?, descripcion = ?, foto = ?, "
                + "precio = ?, idCategoria = ? WHERE idProducto = ?";
        conexion.open();
        boolean resultado = false;
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            ps.setString(1, b.getNombre());
            ps.setString(2, b.getDescripcion());
            ps.setString(3, b.getFoto());
            ps.setDouble(4, b.getPrecio());
            ps.setInt(5, b.getIdCategoria());
            ps.setInt(6, b.getIdProducto());
            resultado = ps.executeUpdate() > 0;
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error modificar bebida: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return resultado;
    }

    /* ── ELIMINAR o DESACTIVAR (RDF0502) ──────────────────────────── */
    public String eliminarODesactivar(int idProducto) {
        String resultado = "error";
        conexion.open();
        try {
            String sqlVerifica = "SELECT "
                    + "(SELECT COUNT(*) FROM detalle_combo WHERE idProducto = ?) + "
                    + "(SELECT COUNT(*) FROM detalle_ticket WHERE idProducto = ?) AS total";
            PreparedStatement psV = conexion.getConexion().prepareStatement(sqlVerifica);
            psV.setInt(1, idProducto);
            psV.setInt(2, idProducto);
            ResultSet rs = psV.executeQuery();
            rs.next();
            int relacionados = rs.getInt("total");
            rs.close();
            psV.close();

            if (relacionados == 0) {
                PreparedStatement psDel1 = conexion.getConexion()
                        .prepareStatement("DELETE FROM bebida WHERE idProducto = ?");
                psDel1.setInt(1, idProducto);
                psDel1.executeUpdate();
                psDel1.close();

                PreparedStatement psDel2 = conexion.getConexion()
                        .prepareStatement("DELETE FROM producto WHERE idProducto = ?");
                psDel2.setInt(1, idProducto);
                psDel2.executeUpdate();
                psDel2.close();

                resultado = "eliminado";
            } else {
                PreparedStatement psDes = conexion.getConexion()
                        .prepareStatement("UPDATE producto SET activo = 0 WHERE idProducto = ?");
                psDes.setInt(1, idProducto);
                psDes.executeUpdate();
                psDes.close();
                resultado = "desactivado";
            }
        } catch (SQLException e) {
            System.out.println("Error eliminar bebida: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return resultado;
    }
}
