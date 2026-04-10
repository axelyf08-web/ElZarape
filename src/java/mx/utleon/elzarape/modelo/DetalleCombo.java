package mx.utleon.elzarape.modelo;

/**
 * Archivo: DetalleCombo.java Proyecto: El Zarape Autor: Axel Oliva
 */
public class DetalleCombo {

    private int idCombo;
    private int idProducto;
    private double precio;

    // Campos auxiliares para mostrar en tabla
    private String nombreProducto;
    private String tipoProducto; // 'A' = Alimento, 'B' = Bebida

    public DetalleCombo() {
    }

    public int getIdCombo() {
        return idCombo;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public double getPrecio() {
        return precio;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public String getTipoProducto() {
        return tipoProducto;
    }

    public void setIdCombo(int idCombo) {
        this.idCombo = idCombo;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public void setNombreProducto(String np) {
        this.nombreProducto = np;
    }

    public void setTipoProducto(String tp) {
        this.tipoProducto = tp;
    }
}
