/*
 *  Archivo:    menu.js
 *  Proyecto:   El Zarape
 *  Autor:      Axel Oliva
 *  Descripcion: Logica del menu principal (RDF0101)
 */

// ── Proteccion de ruta ─────────────────────────────────────────────
window.addEventListener("pageshow", function (event) {
    var nombre = sessionStorage.getItem("nombreUsuario");
    if (!nombre) {
        Swal.fire({
            title: "Acceso Denegado",
            text: "Debes iniciar sesion primero.",
            icon: "warning",
            confirmButtonColor: "#C60000",
            confirmButtonText: "Ir al Login",
            allowOutsideClick: false,
            allowEscapeKey: false
        }).then(function () {
            window.location.href = "index.html";
        });
    }
});

function verificarSesion() {
    var nombre = sessionStorage.getItem("nombreUsuario");
    if (!nombre) {
        window.location.href = "index.html";
        return;
    }
    document.getElementById("lblUsuario").textContent = "Hola, " + nombre;
}

function cerrarSesion() {
    Swal.fire({
        title: "Cerrar Sesión",
        text: "Deseas salir del sistema?",
        icon: "question",
        showCancelButton: true,
        confirmButtonColor: "#C60000",
        cancelButtonColor: "#805A3B",
        confirmButtonText: "Si, salir",
        cancelButtonText: "Cancelar"
    }).then(function (result) {
        if (result.isConfirmed) {
            sessionStorage.clear();
            window.location.href = "index.html";
        }
    });
}

verificarSesion();