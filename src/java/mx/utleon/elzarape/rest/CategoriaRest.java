package mx.utleon.elzarape.rest;

import com.google.gson.Gson;
import mx.utleon.elzarape.controlador.CategoriaControlador;
import mx.utleon.elzarape.modelo.Categoria;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Archivo: CategoriaRest.java Proyecto: El Zarape Autor: Axel Oliva Base URL:
 * /api/categoria
 */
@Path("/categoria")
public class CategoriaRest {

    private Gson gson = new Gson();
    private CategoriaControlador controlador = new CategoriaControlador();

    /* ── GET /api/categoria/listar?tipo=A  (o tipo=B) ──────────────── */
    @GET
    @Path("/listar")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listar(@QueryParam("tipo") String tipo) {
        List<Categoria> lista = controlador.listarPorTipo(tipo);
        return Response.ok(gson.toJson(lista)).build();
    }
}
