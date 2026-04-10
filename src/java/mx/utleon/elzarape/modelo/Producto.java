package mx.utleon.elzarape.modelo;

/**
 * Archivo: Producto.java
 * Proyecto: El Zarape
 * Autor: Axel Oliva
 */
public class Producto {

    private int idProducto;
    private String nombre;
    private String descripcion;
    private String foto;
    private double precio;
    private int idCategoria;
    private int activo;

    private String nombreCategoria;

    public Producto() {
    }

    public int getIdProducto() {
        return idProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getFoto() {
        return foto;
    }

    public double getPrecio() {
        return precio;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public int getActivo() {
        return activo;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public void setActivo(int activo) {
        this.activo = activo;
    }

    public void setNombreCategoria(String nc) {
        this.nombreCategoria = nc;
    }
}
