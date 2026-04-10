/*
 *  Archivo:    usuario.js
 *  Proyecto:   El Zarape
 *  Autor:      Axel Oliva
 *  Descripcion: CRUD de usuarios (RF03 / RDF0301-RDF0304)
 *               Exporta init() para ser usado desde main.js como modulo SPA.
 */

var modalUsuario = null;

export function init() {
    modalUsuario = new bootstrap.Modal(document.getElementById("modalUsuario"));
    cargarUsuarios();

    window.cargarUsuarios     = cargarUsuarios;
    window.abrirModalAgregar  = abrirModalAgregar;
    window.abrirModalEditar   = abrirModalEditar;
    window.generarContrasenia = generarContrasenia;
    window.guardarUsuario     = guardarUsuario;
    window.eliminarUsuario    = eliminarUsuario;
    window.imprimirTabla      = imprimirTabla;
}

function cargarUsuarios() {
    var filtro = document.getElementById("txtFiltro").value.trim();
    fetch("api/usuario/listar?filtro=" + encodeURIComponent(filtro))
        .then(function(response) { return response.json(); })
        .then(function(data) { mostrarUsuarios(data); })
        .catch(function(error) {
            Swal.fire({ icon: "error", title: "Error", text: "No se pudo cargar la lista: " + error, confirmButtonColor: "#C60000" });
        });
}

function mostrarUsuarios(lista) {
    var tbody = document.getElementById("cuerpoTabla");
    tbody.innerHTML = "";

    if (lista.length === 0) {
        tbody.innerHTML = "<tr><td colspan='5' class='text-center py-4' style='color:var(--color-cafe);'>Sin registros</td></tr>";
        return;
    }

    for (var i = 0; i < lista.length; i++) {
        var u = lista[i];

        var estatus = u.activo === 1
            ? "<span class='badge-activo'>Activo</span>"
            : "<span class='badge-inactivo'>Inactivo</span>";

        var fila = "<tr>"
            + "<td>" + u.idUsuario + "</td>"
            + "<td>" + u.nombre + "</td>"
            + "<td>" + u.contrasenia + "</td>"
            + "<td>" + estatus + "</td>"
            + "<td>"
            +   "<button class='btn-zarape-secondary btn-sm me-1' onclick='abrirModalEditar(" + JSON.stringify(u) + ")'>Editar</button>"
            +   "<button class='btn-zarape-cafe btn-sm' onclick='eliminarUsuario(" + u.idUsuario + ")'>Eliminar</button>"
            + "</td>"
            + "</tr>";

        tbody.innerHTML = tbody.innerHTML + fila;
    }
}

function abrirModalAgregar() {
    document.getElementById("tituloModal").textContent = "Nuevo Usuario";
    document.getElementById("hdnIdUsuario").value = "";
    document.getElementById("txtNombre").value = "";
    document.getElementById("txtContrasenia").value = "";
    modalUsuario.show();
}

function abrirModalEditar(u) {
    document.getElementById("tituloModal").textContent = "Editar Usuario";
    document.getElementById("hdnIdUsuario").value = u.idUsuario;
    document.getElementById("txtNombre").value = u.nombre;
    document.getElementById("txtContrasenia").value = u.contrasenia;
    modalUsuario.show();
}

function generarContrasenia() {
    fetch("api/usuario/generarContrasenia")
        .then(function(response) { return response.json(); })
        .then(function(data) { document.getElementById("txtContrasenia").value = data.contrasenia; })
        .catch(function(error) {
            Swal.fire({ icon: "error", title: "Error", text: "No se pudo generar la contrasenia: " + error, confirmButtonColor: "#C60000" });
        });
}

function guardarUsuario() {
    var idUsuario   = document.getElementById("hdnIdUsuario").value;
    var nombre      = document.getElementById("txtNombre").value.trim();
    var contrasenia = document.getElementById("txtContrasenia").value.trim();

    if (nombre === "" || contrasenia === "") {
        Swal.fire({ icon: "warning", title: "Campos requeridos", text: "Por favor completa todos los campos obligatorios (*).", confirmButtonColor: "#C60000" });
        return;
    }

    if (contrasenia.length !== 12) {
        Swal.fire({ icon: "warning", title: "Contrasenia invalida", text: "La contrasenia debe tener exactamente 12 caracteres.", confirmButtonColor: "#C60000" });
        return;
    }

    var datos = { nombre: nombre, contrasenia: contrasenia };
    var url = "api/usuario/agregar";
    if (idUsuario !== "") { datos.idUsuario = parseInt(idUsuario); url = "api/usuario/modificar"; }

    fetch(url, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(datos) })
        .then(function(response) { return response.json(); })
        .then(function(data) {
            if (data.ok) {
                Swal.fire({ icon: "success", title: "Listo", text: data.mensaje, confirmButtonColor: "#C60000", timer: 1800, showConfirmButton: false });
                modalUsuario.hide();
                cargarUsuarios();
            } else {
                Swal.fire({ icon: "error", title: "Error", text: data.mensaje, confirmButtonColor: "#C60000" });
            }
        })
        .catch(function(error) {
            Swal.fire({ icon: "error", title: "Error de conexion", text: "" + error, confirmButtonColor: "#C60000" });
        });
}

function eliminarUsuario(id) {
    Swal.fire({
        title: "Eliminar Usuario", text: "Si tiene registros relacionados solo se desactivara. Deseas continuar?",
        icon: "warning", showCancelButton: true, confirmButtonColor: "#C60000", cancelButtonColor: "#805A3B",
        confirmButtonText: "Si, continuar", cancelButtonText: "Cancelar"
    }).then(function(result) {
        if (result.isConfirmed) {
            fetch("api/usuario/eliminar?id=" + id)
                .then(function(response) { return response.json(); })
                .then(function(data) {
                    Swal.fire({ icon: data.ok ? "success" : "error", title: data.ok ? "Listo" : "Error",
                        text: data.mensaje, confirmButtonColor: "#C60000", timer: 1800, showConfirmButton: false });
                    if (data.ok) { cargarUsuarios(); }
                })
                .catch(function(error) {
                    Swal.fire({ icon: "error", title: "Error", text: "" + error, confirmButtonColor: "#C60000" });
                });
        }
    });
}

function imprimirTabla() { window.print(); }