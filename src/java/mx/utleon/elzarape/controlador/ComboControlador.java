package mx.utleon.elzarape.controlador;

import mx.utleon.elzarape.modelo.Combo;
import mx.utleon.elzarape.modelo.Conexion;
import mx.utleon.elzarape.modelo.DetalleCombo;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Archivo: ComboControlador.java Proyecto: El Zarape Autor: Axel Oliva
 */
public class ComboControlador {

    private Conexion conexion;

    public ComboControlador() {
        conexion = new Conexion();
    }

    /* ── LISTAR combos (RDF0604) ──────────────────────────────────── */
    public List<Combo> listar(String filtro) {
        List<Combo> lista = new ArrayList<>();
        String sql = "SELECT idCombo, nombre, total FROM combo";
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
                Combo c = new Combo();
                c.setIdCombo(rs.getInt("idCombo"));
                c.setNombre(rs.getString("nombre"));
                c.setTotal(rs.getDouble("total"));
                lista.add(c);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error listar combos: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return lista;
    }

    /* ── LISTAR detalles de un combo ──────────────────────────────── */
    public List<DetalleCombo> listarDetalles(int idCombo) {
        List<DetalleCombo> lista = new ArrayList<>();
        String sql = "SELECT dc.idCombo, dc.idProducto, dc.precio, "
                + "p.nombre AS nombreProducto, c.tipo AS tipoProducto "
                + "FROM detalle_combo dc "
                + "INNER JOIN producto p ON dc.idProducto = p.idProducto "
                + "INNER JOIN categoria c ON p.idCategoria = c.idCategoria "
                + "WHERE dc.idCombo = ?";
        conexion.open();
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            ps.setInt(1, idCombo);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DetalleCombo d = new DetalleCombo();
                d.setIdCombo(rs.getInt("idCombo"));
                d.setIdProducto(rs.getInt("idProducto"));
                d.setPrecio(rs.getDouble("precio"));
                d.setNombreProducto(rs.getString("nombreProducto"));
                d.setTipoProducto(rs.getString("tipoProducto"));
                lista.add(d);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error listar detalles combo: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return lista;
    }

    /* ── LISTAR productos disponibles ─────────────────────────────── */
    public List<DetalleCombo> listarProductosDisponibles() {
        List<DetalleCombo> lista = new ArrayList<>();
        String sql = "SELECT p.idProducto, p.nombre AS nombreProducto, "
                + "p.precio, c.tipo AS tipoProducto "
                + "FROM producto p "
                + "INNER JOIN categoria c ON p.idCategoria = c.idCategoria "
                + "WHERE p.activo = 1 AND (c.tipo = 'A' OR c.tipo = 'B') "
                + "ORDER BY c.tipo, p.nombre";
        conexion.open();
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DetalleCombo d = new DetalleCombo();
                d.setIdProducto(rs.getInt("idProducto"));
                d.setNombreProducto(rs.getString("nombreProducto"));
                d.setPrecio(rs.getDouble("precio"));
                d.setTipoProducto(rs.getString("tipoProducto"));
                lista.add(d);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error listar productos disponibles: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return lista;
    }

    /* ── AGREGAR (RDF0601) ────────────────────────────────────────── */
 /* Retorna "ok" si todo salio bien, o el mensaje de error si fallo */
    public String agregar(Combo c) {
        conexion.open();
        try {
            // 1. INSERT en combo
            String sqlCombo = "INSERT INTO combo (nombre, total) VALUES (?, ?)";
            PreparedStatement psC = conexion.getConexion()
                    .prepareStatement(sqlCombo, Statement.RETURN_GENERATED_KEYS);
            psC.setString(1, c.getNombre());
            psC.setDouble(2, c.getTotal());
            psC.executeUpdate();

            ResultSet keys = psC.getGeneratedKeys();
            int idComboNuevo = 0;
            if (keys.next()) {
                idComboNuevo = keys.getInt(1);
            }
            keys.close();
            psC.close();

            if (idComboNuevo == 0) {
                return "Error: no se pudo generar el ID del combo";
            }

            if (c.getDetalles() == null || c.getDetalles().size() == 0) {
                return "Error: la lista de detalles esta vacia";
            }

            // 2. INSERT de cada detalle
            String sqlDetalle = "INSERT INTO detalle_combo (idCombo, idProducto, precio) VALUES (?, ?, ?)";
            for (int i = 0; i < c.getDetalles().size(); i++) {
                DetalleCombo d = c.getDetalles().get(i);
                PreparedStatement psD = conexion.getConexion().prepareStatement(sqlDetalle);
                psD.setInt(1, idComboNuevo);
                psD.setInt(2, d.getIdProducto());
                psD.setDouble(3, d.getPrecio());
                psD.executeUpdate();
                psD.close();
            }
            return "ok";

        } catch (SQLException e) {
            System.out.println("Error agregar combo: " + e.getMessage());
            return "Error SQL: " + e.getMessage();
        } finally {
            conexion.close();
        }
    }

    /* ── MODIFICAR (RDF0603) ──────────────────────────────────────── */
    public String modificar(Combo c) {
        conexion.open();
        try {
            // 1. UPDATE en combo
            String sqlCombo = "UPDATE combo SET nombre = ?, total = ? WHERE idCombo = ?";
            PreparedStatement psC = conexion.getConexion().prepareStatement(sqlCombo);
            psC.setString(1, c.getNombre());
            psC.setDouble(2, c.getTotal());
            psC.setInt(3, c.getIdCombo());
            psC.executeUpdate();
            psC.close();

            // 2. Borra todos los detalles anteriores
            PreparedStatement psBorra = conexion.getConexion()
                    .prepareStatement("DELETE FROM detalle_combo WHERE idCombo = ?");
            psBorra.setInt(1, c.getIdCombo());
            psBorra.executeUpdate();
            psBorra.close();

            // 3. Re-inserta los detalles nuevos
            if (c.getDetalles() != null && c.getDetalles().size() > 0) {
                String sqlDetalle = "INSERT INTO detalle_combo (idCombo, idProducto, precio) VALUES (?, ?, ?)";
                for (int i = 0; i < c.getDetalles().size(); i++) {
                    DetalleCombo d = c.getDetalles().get(i);
                    PreparedStatement psD = conexion.getConexion().prepareStatement(sqlDetalle);
                    psD.setInt(1, c.getIdCombo());
                    psD.setInt(2, d.getIdProducto());
                    psD.setDouble(3, d.getPrecio());
                    psD.executeUpdate();
                    psD.close();
                }
            }
            return "ok";

        } catch (SQLException e) {
            System.out.println("Error modificar combo: " + e.getMessage());
            return "Error SQL: " + e.getMessage();
        } finally {
            conexion.close();
        }
    }

    /* ── ELIMINAR o DESACTIVAR (RDF0602) ──────────────────────────── */
    public String eliminarODesactivar(int idCombo) {
        String resultado = "error";
        conexion.open();
        try {
            String sqlVerifica = "SELECT COUNT(*) FROM detalle_ticket WHERE idCombo = ?";
            PreparedStatement psV = conexion.getConexion().prepareStatement(sqlVerifica);
            psV.setInt(1, idCombo);
            ResultSet rs = psV.executeQuery();
            rs.next();
            int relacionados = rs.getInt(1);
            rs.close();
            psV.close();

            if (relacionados == 0) {
                PreparedStatement psDel1 = conexion.getConexion()
                        .prepareStatement("DELETE FROM detalle_combo WHERE idCombo = ?");
                psDel1.setInt(1, idCombo);
                psDel1.executeUpdate();
                psDel1.close();

                PreparedStatement psDel2 = conexion.getConexion()
                        .prepareStatement("DELETE FROM combo WHERE idCombo = ?");
                psDel2.setInt(1, idCombo);
                psDel2.executeUpdate();
                psDel2.close();

                resultado = "eliminado";
            } else {
                resultado = "conRelaciones";
            }
        } catch (SQLException e) {
            System.out.println("Error eliminar combo: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return resultado;
    }
}
