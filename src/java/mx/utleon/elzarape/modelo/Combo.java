package mx.utleon.elzarape.modelo;

import java.util.List;

/**
 * Archivo: Combo.java Proyecto: El Zarape Autor: Axel Oliva
 */
public class Combo {

    private int idCombo;
    private String nombre;
    private double total;
    private List<DetalleCombo> detalles;

    public Combo() {
    }

    public int getIdCombo() {
        return idCombo;
    }

    public String getNombre() {
        return nombre;
    }

    public double getTotal() {
        return total;
    }

    public List<DetalleCombo> getDetalles() {
        return detalles;
    }

    public void setIdCombo(int idCombo) {
        this.idCombo = idCombo;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public void setDetalles(List<DetalleCombo> detalles) {
        this.detalles = detalles;
    }
}
