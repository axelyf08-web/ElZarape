package mx.utleon.elzarape.controlador;

import mx.utleon.elzarape.modelo.Categoria;
import mx.utleon.elzarape.modelo.Conexion;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Archivo: CategoriaControlador.java Proyecto: El Zarape Autor: Axel Oliva
 * Descripcion: Listar categorias filtradas por tipo: 'A' = Alimentos, 'B' =
 * Bebidas
 */
public class CategoriaControlador {

    private Conexion conexion;

    public CategoriaControlador() {
        conexion = new Conexion();
    }

    public List<Categoria> listarPorTipo(String tipo) {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT idCategoria, descripcion, tipo, activo "
                + "FROM categoria WHERE activo = 1";

        if (tipo != null && !tipo.isEmpty()) {
            sql = sql + " AND tipo = ?";
        }

        conexion.open();
        try {
            PreparedStatement ps = conexion.getConexion().prepareStatement(sql);
            if (tipo != null && !tipo.isEmpty()) {
                ps.setString(1, tipo);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Categoria c = new Categoria();
                c.setIdCategoria(rs.getInt("idCategoria"));
                c.setDescripcion(rs.getString("descripcion"));
                c.setTipo(rs.getString("tipo"));
                c.setActivo(rs.getInt("activo"));
                lista.add(c);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error listar categorias: " + e.getMessage());
        } finally {
            conexion.close();
        }
        return lista;
    }
}
