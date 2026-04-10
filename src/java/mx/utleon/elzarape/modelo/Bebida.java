package mx.utleon.elzarape.modelo;

/**
 * Archivo: Bebida.java Proyecto: El Zarape Autor: Axel Oliva Descripcion: Una
 * bebida es un producto con tipo de categoria 'B'. Se guarda en tabla producto
 * + tabla bebida (idProducto FK).
 */
public class Bebida {

    private int idBebida;
    private int idProducto;

    // Campos del producto
    private String nombre;
    private String descripcion;
    private String foto;
    private double precio;
    private int idCategoria;
    private int activo;
    private String nombreCategoria;

    public Bebida() {
    }

    public int getIdBebida() {
        return idBebida;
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

    public void setIdBebida(int idBebida) {
        this.idBebida = idBebida;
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
