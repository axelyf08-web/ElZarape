package mx.utleon.elzarape.modelo;

/**
 * Archivo: Usuario.java Proyecto: El Zarape Autor: Axel Oliva
 */
public class Usuario {

    private int idUsuario;
    private String nombre;
    private String contrasenia;
    private int activo;

    public Usuario() {
    }

    public Usuario(int idUsuario, String nombre, String contrasenia, int activo) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.contrasenia = contrasenia;
        this.activo = activo;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    public int getActivo() {
        return activo;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setContrasenia(String cont) {
        this.contrasenia = cont;
    }

    public void setActivo(int activo) {
        this.activo = activo;
    }
}
