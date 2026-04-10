package mx.utleon.elzarape.modelo;

/**
 * Archivo: DetalleTicket.java Proyecto: El Zarape Autor: Axel Oliva
 */
public class DetalleTicket {

    private int idTicket;
    private int cantidad;
    private double precio;
    private int idCombo;
    private int idProducto;

    // Auxiliares para mostrar en pantalla
    private String nombreItem;
    private String tipoItem; // "producto" o "combo"

    public DetalleTicket() {
    }

    public int getIdTicket() {
        return idTicket;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecio() {
        return precio;
    }

    public int getIdCombo() {
        return idCombo;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public String getNombreItem() {
        return nombreItem;
    }

    public String getTipoItem() {
        return tipoItem;
    }

    public void setIdTicket(int idTicket) {
        this.idTicket = idTicket;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public void setIdCombo(int idCombo) {
        this.idCombo = idCombo;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public void setNombreItem(String n) {
        this.nombreItem = n;
    }

    public void setTipoItem(String t) {
        this.tipoItem = t;
    }
}
