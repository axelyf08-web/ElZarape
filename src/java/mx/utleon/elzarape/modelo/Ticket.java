package mx.utleon.elzarape.modelo;

/**
 * Archivo: Ticket.java Proyecto: El Zarape Autor: Axel Oliva
 */
public class Ticket {

    private int idTicket;
    private String ticket;
    private String fecha;
    private String pagado;
    private int idCliente;
    private int idSucursal;
    private int estatus;

    public Ticket() {
    }

    public int getIdTicket() {
        return idTicket;
    }

    public String getTicket() {
        return ticket;
    }

    public String getFecha() {
        return fecha;
    }

    public String getPagado() {
        return pagado;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public int getIdSucursal() {
        return idSucursal;
    }

    public int getEstatus() {
        return estatus;
    }

    public void setIdTicket(int idTicket) {
        this.idTicket = idTicket;
    }

    public void setTicket(String ticket) {
        this.ticket = ticket;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public void setPagado(String pagado) {
        this.pagado = pagado;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public void setIdSucursal(int idSucursal) {
        this.idSucursal = idSucursal;
    }

    public void setEstatus(int estatus) {
        this.estatus = estatus;
    }
}
