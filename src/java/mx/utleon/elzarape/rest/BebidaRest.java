package mx.utleon.elzarape.rest;

import com.google.gson.Gson;
import mx.utleon.elzarape.controlador.BebidaControlador;
import mx.utleon.elzarape.modelo.Bebida;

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
 * Archivo: BebidaRest.java Proyecto: El Zarape Autor: Axel Oliva Base URL:
 * /api/bebida
 */
@Path("/bebida")
public class BebidaRest {

    private Gson gson = new Gson();
    private BebidaControlador controlador = new BebidaControlador();

    /* ── GET /api/bebida/listar?filtro=x ────────────────────────────── */
    @GET
    @Path("/listar")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listar(@QueryParam("filtro") String filtro) {
        List<Bebida> lista = controlador.listar(filtro);
        return Response.ok(gson.toJson(lista)).build();
    }

    /* ── POST /api/bebida/agregar ───────────────────────────────────── */
    @POST
    @Path("/agregar")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response agregar(InputStream bodyStream) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            String body = new String(bodyStream.readAllBytes(), StandardCharsets.UTF_8);
            Bebida b = gson.fromJson(body, Bebida.class);
            boolean ok = controlador.agregar(b);
            respuesta.put("ok", ok);
            respuesta.put("mensaje", ok ? "Bebida guardada correctamente" : "Error al guardar bebida");
        } catch (Exception e) {
            respuesta.put("ok", false);
            respuesta.put("mensaje", "Error al procesar la solicitud: " + e.getMessage());
        }
        return Response.ok(gson.toJson(respuesta)).build();
    }

    /* ── POST /api/bebida/modificar ─────────────────────────────────── */
    @POST
    @Path("/modificar")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response modificar(InputStream bodyStream) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            String body = new String(bodyStream.readAllBytes(), StandardCharsets.UTF_8);
            Bebida b = gson.fromJson(body, Bebida.class);
            boolean ok = controlador.modificar(b);
            respuesta.put("ok", ok);
            respuesta.put("mensaje", ok ? "Bebida actualizada correctamente" : "Error al actualizar bebida");
        } catch (Exception e) {
            respuesta.put("ok", false);
            respuesta.put("mensaje", "Error al procesar la solicitud: " + e.getMessage());
        }
        return Response.ok(gson.toJson(respuesta)).build();
    }

    /* ── GET /api/bebida/eliminar?id=x ──────────────────────────────── */
    @GET
    @Path("/eliminar")
    @Produces(MediaType.APPLICATION_JSON)
    public Response eliminar(@QueryParam("id") int id) {
        String resultado = controlador.eliminarODesactivar(id);
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("ok", !resultado.equals("error"));
        respuesta.put("resultado", resultado);
        if (resultado.equals("eliminado")) {
            respuesta.put("mensaje", "Bebida eliminada correctamente");
        } else if (resultado.equals("desactivado")) {
            respuesta.put("mensaje", "Bebida desactivada (tiene registros relacionados)");
        } else {
            respuesta.put("mensaje", "Error al procesar la solicitud");
        }
        return Response.ok(gson.toJson(respuesta)).build();
    }
}
