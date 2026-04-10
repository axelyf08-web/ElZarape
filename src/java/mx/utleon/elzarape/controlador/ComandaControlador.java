package mx.utleon.elzarape.controlador;

import mx.utleon.elzarape.modelo.Comanda;
import mx.utleon.elzarape.modelo.Conexion;
import mx.utleon.elzarape.modelo.DetalleTicket;
import mx.utleon.elzarape.modelo.Ticket;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Archivo: ComandaControlador.java Proyecto: El Zarape Autor: Axel Oliva
 * Descripcion: Logica del punto de venta on-site (RF07-RF15).
 * listarProductosMenu → productos activos para el menu del comensal
 * registrarPago → crea ticket + detalle_ticket + comanda en una sola operacion
 * listarComandas → lista de comandas para cocina con filtros
 * listarDetallesTicket → detalle de productos de un ticket
 * cambiarEstatusComanda → cocina marca comanda como lista o entregada
 */
public class ComandaControlador {

    private Conexion conexion;

    public ComandaControlador() {
        conexion = new Conexion();
    }

    /* ── LISTAR productos activos para el menu (RF08) ─────────────── */
    public List<DetalleTicket> listarProductosMenu() {
        List<DetalleTicket> lista = new ArrayList<>();
        String sql = "SELECT p.idProducto, p.nombre AS nombreItem, p.precio, "
                + "c.tipo AS tipoItem, c.descripcion AS categoria "
                + "FROM producto p "
                + "INNER JOIN categoria c ON p.idCategoria = c.idCategoria "
                + "WHERE p.activo = 1 "
                + "ORDER BY c.tipo, p.nombre";

        conexion.open();
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DetalleTicket d = new DetalleTicket();
                d.setIdProducto(rs.getInt("idProducto"));
                d.setNombreItem(rs.getString("nombreItem"));
                d.setPrecio(rs.getDouble("precio"));
                d.setTipoItem(rs.getString("tipoItem"));
                lista.add(d);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error listar menu: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return lista;
    }

    /* ── LISTAR combos activos para el menu ───────────────────────── */
    public List<Comanda> listarCombosMenu() {
        List<Comanda> lista = new ArrayList<>();
        String sql = "SELECT idCombo, nombre, total FROM combo ORDER BY nombre";

        conexion.open();
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Comanda c = new Comanda();
                c.setIdComanda(rs.getInt("idCombo"));
                c.setFecha(rs.getString("nombre"));
                c.setTotal(rs.getDouble("total"));
                lista.add(c);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error listar combos menu: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return lista;
    }

    /* ── REGISTRAR PAGO (RF10 + RF11 + RF14) ─────────────────────── */
 /* Recibe un Ticket con su lista de detalles, crea ticket,        */
 /* detalle_ticket y comanda en una sola conexion.                 */
    public String registrarPago(Ticket ticket, List<DetalleTicket> detalles) {
        conexion.open();
        try {
            // 1. INSERT ticket
            String sqlTicket = "INSERT INTO ticket (ticket, fecha, pagado, idCliente, idSucursal, estatus) "
                    + "VALUES ('S', CURDATE(), 'S', ?, ?, 2)";
            PreparedStatement psT = conexion.getConexion()
                    .prepareStatement(sqlTicket, Statement.RETURN_GENERATED_KEYS);
            psT.setInt(1, ticket.getIdCliente());
            psT.setInt(2, ticket.getIdSucursal());
            psT.executeUpdate();

            ResultSet keys = psT.getGeneratedKeys();
            int idTicketNuevo = 0;
            if (keys.next()) {
                idTicketNuevo = keys.getInt(1);
            }
            keys.close();
            psT.close();

            if (idTicketNuevo == 0) {
                return "Error: no se pudo generar el ticket";
            }

            // 2. INSERT cada detalle_ticket
            String sqlDetalle = "INSERT INTO detalle_ticket (idTicket, cantidad, precio, idCombo, idProducto) "
                    + "VALUES (?, ?, ?, ?, ?)";
            for (int i = 0; i < detalles.size(); i++) {
                DetalleTicket d = detalles.get(i);
                PreparedStatement psD = conexion.getConexion().prepareStatement(sqlDetalle);
                psD.setInt(1, idTicketNuevo);
                psD.setInt(2, d.getCantidad());
                psD.setDouble(3, d.getPrecio());

                if (d.getIdCombo() > 0) {
                    psD.setInt(4, d.getIdCombo());
                    psD.setNull(5, java.sql.Types.INTEGER);
                } else {
                    psD.setNull(4, java.sql.Types.INTEGER);
                    psD.setInt(5, d.getIdProducto());
                }
                psD.executeUpdate();
                psD.close();
            }

            // 3. INSERT comanda
            String sqlComanda = "INSERT INTO comanda (idTicket, estatus) VALUES (?, 1)";
            PreparedStatement psC = conexion.getConexion().prepareStatement(sqlComanda);
            psC.setInt(1, idTicketNuevo);
            psC.executeUpdate();
            psC.close();

            return String.valueOf(idTicketNuevo);

        } catch (SQLException e) {
            System.out.println("Error registrar pago: " + e.getMessage());
            return "Error SQL: " + e.getMessage();
        } finally {
            conexion.close();
        }
    }

    /* ── LISTAR COMANDAS para cocina (RF15 / RDF1002) ─────────────── */
    public List<Comanda> listarComandas(String filtroFecha, String filtroEstatus) {
        List<Comanda> lista = new ArrayList<>();
        String sql = "SELECT c.idComanda, c.idTicket, c.estatus, "
                + "t.fecha, "
                + "(SELECT SUM(dt.cantidad * dt.precio) FROM detalle_ticket dt "
                + " WHERE dt.idTicket = t.idTicket) AS total "
                + "FROM comanda c "
                + "INNER JOIN ticket t ON c.idTicket = t.idTicket "
                + "WHERE 1=1";

        if (filtroFecha != null && !filtroFecha.isEmpty()) {
            sql = sql + " AND t.fecha = ?";
        }
        if (filtroEstatus != null && !filtroEstatus.isEmpty()) {
            sql = sql + " AND c.estatus = ?";
        }

        sql = sql + " ORDER BY c.idComanda DESC";

        conexion.open();
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            int param = 1;
            if (filtroFecha != null && !filtroFecha.isEmpty()) {
                ps.setString(param, filtroFecha);
                param = param + 1;
            }
            if (filtroEstatus != null && !filtroEstatus.isEmpty()) {
                ps.setInt(param, Integer.parseInt(filtroEstatus));
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Comanda c = new Comanda();
                c.setIdComanda(rs.getInt("idComanda"));
                c.setIdTicket(rs.getInt("idTicket"));
                c.setEstatus(rs.getInt("estatus"));
                c.setFecha(rs.getString("fecha"));
                c.setTotal(rs.getDouble("total"));
                lista.add(c);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error listar comandas: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return lista;
    }

    /* ── LISTAR DETALLES de un ticket (RDF1102) ───────────────────── */
    public List<DetalleTicket> listarDetallesTicket(int idTicket) {
        List<DetalleTicket> lista = new ArrayList<>();
        String sql = "SELECT dt.cantidad, dt.precio, dt.idCombo, dt.idProducto, "
                + "CASE "
                + "  WHEN dt.idProducto IS NOT NULL THEN p.nombre "
                + "  WHEN dt.idCombo IS NOT NULL THEN co.nombre "
                + "  ELSE 'Desconocido' "
                + "END AS nombreItem, "
                + "CASE WHEN dt.idCombo IS NOT NULL THEN 'combo' ELSE 'producto' END AS tipoItem "
                + "FROM detalle_ticket dt "
                + "LEFT JOIN producto p ON dt.idProducto = p.idProducto "
                + "LEFT JOIN combo co ON dt.idCombo = co.idCombo "
                + "WHERE dt.idTicket = ?";

        conexion.open();
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            ps.setInt(1, idTicket);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DetalleTicket d = new DetalleTicket();
                d.setCantidad(rs.getInt("cantidad"));
                d.setPrecio(rs.getDouble("precio"));
                d.setIdCombo(rs.getInt("idCombo"));
                d.setIdProducto(rs.getInt("idProducto"));
                d.setNombreItem(rs.getString("nombreItem"));
                d.setTipoItem(rs.getString("tipoItem"));
                lista.add(d);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error listar detalles ticket: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return lista;
    }

    /* ── CAMBIAR ESTATUS de comanda (RF15) ────────────────────────── */
 /* estatus: 1=En servicio, 2=Lista, 3=Entregada                   */
    public boolean cambiarEstatus(int idComanda, int estatus) {
        String sql = "UPDATE comanda SET estatus = ? WHERE idComanda = ?";
        conexion.open();
        boolean resultado = false;
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            ps.setInt(1, estatus);
            ps.setInt(2, idComanda);
            resultado = ps.executeUpdate() > 0;
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error cambiar estatus comanda: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return resultado;
    }
}
