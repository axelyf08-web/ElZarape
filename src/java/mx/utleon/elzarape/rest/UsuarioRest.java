package mx.utleon.elzarape.rest;

import com.google.gson.Gson;
import mx.utleon.elzarape.controlador.UsuarioControlador;
import mx.utleon.elzarape.modelo.Usuario;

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
 * Archivo: UsuarioRest.java Proyecto: El Zarape Autor: Axel Oliva Base URL:
 * /api/usuario
 */
@Path("/usuario")
public class UsuarioRest {

    private Gson gson = new Gson();
    private UsuarioControlador controlador = new UsuarioControlador();

    /* ── GET /api/usuario/login?nombre=x&contrasenia=x ─────────────── */
    @GET
    @Path("/login")
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(@QueryParam("nombre") String nombre,
            @QueryParam("contrasenia") String contrasenia) {
        Usuario u = controlador.login(nombre, contrasenia);
        Map<String, Object> respuesta = new HashMap<>();
        if (u != null) {
            respuesta.put("ok", true);
            respuesta.put("idUsuario", u.getIdUsuario());
            respuesta.put("nombre", u.getNombre());
        } else {
            respuesta.put("ok", false);
            respuesta.put("mensaje", "Usuario o contrasenia incorrectos");
        }
        return Response.ok(gson.toJson(respuesta)).build();
    }

    /* ── GET /api/usuario/listar?filtro=x ──────────────────────────── */
    @GET
    @Path("/listar")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listar(@QueryParam("filtro") String filtro) {
        List<Usuario> lista = controlador.listar(filtro);
        return Response.ok(gson.toJson(lista)).build();
    }

    /* ── GET /api/usuario/generarContrasenia ───────────────────────── */
    @GET
    @Path("/generarContrasenia")
    @Produces(MediaType.APPLICATION_JSON)
    public Response generarContrasenia() {
        String contrasenia = UsuarioControlador.generarContrasenia();
        Map<String, String> respuesta = new HashMap<>();
        respuesta.put("contrasenia", contrasenia);
        return Response.ok(gson.toJson(respuesta)).build();
    }

    /* ── POST /api/usuario/agregar ──────────────────────────────────── */
    @POST
    @Path("/agregar")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response agregar(InputStream bodyStream) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            String body = new String(bodyStream.readAllBytes(), StandardCharsets.UTF_8);
            Usuario u = gson.fromJson(body, Usuario.class);
            boolean ok = controlador.agregar(u);
            respuesta.put("ok", ok);
            respuesta.put("mensaje", ok ? "Usuario guardado correctamente" : "Error al guardar usuario");
        } catch (Exception e) {
            respuesta.put("ok", false);
            respuesta.put("mensaje", "Error al procesar la solicitud: " + e.getMessage());
        }
        return Response.ok(gson.toJson(respuesta)).build();
    }

    /* ── POST /api/usuario/modificar ────────────────────────────────── */
    @POST
    @Path("/modificar")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response modificar(InputStream bodyStream) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            String body = new String(bodyStream.readAllBytes(), StandardCharsets.UTF_8);
            Usuario u = gson.fromJson(body, Usuario.class);
            boolean ok = controlador.modificar(u);
            respuesta.put("ok", ok);
            respuesta.put("mensaje", ok ? "Usuario actualizado correctamente" : "Error al actualizar usuario");
        } catch (Exception e) {
            respuesta.put("ok", false);
            respuesta.put("mensaje", "Error al procesar la solicitud: " + e.getMessage());
        }
        return Response.ok(gson.toJson(respuesta)).build();
    }

    /* ── GET /api/usuario/eliminar?id=x ────────────────────────────── */
    @GET
    @Path("/eliminar")
    @Produces(MediaType.APPLICATION_JSON)
    public Response eliminar(@QueryParam("id") int id) {
        String resultado = controlador.eliminarODesactivar(id);
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("ok", !resultado.equals("error"));
        respuesta.put("resultado", resultado);
        if (resultado.equals("eliminado")) {
            respuesta.put("mensaje", "Usuario eliminado correctamente");
        } else if (resultado.equals("desactivado")) {
            respuesta.put("mensaje", "Usuario desactivado (tiene registros relacionados)");
        } else {
            respuesta.put("mensaje", "Error al procesar la solicitud");
        }
        return Response.ok(gson.toJson(respuesta)).build();
    }
}
