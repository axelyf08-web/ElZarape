package mx.utleon.elzarape.controlador;

import mx.utleon.elzarape.modelo.Conexion;
import mx.utleon.elzarape.modelo.Sucursal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Archivo: SucursalControlador.java Proyecto: El Zarape Autor: Axel Oliva
 */
public class SucursalControlador {

    private Conexion conexion;

    public SucursalControlador() {
        conexion = new Conexion();
    }

    /* ── LISTAR (RDF0204) ─────────────────────────────────────────── */
    public List<Sucursal> listar(String filtro) {
        List<Sucursal> lista = new ArrayList<>();
        String sql = "SELECT idSucursal, nombre, latitud, longitud, foto, "
                + "urlWeb, horarios, calle, numCalle, colonia, idCiudad, activo "
                + "FROM sucursal";

        if (filtro != null && !filtro.isEmpty()) {
            sql = sql + " WHERE nombre LIKE ? OR calle LIKE ? OR colonia LIKE ?";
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
                Sucursal s = new Sucursal();
                s.setIdSucursal(rs.getInt("idSucursal"));
                s.setNombre(rs.getString("nombre"));
                s.setLatitud(rs.getString("latitud"));
                s.setLongitud(rs.getString("longitud"));
                s.setFoto(rs.getString("foto"));
                s.setUrlWeb(rs.getString("urlWeb"));
                s.setHorarios(rs.getString("horarios"));
                s.setCalle(rs.getString("calle"));
                s.setNumCalle(rs.getString("numCalle"));
                s.setColonia(rs.getString("colonia"));
                s.setIdCiudad(rs.getInt("idCiudad"));
                s.setActivo(rs.getInt("activo"));
                lista.add(s);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error listar sucursales: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return lista;
    }

    /* ── AGREGAR (RDF0201) ────────────────────────────────────────── */
    public boolean agregar(Sucursal s) {
        String sql = "INSERT INTO sucursal "
                + "(nombre, latitud, longitud, foto, urlWeb, horarios, calle, numCalle, colonia, idCiudad, activo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)";
        conexion.open();
        boolean resultado = false;
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            ps.setString(1, s.getNombre());
            ps.setString(2, s.getLatitud());
            ps.setString(3, s.getLongitud());
            ps.setString(4, s.getFoto());
            ps.setString(5, s.getUrlWeb());
            ps.setString(6, s.getHorarios());
            ps.setString(7, s.getCalle());
            ps.setString(8, s.getNumCalle());
            ps.setString(9, s.getColonia());
            ps.setInt(10, s.getIdCiudad());
            resultado = ps.executeUpdate() > 0;
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error agregar sucursal: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return resultado;
    }

    /* ── MODIFICAR (RDF0203) ──────────────────────────────────────── */
    public boolean modificar(Sucursal s) {
        String sql = "UPDATE sucursal SET nombre = ?, latitud = ?, longitud = ?, foto = ?, "
                + "urlWeb = ?, horarios = ?, calle = ?, numCalle = ?, colonia = ?, idCiudad = ? "
                + "WHERE idSucursal = ?";
        conexion.open();
        boolean resultado = false;
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            ps.setString(1, s.getNombre());
            ps.setString(2, s.getLatitud());
            ps.setString(3, s.getLongitud());
            ps.setString(4, s.getFoto());
            ps.setString(5, s.getUrlWeb());
            ps.setString(6, s.getHorarios());
            ps.setString(7, s.getCalle());
            ps.setString(8, s.getNumCalle());
            ps.setString(9, s.getColonia());
            ps.setInt(10, s.getIdCiudad());
            ps.setInt(11, s.getIdSucursal());
            resultado = ps.executeUpdate() > 0;
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error modificar sucursal: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return resultado;
    }

    /* ── ELIMINAR o DESACTIVAR (RDF0202) ──────────────────────────── */
    public String eliminarODesactivar(int idSucursal) {
        String sqlVerifica = "SELECT COUNT(*) FROM empleado WHERE idSucursal = ?";
        String resultado = "error";
        conexion.open();
        try {
            PreparedStatement psV = conexion.getConexion().prepareStatement(sqlVerifica);
            psV.setInt(1, idSucursal);
            ResultSet rs = psV.executeQuery();
            rs.next();
            int relacionados = rs.getInt(1);
            rs.close();
            psV.close();

            if (relacionados == 0) {
                PreparedStatement psDel = conexion.getConexion()
                        .prepareStatement("DELETE FROM sucursal WHERE idSucursal = ?");
                psDel.setInt(1, idSucursal);
                psDel.executeUpdate();
                psDel.close();
                resultado = "eliminado";
            } else {
                PreparedStatement psDes = conexion.getConexion()
                        .prepareStatement("UPDATE sucursal SET activo = 0 WHERE idSucursal = ?");
                psDes.setInt(1, idSucursal);
                psDes.executeUpdate();
                psDes.close();
                resultado = "desactivado";
            }
        } catch (SQLException e) {
            System.out.println("Error eliminar sucursal: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return resultado;
    }
}
