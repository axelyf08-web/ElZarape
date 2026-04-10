package mx.utleon.elzarape.rest;

import com.google.gson.Gson;
import mx.utleon.elzarape.controlador.AlimentoControlador;
import mx.utleon.elzarape.modelo.Alimento;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Archivo: AlimentoRest.java 
 * Proyecto: El Zarape
 * Autor: Axel Oliva 
 * Base URL:
 * /api/alimento
 */
@Path("/alimento")
public class AlimentoRest {

    private Gson gson = new Gson();
    private AlimentoControlador controlador = new AlimentoControlador();

    /* ── GET /api/alimento/listar?filtro=x ─────────────────────────── */
    @GET
    @Path("/listar")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listar(@QueryParam("filtro") String filtro) {
        List<Alimento> lista = controlador.listar(filtro);
        return Response.ok(gson.toJson(lista)).build();
    }

    /* ── POST /api/alimento/agregar ─────────────────────────────────── */
    @POST
    @Path("/agregar")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response agregar(InputStream bodyStream) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            String body = new String(bodyStream.readAllBytes(), StandardCharsets.UTF_8);
            Alimento a = gson.fromJson(body, Alimento.class);
            boolean ok = controlador.agregar(a);
            respuesta.put("ok", ok);
            respuesta.put("mensaje", ok ? "Alimento guardado correctamente" : "Error al guardar alimento");
        } catch (Exception e) {
            respuesta.put("ok", false);
            respuesta.put("mensaje", "Error al procesar la solicitud: " + e.getMessage());
        }
        return Response.ok(gson.toJson(respuesta)).build();
    }

    /* ── POST /api/alimento/modificar ───────────────────────────────── */
    @POST
    @Path("/modificar")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response modificar(InputStream bodyStream) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            String body = new String(bodyStream.readAllBytes(), StandardCharsets.UTF_8);
            Alimento a = gson.fromJson(body, Alimento.class);
            boolean ok = controlador.modificar(a);
            respuesta.put("ok", ok);
            respuesta.put("mensaje", ok ? "Alimento actualizado correctamente" : "Error al actualizar alimento");
        } catch (Exception e) {
            respuesta.put("ok", false);
            respuesta.put("mensaje", "Error al procesar la solicitud: " + e.getMessage());
        }
        return Response.ok(gson.toJson(respuesta)).build();
    }

    /* ── GET /api/alimento/eliminar?id=x ────────────────────────────── */
    @GET
    @Path("/eliminar")
    @Produces(MediaType.APPLICATION_JSON)
    public Response eliminar(@QueryParam("id") int id) {
        String resultado = controlador.eliminarODesactivar(id);
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("ok", !resultado.equals("error"));
        respuesta.put("resultado", resultado);
        if (resultado.equals("eliminado")) {
            respuesta.put("mensaje", "Alimento eliminado correctamente");
        } else if (resultado.equals("desactivado")) {
            respuesta.put("mensaje", "Alimento desactivado (tiene registros relacionados)");
        } else {
            respuesta.put("mensaje", "Error al procesar la solicitud");
        }
        return Response.ok(gson.toJson(respuesta)).build();
    }
}
