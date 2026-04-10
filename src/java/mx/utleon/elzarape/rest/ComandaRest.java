package mx.utleon.elzarape.rest;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mx.utleon.elzarape.controlador.ComandaControlador;
import mx.utleon.elzarape.modelo.Comanda;
import mx.utleon.elzarape.modelo.DetalleTicket;
import mx.utleon.elzarape.modelo.Ticket;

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
 * Archivo: ComandaRest.java Proyecto: El Zarape Autor: Axel Oliva Base URL:
 * /api/comanda
 */
@Path("/comanda")
public class ComandaRest {

    private Gson gson = new Gson();
    private ComandaControlador controlador = new ComandaControlador();

    /* ── GET /api/comanda/menu ──────────────────────────────────────── */
    @GET
    @Path("/menu")
    @Produces(MediaType.APPLICATION_JSON)
    public Response menu() {
        List<DetalleTicket> productos = controlador.listarProductosMenu();
        List<Comanda> combos = controlador.listarCombosMenu();
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("productos", productos);
        respuesta.put("combos", combos);
        return Response.ok(gson.toJson(respuesta)).build();
    }

    /* ── POST /api/comanda/registrarPago ────────────────────────────── */
 /* Body: { idCliente, idSucursal, detalles: [{idProducto, idCombo, cantidad, precio}] } */
    @POST
    @Path("/registrarPago")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response registrarPago(InputStream bodyStream) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            String body = new String(bodyStream.readAllBytes(), StandardCharsets.UTF_8);
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();

            Ticket ticket = new Ticket();
            ticket.setIdCliente(json.get("idCliente").getAsInt());
            ticket.setIdSucursal(json.get("idSucursal").getAsInt());

            List<DetalleTicket> detalles = new ArrayList<>();
            JsonArray arr = json.getAsJsonArray("detalles");
            for (int i = 0; i < arr.size(); i++) {
                JsonObject item = arr.get(i).getAsJsonObject();
                DetalleTicket d = new DetalleTicket();
                d.setCantidad(item.get("cantidad").getAsInt());
                d.setPrecio(item.get("precio").getAsDouble());
                d.setIdProducto(item.has("idProducto") && !item.get("idProducto").isJsonNull()
                        ? item.get("idProducto").getAsInt() : 0);
                d.setIdCombo(item.has("idCombo") && !item.get("idCombo").isJsonNull()
                        ? item.get("idCombo").getAsInt() : 0);
                detalles.add(d);
            }

            String resultadoPago = controlador.registrarPago(ticket, detalles);
            boolean esNumero = resultadoPago.matches("[0-9]+");
            if (esNumero) {
                respuesta.put("ok", true);
                respuesta.put("idTicket", Integer.parseInt(resultadoPago));
                respuesta.put("mensaje", "Pago registrado correctamente");
            } else {
                respuesta.put("ok", false);
                respuesta.put("mensaje", resultadoPago);
            }
        } catch (Exception e) {
            respuesta.put("ok", false);
            respuesta.put("mensaje", "Error al procesar la solicitud: " + e.getMessage());
        }
        return Response.ok(gson.toJson(respuesta)).build();
    }

    /* ── GET /api/comanda/listar?fecha=x&estatus=x ──────────────────── */
    @GET
    @Path("/listar")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listar(@QueryParam("fecha") String fecha,
            @QueryParam("estatus") String estatus) {
        List<Comanda> lista = controlador.listarComandas(fecha, estatus);
        return Response.ok(gson.toJson(lista)).build();
    }

    /* ── GET /api/comanda/detalles?idTicket=x ───────────────────────── */
    @GET
    @Path("/detalles")
    @Produces(MediaType.APPLICATION_JSON)
    public Response detalles(@QueryParam("idTicket") int idTicket) {
        List<DetalleTicket> lista = controlador.listarDetallesTicket(idTicket);
        return Response.ok(gson.toJson(lista)).build();
    }

    /* ── GET /api/comanda/cambiarEstatus?id=x&estatus=x ─────────────── */
    @GET
    @Path("/cambiarEstatus")
    @Produces(MediaType.APPLICATION_JSON)
    public Response cambiarEstatus(@QueryParam("id") int id,
            @QueryParam("estatus") int estatus) {
        boolean ok = controlador.cambiarEstatus(id, estatus);
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("ok", ok);
        respuesta.put("mensaje", ok ? "Estatus actualizado" : "Error al actualizar estatus");
        return Response.ok(gson.toJson(respuesta)).build();
    }
}
