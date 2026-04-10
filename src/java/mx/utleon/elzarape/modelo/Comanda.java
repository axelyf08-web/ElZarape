package mx.utleon.elzarape.modelo;

/**
 * Archivo: Comanda.java Proyecto: El Zarape Autor: Axel Oliva
 */
public class Comanda {

    private int idComanda;
    private int idTicket;
    private int estatus;

    // Auxiliares para mostrar
    private String fecha;
    private double total;

    public Comanda() {
    }

    public int getIdComanda() {
        return idComanda;
    }

    public int getIdTicket() {
        return idTicket;
    }

    public int getEstatus() {
        return estatus;
    }

    public String getFecha() {
        return fecha;
    }

    public double getTotal() {
        return total;
    }

    public void setIdComanda(int idComanda) {
        this.idComanda = idComanda;
    }

    public void setIdTicket(int idTicket) {
        this.idTicket = idTicket;
    }

    public void setEstatus(int estatus) {
        this.estatus = estatus;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}
