package mx.utleon.elzarape.modelo;

/**
 * Archivo: Categoria.java Proyecto: El Zarape Autor: Axel Oliva
 */
public class Categoria {

    private int idCategoria;
    private String descripcion;
    private String tipo;
    private int activo;

    public Categoria() {
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getTipo() {
        return tipo;
    }

    public int getActivo() {
        return activo;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setActivo(int activo) {
        this.activo = activo;
    }
}
