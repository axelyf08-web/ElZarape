package mx.utleon.elzarape.rest;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mx.utleon.elzarape.controlador.ComboControlador;
import mx.utleon.elzarape.modelo.Combo;
import mx.utleon.elzarape.modelo.DetalleCombo;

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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Archivo: ComboRest.java Proyecto: El Zarape Autor: Axel Oliva Base URL:
 * /api/combo
 */
@Path("/combo")
public class ComboRest {

    private Gson gson = new Gson();
    private ComboControlador controlador = new ComboControlador();

    /* ── GET /api/combo/listar?filtro=x ────────────────────────────── */
    @GET
    @Path("/listar")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listar(@QueryParam("filtro") String filtro) {
        List<Combo> lista = controlador.listar(filtro);
        return Response.ok(gson.toJson(lista)).build();
    }

    /* ── GET /api/combo/detalles?id=x ──────────────────────────────── */
    @GET
    @Path("/detalles")
    @Produces(MediaType.APPLICATION_JSON)
    public Response detalles(@QueryParam("id") int id) {
        List<DetalleCombo> lista = controlador.listarDetalles(id);
        return Response.ok(gson.toJson(lista)).build();
    }

    /* ── GET /api/combo/productos ───────────────────────────────────── */
    @GET
    @Path("/productos")
    @Produces(MediaType.APPLICATION_JSON)
    public Response productos() {
        List<DetalleCombo> lista = controlador.listarProductosDisponibles();
        return Response.ok(gson.toJson(lista)).build();
    }

    /* ── POST /api/combo/agregar ────────────────────────────────────── */
    @POST
    @Path("/agregar")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response agregar(InputStream bodyStream) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            String body = new String(bodyStream.readAllBytes(), StandardCharsets.UTF_8);
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();

            Combo c = new Combo();
            c.setNombre(json.get("nombre").getAsString());
            c.setTotal(json.get("total").getAsDouble());

            List<DetalleCombo> detalles = new ArrayList<>();
            JsonArray arr = json.getAsJsonArray("detalles");
            for (int i = 0; i < arr.size(); i++) {
                JsonObject item = arr.get(i).getAsJsonObject();
                DetalleCombo d = new DetalleCombo();
                d.setIdProducto(item.get("idProducto").getAsInt());
                d.setPrecio(item.get("precio").getAsDouble());
                detalles.add(d);
            }
            c.setDetalles(detalles);

            String resultadoAgregar = controlador.agregar(c);
            boolean ok = resultadoAgregar.equals("ok");
            respuesta.put("ok", ok);
            respuesta.put("mensaje", ok ? "Combo guardado correctamente" : resultadoAgregar);
        } catch (Exception e) {
            respuesta.put("ok", false);
            respuesta.put("mensaje", "Error al procesar la solicitud: " + e.getMessage());
        }
        return Response.ok(gson.toJson(respuesta)).build();
    }

    /* ── POST /api/combo/modificar ──────────────────────────────────── */
    @POST
    @Path("/modificar")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response modificar(InputStream bodyStream) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            String body = new String(bodyStream.readAllBytes(), StandardCharsets.UTF_8);
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();

            Combo c = new Combo();
            c.setIdCombo(json.get("idCombo").getAsInt());
            c.setNombre(json.get("nombre").getAsString());
            c.setTotal(json.get("total").getAsDouble());

            List<DetalleCombo> detalles = new ArrayList<>();
            JsonArray arr = json.getAsJsonArray("detalles");
            for (int i = 0; i < arr.size(); i++) {
                JsonObject item = arr.get(i).getAsJsonObject();
                DetalleCombo d = new DetalleCombo();
                d.setIdProducto(item.get("idProducto").getAsInt());
                d.setPrecio(item.get("precio").getAsDouble());
                detalles.add(d);
            }
            c.setDetalles(detalles);

            String resultadoModificar = controlador.modificar(c);
            boolean ok = resultadoModificar.equals("ok");
            respuesta.put("ok", ok);
            respuesta.put("mensaje", ok ? "Combo actualizado correctamente" : resultadoModificar);
        } catch (Exception e) {
            respuesta.put("ok", false);
            respuesta.put("mensaje", "Error al procesar la solicitud: " + e.getMessage());
        }
        return Response.ok(gson.toJson(respuesta)).build();
    }

    /* ── GET /api/combo/eliminar?id=x ───────────────────────────────── */
    @GET
    @Path("/eliminar")
    @Produces(MediaType.APPLICATION_JSON)
    public Response eliminar(@QueryParam("id") int id) {
        String resultado = controlador.eliminarODesactivar(id);
        Map<String, Object> respuesta = new HashMap<>();
        if (resultado.equals("eliminado")) {
            respuesta.put("ok", true);
            respuesta.put("mensaje", "Combo eliminado correctamente");
        } else if (resultado.equals("conRelaciones")) {
            respuesta.put("ok", false);
            respuesta.put("mensaje", "No se puede eliminar: el combo tiene tickets registrados");
        } else {
            respuesta.put("ok", false);
            respuesta.put("mensaje", "Error al procesar la solicitud");
        }
        respuesta.put("resultado", resultado);
        return Response.ok(gson.toJson(respuesta)).build();
    }
}
