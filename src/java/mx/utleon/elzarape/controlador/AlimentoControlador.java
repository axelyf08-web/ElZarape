package mx.utleon.elzarape.controlador;

import mx.utleon.elzarape.modelo.Alimento;
import mx.utleon.elzarape.modelo.Conexion;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Archivo: AlimentoControlador.java Proyecto: El Zarape Autor: Axel Oliva
 * Descripcion: CRUD de alimentos (RF04 / RDF0401-RDF0404). Agregar hace INSERT
 * en producto y luego INSERT en alimento. Modificar actualiza solo la tabla
 * producto. Eliminar/Desactivar revisa detalle_combo y detalle_ticket.
 */
public class AlimentoControlador {

    private Conexion conexion;

    public AlimentoControlador() {
        conexion = new Conexion();
    }

    /* ── LISTAR (RDF0404) ─────────────────────────────────────────── */
    public List<Alimento> listar(String filtro) {
        List<Alimento> lista = new ArrayList<>();
        String sql = "SELECT a.idAlimento, a.idProducto, p.nombre, p.descripcion, "
                + "p.foto, p.precio, p.idCategoria, p.activo, c.descripcion AS nombreCategoria "
                + "FROM alimento a "
                + "INNER JOIN producto p ON a.idProducto = p.idProducto "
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
                Alimento a = new Alimento();
                a.setIdAlimento(rs.getInt("idAlimento"));
                a.setIdProducto(rs.getInt("idProducto"));
                a.setNombre(rs.getString("nombre"));
                a.setDescripcion(rs.getString("descripcion"));
                a.setFoto(rs.getString("foto"));
                a.setPrecio(rs.getDouble("precio"));
                a.setIdCategoria(rs.getInt("idCategoria"));
                a.setActivo(rs.getInt("activo"));
                a.setNombreCategoria(rs.getString("nombreCategoria"));
                lista.add(a);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error listar alimentos: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return lista;
    }

    /* ── AGREGAR (RDF0401) ────────────────────────────────────────── */
    public boolean agregar(Alimento a) {
        boolean resultado = false;
        conexion.open();
        try {
            // 1. INSERT en producto
            String sqlProducto = "INSERT INTO producto (nombre, descripcion, foto, precio, idCategoria, activo) "
                    + "VALUES (?, ?, ?, ?, ?, 1)";
            PreparedStatement psP = conexion.getConexion()
                    .prepareStatement(sqlProducto, Statement.RETURN_GENERATED_KEYS);
            psP.setString(1, a.getNombre());
            psP.setString(2, a.getDescripcion());
            psP.setString(3, a.getFoto());
            psP.setDouble(4, a.getPrecio());
            psP.setInt(5, a.getIdCategoria());
            psP.executeUpdate();

            // Obtener el ID generado
            ResultSet keys = psP.getGeneratedKeys();
            int idProductoNuevo = 0;
            if (keys.next()) {
                idProductoNuevo = keys.getInt(1);
            }
            keys.close();
            psP.close();

            // 2. INSERT en alimento con el ID obtenido
            if (idProductoNuevo > 0) {
                String sqlAlimento = "INSERT INTO alimento (idProducto) VALUES (?)";
                PreparedStatement psA = conexion.getConexion().prepareStatement(sqlAlimento);
                psA.setInt(1, idProductoNuevo);
                resultado = psA.executeUpdate() > 0;
                psA.close();
            }

        } catch (SQLException e) {
            System.out.println("Error agregar alimento: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return resultado;
    }

    /* ── MODIFICAR (RDF0403) ──────────────────────────────────────── */
    public boolean modificar(Alimento a) {
        String sql = "UPDATE producto SET nombre = ?, descripcion = ?, foto = ?, "
                + "precio = ?, idCategoria = ? WHERE idProducto = ?";
        conexion.open();
        boolean resultado = false;
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getDescripcion());
            ps.setString(3, a.getFoto());
            ps.setDouble(4, a.getPrecio());
            ps.setInt(5, a.getIdCategoria());
            ps.setInt(6, a.getIdProducto());
            resultado = ps.executeUpdate() > 0;
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error modificar alimento: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return resultado;
    }

    /* ── ELIMINAR o DESACTIVAR (RDF0402) ──────────────────────────── */
    public String eliminarODesactivar(int idProducto) {
        String resultado = "error";
        conexion.open();
        try {
            // Verifica si el producto esta en detalle_combo o detalle_ticket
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
                // Elimina de alimento primero, luego de producto
                PreparedStatement psDel1 = conexion.getConexion()
                        .prepareStatement("DELETE FROM alimento WHERE idProducto = ?");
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
                // Solo desactiva el producto
                PreparedStatement psDes = conexion.getConexion()
                        .prepareStatement("UPDATE producto SET activo = 0 WHERE idProducto = ?");
                psDes.setInt(1, idProducto);
                psDes.executeUpdate();
                psDes.close();
                resultado = "desactivado";
            }
        } catch (SQLException e) {
            System.out.println("Error eliminar alimento: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return resultado;
    }
}
