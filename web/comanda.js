/*
 *  Archivo:    comanda.js
 *  Proyecto:   El Zarape
 *  Autor:      Axel Oliva
 *  Descripcion: Punto de venta on-site (RF07-RF15).
 *               Exporta init() para ser usado desde main.js como modulo SPA.
 */

var modalPago = null;
var itemsComanda = [];
var productosMenu = [];
var combosMenu = [];
var filtroActivo = "A";

var ID_CLIENTE_ONSITE = 2;
var ID_SUCURSAL_ONSITE = 10;

export function init() {
    modalPago = new bootstrap.Modal(document.getElementById("modalPago"));
    cargarMenu();

    window.mostrarVista = mostrarVista;
    window.filtrarMenu = filtrarMenu;
    window.agregarItem = agregarItem;
    window.cambiarCantidad = cambiarCantidad;
    window.limpiarComanda = limpiarComanda;
    window.abrirModalPago = abrirModalPago;
    window.confirmarPago = confirmarPago;
    window.cargarComandas = cargarComandas;
    window.verDetallesCocina = verDetallesCocina;
    window.cambiarEstatus = cambiarEstatus;
    window.cargarHistorial = cargarHistorial;
    window.verDetalleHistorial = verDetalleHistorial;
    window.imprimirHistorial = imprimirHistorial;
}

// ── CAMBIAR VISTA (tabs) ───────────────────────────────────────────
function mostrarVista(idVista, boton) {
    var vistas = document.querySelectorAll(".vista");
    for (var i = 0; i < vistas.length; i++) {
        vistas[i].classList.remove("activa");
    }
    var tabs = document.querySelectorAll(".tab-vista");
    for (var i = 0; i < tabs.length; i++) {
        tabs[i].classList.remove("activo");
    }
    document.getElementById(idVista).classList.add("activa");
    boton.classList.add("activo");

    if (idVista === "vistaCocina") {
        cargarComandas();
    }
}

// ── CARGAR MENU ────────────────────────────────────────────────────
function cargarMenu() {
    fetch("api/comanda/menu")
            .then(function (response) {
                return response.json();
            })
            .then(function (data) {
                productosMenu = data.productos;
                combosMenu = data.combos;
                filtrarMenu("A");
            })
            .catch(function (error) {
                document.getElementById("contenedorMenu").innerHTML =
                        "<div class='col-12 text-center' style='color:var(--color-cafe);'>"
                        + "Error cargando el menu: " + error + "</div>";
            });
}

// ── FILTRAR MENU ───────────────────────────────────────────────────
function filtrarMenu(tipo) {
    filtroActivo = tipo;
    var contenedor = document.getElementById("contenedorMenu");
    contenedor.innerHTML = "";

    if (tipo === "C") {
        if (combosMenu.length === 0) {
            contenedor.innerHTML = "<div class='col-12 text-center' style='color:var(--color-cafe);'>"
                    + "Sin combos disponibles</div>";
            return;
        }
        for (var i = 0; i < combosMenu.length; i++) {
            var c = combosMenu[i];
            var card = "<div class='col-6 col-sm-4 col-md-3'>"
                + "<div class='card-producto' onclick='agregarItem(" + c.idComanda + ", "
                + JSON.stringify(c.fecha) + ", " + c.total + ", true)'>"
                + "<div style='font-size:1.8rem;'><i class='fa-solid fa-boxes-stacked' style='color:var(--color-cafe);'></i></div>"
                + "<div class='nombre'>" + c.fecha + "</div>"
                + "<div class='precio'>$" + c.total.toFixed(2) + "</div>"
                + "</div></div>";
            contenedor.innerHTML = contenedor.innerHTML + card;
        }
    } else {
        var lista = [];
        for (var i = 0; i < productosMenu.length; i++) {
            if (productosMenu[i].tipoItem === tipo) {
                lista.push(productosMenu[i]);
            }
        }
        if (lista.length === 0) {
            contenedor.innerHTML = "<div class='col-12 text-center' style='color:var(--color-cafe);'>"
                    + "Sin productos disponibles</div>";
            return;
        }
        for (var i = 0; i < lista.length; i++) {
            var p = lista[i];
            var icono = tipo === "A"
                    ? "<i class='fa-solid fa-utensils' style='color:var(--color-rojo);'></i>"
                    : "<i class='fa-solid fa-mug-hot' style='color:var(--color-cafe);'></i>";
            var card = "<div class='col-6 col-sm-4 col-md-3'>"
                    + "<div class='card-producto' onclick='agregarItem(" + p.idProducto + ", "
                    + JSON.stringify(p.nombreItem) + ", " + p.precio + ", false)'>"
                    + "<div style='font-size:1.8rem;'>" + icono + "</div>"
                    + "<div class='nombre'>" + p.nombreItem + "</div>"
                    + "<div class='precio'>$" + p.precio.toFixed(2) + "</div>"
                    + "</div></div>";
            contenedor.innerHTML = contenedor.innerHTML + card;
        }
    }
}

// ── AGREGAR ITEM A LA COMANDA ──────────────────────────────────────
function agregarItem(id, nombre, precio, esCombo) {
    for (var i = 0; i < itemsComanda.length; i++) {
        if (itemsComanda[i].id === id && itemsComanda[i].esCombo === esCombo) {
            itemsComanda[i].cantidad = itemsComanda[i].cantidad + 1;
            actualizarTicket();
            return;
        }
    }
    itemsComanda.push({id: id, nombre: nombre, precio: precio, cantidad: 1, esCombo: esCombo});
    actualizarTicket();
}

// ── CAMBIAR CANTIDAD ───────────────────────────────────────────────
function cambiarCantidad(id, esCombo, delta) {
    for (var i = 0; i < itemsComanda.length; i++) {
        if (itemsComanda[i].id === id && itemsComanda[i].esCombo === esCombo) {
            itemsComanda[i].cantidad = itemsComanda[i].cantidad + delta;
            if (itemsComanda[i].cantidad <= 0) {
                itemsComanda.splice(i, 1);
            }
            break;
        }
    }
    actualizarTicket();
}

// ── ACTUALIZAR TICKET ──────────────────────────────────────────────
function actualizarTicket() {
    var contenedor = document.getElementById("contenedorTicket");
    contenedor.innerHTML = "";

    if (itemsComanda.length === 0) {
        contenedor.innerHTML = "<p style='color:var(--color-cafe); font-size:0.85rem; text-align:center;'>"
                + "Agrega productos al pedido</p>";
        document.getElementById("lblSubtotal").textContent = "$0.00";
        document.getElementById("lblIva").textContent = "$0.00";
        document.getElementById("lblTotal").textContent = "$0.00";
        return;
    }

    var subtotal = 0;
    for (var i = 0; i < itemsComanda.length; i++) {
        var item = itemsComanda[i];
        var totalItem = item.precio * item.cantidad;
        subtotal = subtotal + totalItem;

        var fila = "<div class='fila-ticket'>"
                + "<div style='flex:1;'>"
                + "<div style='font-weight:bold; font-size:0.85rem;'>" + item.nombre + "</div>"
                + "<div style='color:var(--color-cafe); font-size:0.78rem;'>$" + item.precio.toFixed(2) + " c/u</div>"
                + "</div>"
                + "<div class='d-flex align-items-center gap-1'>"
                + "<button onclick='cambiarCantidad(" + item.id + ", " + item.esCombo + ", -1)' "
                + "style='background:var(--color-cafe);color:#fff;border:none;border-radius:50%;"
                + "width:22px;height:22px;font-size:0.9rem;cursor:pointer;'>-</button>"
                + "<span style='min-width:18px; text-align:center;'>" + item.cantidad + "</span>"
                + "<button onclick='cambiarCantidad(" + item.id + ", " + item.esCombo + ", 1)' "
                + "style='background:var(--color-naranja);color:#fff;border:none;border-radius:50%;"
                + "width:22px;height:22px;font-size:0.9rem;cursor:pointer;'>+</button>"
                + "</div>"
                + "<div style='min-width:55px; text-align:right; font-weight:bold;'>"
                + "$" + totalItem.toFixed(2)
                + "</div>"
                + "</div>";
        contenedor.innerHTML = contenedor.innerHTML + fila;
    }

    var iva = subtotal * 0.16;
    var total = subtotal + iva;

    document.getElementById("lblSubtotal").textContent = "$" + subtotal.toFixed(2);
    document.getElementById("lblIva").textContent = "$" + iva.toFixed(2);
    document.getElementById("lblTotal").textContent = "$" + total.toFixed(2);
}

// ── LIMPIAR COMANDA ────────────────────────────────────────────────
function limpiarComanda() {
    itemsComanda = [];
    actualizarTicket();
}

// ── ABRIR MODAL PAGO ──────────────────────────────────────────────
function abrirModalPago() {
    if (itemsComanda.length === 0) {
        Swal.fire({
            icon: "warning",
            title: "Comanda vacia",
            text: "Agrega al menos un producto antes de pagar.",
            confirmButtonColor: "#C60000"
        });
        return;
    }
    document.getElementById("txtNumTarjeta").value = "";
    document.getElementById("txtTitular").value = "";
    document.getElementById("txtVencimiento").value = "";
    document.getElementById("txtCvv").value = "";
    document.getElementById("txtTotalPagar").value = document.getElementById("lblTotal").textContent;
    modalPago.show();
}

// ── CONFIRMAR PAGO ─────────────────────────────────────────────────
function confirmarPago() {
    var numTarjeta = document.getElementById("txtNumTarjeta").value.trim();
    var titular = document.getElementById("txtTitular").value.trim();
    var vencimiento = document.getElementById("txtVencimiento").value.trim();
    var cvv = document.getElementById("txtCvv").value.trim();

    if (numTarjeta === "" || titular === "" || vencimiento === "" || cvv === "") {
        Swal.fire({
            icon: "warning",
            title: "Campos requeridos",
            text: "Por favor completa todos los datos de la tarjeta.",
            confirmButtonColor: "#C60000"
        });
        return;
    }

    if (numTarjeta.length < 16) {
        Swal.fire({
            icon: "warning",
            title: "Numero invalido",
            text: "El numero de tarjeta debe tener 16 digitos.",
            confirmButtonColor: "#C60000"
        });
        return;
    }

    var detalles = [];
    for (var i = 0; i < itemsComanda.length; i++) {
        var item = itemsComanda[i];
        var detalle = {cantidad: item.cantidad, precio: item.precio};
        if (item.esCombo) {
            detalle.idCombo = item.id;
            detalle.idProducto = null;
        } else {
            detalle.idProducto = item.id;
            detalle.idCombo = null;
        }
        detalles.push(detalle);
    }

    var datos = {
        idCliente: ID_CLIENTE_ONSITE,
        idSucursal: ID_SUCURSAL_ONSITE,
        detalles: detalles
    };

    fetch("api/comanda/registrarPago", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(datos)
    })
            .then(function (response) {
                return response.json();
            })
            .then(function (data) {
                if (data.ok) {
                    modalPago.hide();
                    Swal.fire({
                        icon: "success",
                        title: "Pago exitoso",
                        html: "<p>Tu comanda ha sido registrada.</p>"
                                + "<p style='font-size:1.3rem; color:#C60000; font-weight:bold;'>"
                                + "Ticket #" + data.idTicket + "</p>"
                                + "<p style='color:#805A3B;'>Espera el aviso cuando tu pedido este listo.</p>",
                        confirmButtonColor: "#C60000",
                        confirmButtonText: "Aceptar"
                    }).then(function () {
                        limpiarComanda();
                    });
                } else {
                    Swal.fire({
                        icon: "error",
                        title: "Error",
                        text: data.mensaje,
                        confirmButtonColor: "#C60000"
                    });
                }
            })
            .catch(function (error) {
                Swal.fire({
                    icon: "error",
                    title: "Error de conexion",
                    text: "" + error,
                    confirmButtonColor: "#C60000"
                });
            });
}

// ── CARGAR COMANDAS (cocina) ───────────────────────────────────────
function cargarComandas() {
    var fecha = document.getElementById("txtFiltroFecha").value;
    var estatus = document.getElementById("selFiltroEstatus").value;

    fetch("api/comanda/listar?fecha=" + encodeURIComponent(fecha)
            + "&estatus=" + encodeURIComponent(estatus))
            .then(function (response) {
                return response.json();
            })
            .then(function (data) {
                mostrarComandas(data);
            })
            .catch(function (error) {
                document.getElementById("contenedorComandas").innerHTML =
                        "<div class='col-12 text-center' style='color:var(--color-cafe);'>"
                        + "Error: " + error + "</div>";
            });
}

// ── MOSTRAR COMANDAS (cocina) ──────────────────────────────────────
function mostrarComandas(lista) {
    var contenedor = document.getElementById("contenedorComandas");
    contenedor.innerHTML = "";

    if (lista.length === 0) {
        contenedor.innerHTML = "<div class='col-12 text-center py-4' style='color:var(--color-cafe);'>"
                + "Sin comandas para mostrar</div>";
        return;
    }

    for (var i = 0; i < lista.length; i++) {
        var c = lista[i];
        var badgeEstatus = "";
        var btnAccion = "";

        if (c.estatus === 1) {
            badgeEstatus = "<span class='badge-estatus-1'>En servicio</span>";
            btnAccion = "<button class='btn-zarape-primary btn-sm mt-2' "
                    + "onclick='cambiarEstatus(" + c.idComanda + ", 2)'>Marcar Lista ✅</button>";
        } else if (c.estatus === 2) {
            badgeEstatus = "<span class='badge-estatus-2'>Lista 🔔</span>";
            btnAccion = "<button class='btn-zarape-cafe btn-sm mt-2' "
                    + "onclick='cambiarEstatus(" + c.idComanda + ", 3)'>Marcar Entregada</button>";
        } else {
            badgeEstatus = "<span class='badge-estatus-3'>Entregada</span>";
        }

        var card = "<div class='col-12 col-sm-6 col-md-4'>"
                + "<div class='card-zarape' style='border-left:4px solid var(--color-naranja);'>"
                + "<div class='d-flex justify-content-between align-items-center mb-2'>"
                + "<strong style='color:var(--color-rojo);'>Comanda #" + c.idComanda + "</strong>"
                + badgeEstatus
                + "</div>"
                + "<div style='font-size:0.83rem; color:var(--color-cafe);'>Ticket #" + c.idTicket + " | " + (c.fecha || "") + "</div>"
                + "<div style='font-weight:bold; margin-top:4px;'>$" + c.total.toFixed(2) + "</div>"
                + "<button class='btn-zarape-secondary btn-sm mt-2 me-1' "
                + "onclick='verDetallesCocina(" + c.idTicket + ", " + c.idComanda + ")'>Ver detalle</button>"
                + btnAccion
                + "<div id='detalle-cocina-" + c.idComanda + "' style='display:none; margin-top:8px;'></div>"
                + "</div>"
                + "</div>";

        contenedor.innerHTML = contenedor.innerHTML + card;
    }
}

// ── VER DETALLES COCINA ────────────────────────────────────────────
function verDetallesCocina(idTicket, idComanda) {
    var div = document.getElementById("detalle-cocina-" + idComanda);

    if (div.style.display !== "none") {
        div.style.display = "none";
        return;
    }

    fetch("api/comanda/detalles?idTicket=" + idTicket)
            .then(function (response) {
                return response.json();
            })
            .then(function (data) {
                var html = "<div style='border-top:1px dashed #ddd; padding-top:6px; font-size:0.82rem;'>";
                for (var i = 0; i < data.length; i++) {
                    var tipo = data[i].tipoItem === "combo" ? "🎁" : "🍽️";
                    html = html + "<div>" + tipo + " " + data[i].nombreItem
                            + " x<strong>" + data[i].cantidad + "</strong>"
                            + " — $" + (data[i].precio * data[i].cantidad).toFixed(2) + "</div>";
                }
                html = html + "</div>";
                div.innerHTML = html;
                div.style.display = "block";
            })
            .catch(function (error) {
                div.innerHTML = "<span style='color:red;font-size:0.8rem;'>Error: " + error + "</span>";
                div.style.display = "block";
            });
}

// ── CAMBIAR ESTATUS ────────────────────────────────────────────────
function cambiarEstatus(idComanda, nuevoEstatus) {
    fetch("api/comanda/cambiarEstatus?id=" + idComanda + "&estatus=" + nuevoEstatus)
            .then(function (response) {
                return response.json();
            })
            .then(function (data) {
                if (data.ok) {
                    if (nuevoEstatus === 2) {
                        Swal.fire({
                            icon: "success",
                            title: "Comanda Lista",
                            text: "Se ha notificado que la comanda #" + idComanda + " esta lista.",
                            confirmButtonColor: "#C60000",
                            timer: 2000,
                            showConfirmButton: false
                        });
                    }
                    cargarComandas();
                } else {
                    Swal.fire({
                        icon: "error",
                        title: "Error",
                        text: data.mensaje,
                        confirmButtonColor: "#C60000"
                    });
                }
            })
            .catch(function (error) {
                Swal.fire({
                    icon: "error",
                    title: "Error",
                    text: "" + error,
                    confirmButtonColor: "#C60000"
                });
            });
}

// ── HISTORIAL ─────────────────────────────────────────────────────
function cargarHistorial() {
    var fecha = document.getElementById("txtHistorialFecha").value;
    fetch("api/comanda/listar?fecha=" + encodeURIComponent(fecha) + "&estatus=")
            .then(function (response) {
                return response.json();
            })
            .then(function (data) {
                mostrarHistorial(data);
            })
            .catch(function (error) {
                Swal.fire({
                    icon: "error",
                    title: "Error",
                    text: "" + error,
                    confirmButtonColor: "#C60000"
                });
            });
}

function mostrarHistorial(lista) {
    var tbody = document.getElementById("cuerpoHistorial");
    tbody.innerHTML = "";

    if (lista.length === 0) {
        tbody.innerHTML = "<tr><td colspan='6' class='text-center py-4' "
                + "style='color:var(--color-cafe);'>Sin registros</td></tr>";
        return;
    }

    var etiquetas = ["", "En servicio", "Lista", "Entregada"];

    for (var i = 0; i < lista.length; i++) {
        var c = lista[i];
        var estLbl = etiquetas[c.estatus] || "Desconocido";
        var fila = "<tr>"
                + "<td>#" + c.idComanda + "</td>"
                + "<td>#" + c.idTicket + "</td>"
                + "<td>" + (c.fecha || "-") + "</td>"
                + "<td>$" + c.total.toFixed(2) + "</td>"
                + "<td>" + estLbl + "</td>"
                + "<td>"
                + "<button class='btn-zarape-cafe btn-sm' "
                + "onclick='verDetalleHistorial(" + c.idTicket + ", " + c.idComanda + ")'>Ver</button>"
                + "<div id='detalle-hist-" + c.idComanda + "' style='display:none;'></div>"
                + "</td>"
                + "</tr>";
        tbody.innerHTML = tbody.innerHTML + fila;
    }
}

function verDetalleHistorial(idTicket, idComanda) {
    var div = document.getElementById("detalle-hist-" + idComanda);

    if (div.style.display !== "none") {
        div.style.display = "none";
        return;
    }

    fetch("api/comanda/detalles?idTicket=" + idTicket)
            .then(function (response) {
                return response.json();
            })
            .then(function (data) {
                var html = "<div style='border-top:1px dashed #ddd; padding-top:6px; font-size:0.82rem;'>";
                if (data.length === 0) {
                    html = html + "<em style='color:var(--color-cafe);'>Sin productos</em>";
                } else {
                    for (var i = 0; i < data.length; i++) {
                        var tipo = data[i].tipoItem === "combo" ? "🎁" : "🍽️";
                        html = html + "<div>" + tipo + " " + data[i].nombreItem
                                + " x<strong>" + data[i].cantidad + "</strong>"
                                + " — $" + (data[i].precio * data[i].cantidad).toFixed(2) + "</div>";
                    }
                }
                html = html + "</div>";
                div.innerHTML = html;
                div.style.display = "block";
            })
            .catch(function (error) {
                div.innerHTML = "<span style='color:red;font-size:0.8rem;'>Error: " + error + "</span>";
                div.style.display = "block";
            });
}

function imprimirHistorial() {
    window.print();
}