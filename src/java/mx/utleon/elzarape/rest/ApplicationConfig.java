package mx.utleon.elzarape.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Archivo: ApplicationConfig.java Proyecto: El Zarape Autor: Axel Oliva
 * Descripcion: Activa JAX-RS y define el prefijo base de todos los endpoints.
 * Todos los REST quedan disponibles bajo /api/...
 */
@ApplicationPath("/api")
public class ApplicationConfig extends Application {

}
