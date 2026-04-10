/*
 *  Archivo:    main.js
 *  Proyecto:   El Zarape
 *  Autor:      Axel Oliva
 *  Descripcion: Controlador SPA. Carga fragmentos HTML en #admin-content
 *               e importa el JS de cada modulo dinamicamente.
 */

// ── Variables de modulo ────────────────────────────────────────────
var moduloSucursales = null;
var moduloUsuarios   = null;
var moduloAlimentos  = null;
var moduloBebidas    = null;
var moduloCombos     = null;
var moduloComandas   = null;

// ── Verificacion de sesion ─────────────────────────────────────────
function verificarSesion() {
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
        }).then(function() {
            window.location.href = "index.html";
        });
        return false;
    }
    document.getElementById("lblUsuario").textContent = "Hola, " + nombre;
    return true;
}

// ── Cerrar sesion ──────────────────────────────────────────────────
function cerrarSesion() {
    Swal.fire({
        title: "Cerrar Sesion",
        text: "Deseas salir del sistema?",
        icon: "question",
        showCancelButton: true,
        confirmButtonColor: "#C60000",
        cancelButtonColor: "#805A3B",
        confirmButtonText: "Si, salir",
        cancelButtonText: "Cancelar"
    }).then(function(result) {
        if (result.isConfirmed) {
            sessionStorage.clear();
            window.location.href = "index.html";
        }
    });
}

// ── Marcar enlace activo en sidebar ───────────────────────────────
function marcarActivo(id) {
    var links = document.querySelectorAll(".sidebar a");
    for (var i = 0; i < links.length; i++) {
        links[i].classList.remove("activo");
    }
    document.getElementById(id).classList.add("activo");
}

// ── Limpiar funciones globales del modulo anterior ────────────────
function limpiarModulo() {
    var funciones = [
        "cargarSucursales", "guardarSucursal", "eliminarSucursal",
        "cargarUsuarios", "generarContrasenia", "guardarUsuario", "eliminarUsuario",
        "cargarAlimentos", "guardarAlimento", "eliminarAlimento",
        "cargarBebidas", "guardarBebida", "eliminarBebida",
        "cargarCombos", "verDetalles", "agregarProductoLista", "quitarProducto",
        "refrescarTablaDetalles", "recalcularTotal", "guardarCombo", "eliminarCombo",
        "mostrarVista", "filtrarMenu", "agregarItem", "cambiarCantidad",
        "limpiarComanda", "abrirModalPago", "confirmarPago", "cargarComandas",
        "verDetallesCocina", "cambiarEstatus", "cargarHistorial",
        "verDetalleHistorial", "imprimirHistorial", "imprimirTabla",
        "abrirModalAgregar", "abrirModalEditar", "previsualizarFoto"
    ];
    for (var i = 0; i < funciones.length; i++) {
        window[funciones[i]] = undefined;
    }
}

// ── CARGAR MODULO SUCURSALES ───────────────────────────────────────
function cargarModuloSucursales() {
    marcarActivo("linkSucursales");
    limpiarModulo();
    fetch("sucursales.html")
        .then(function(response) {
            return response.text();
        })
        .then(function(html) {
            document.getElementById("admin-content").innerHTML = html;
            import("./sucursal.js").then(function(controller) {
                moduloSucursales = controller;
                moduloSucursales.init();
            });
        });
}

// ── CARGAR MODULO USUARIOS ─────────────────────────────────────────
function cargarModuloUsuarios() {
    marcarActivo("linkUsuarios");
    limpiarModulo();
    fetch("usuarios.html")
        .then(function(response) {
            return response.text();
        })
        .then(function(html) {
            document.getElementById("admin-content").innerHTML = html;
            import("./usuario.js").then(function(controller) {
                moduloUsuarios = controller;
                moduloUsuarios.init();
            });
        });
}

// ── CARGAR MODULO ALIMENTOS ────────────────────────────────────────
function cargarModuloAlimentos() {
    marcarActivo("linkAlimentos");
    limpiarModulo();
    fetch("alimentos.html")
        .then(function(response) {
            return response.text();
        })
        .then(function(html) {
            document.getElementById("admin-content").innerHTML = html;
            import("./alimento.js").then(function(controller) {
                moduloAlimentos = controller;
                moduloAlimentos.init();
            });
        });
}

// ── CARGAR MODULO BEBIDAS ──────────────────────────────────────────
function cargarModuloBebidas() {
    marcarActivo("linkBebidas");
    limpiarModulo();
    fetch("bebidas.html")
        .then(function(response) {
            return response.text();
        })
        .then(function(html) {
            document.getElementById("admin-content").innerHTML = html;
            import("./bebida.js").then(function(controller) {
                moduloBebidas = controller;
                moduloBebidas.init();
            });
        });
}

// ── CARGAR MODULO COMBOS ───────────────────────────────────────────
function cargarModuloCombos() {
    marcarActivo("linkCombos");
    limpiarModulo();
    fetch("combos.html")
        .then(function(response) {
            return response.text();
        })
        .then(function(html) {
            document.getElementById("admin-content").innerHTML = html;
            import("./combo.js").then(function(controller) {
                moduloCombos = controller;
                moduloCombos.init();
            });
        });
}

// ── CARGAR MODULO COMANDAS ─────────────────────────────────────────
function cargarModuloComandas() {
    marcarActivo("linkComandas");
    limpiarModulo();
    fetch("comandas.html")
        .then(function(response) {
            return response.text();
        })
        .then(function(html) {
            document.getElementById("admin-content").innerHTML = html;
            import("./comanda.js").then(function(controller) {
                moduloComandas = controller;
                moduloComandas.init();
            });
        });
}

// ── Exponer funciones al scope global para los onclick del HTML ────
window.cerrarSesion           = cerrarSesion;
window.cargarModuloSucursales = cargarModuloSucursales;
window.cargarModuloUsuarios   = cargarModuloUsuarios;
window.cargarModuloAlimentos  = cargarModuloAlimentos;
window.cargarModuloBebidas    = cargarModuloBebidas;
window.cargarModuloCombos     = cargarModuloCombos;
window.cargarModuloComandas   = cargarModuloComandas;

// ── Inicio: verificar sesion y cargar modulo por defecto ───────────
window.addEventListener("pageshow", function(event) {
    if (!verificarSesion()) {
        return;
    }
});

window.onload = function() {
    if (!verificarSesion()) {
        return;
    }
    cargarModuloSucursales();
};