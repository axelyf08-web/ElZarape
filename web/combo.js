/*
 *  Archivo:    combo.js
 *  Proyecto:   El Zarape
 *  Autor:      Axel Oliva
 *  Descripcion: CRUD de combos (RF06 / RDF0601-RDF0604).
 *               Exporta init() para ser usado desde main.js como modulo SPA.
 */

var modalCombo = null;
var productosEnCombo = [];
var productosDisponibles = [];

export function init() {
    modalCombo = new bootstrap.Modal(document.getElementById("modalCombo"));
    cargarCombos();
    cargarProductosDisponibles();

    window.cargarCombos = cargarCombos;
    window.abrirModalAgregar = abrirModalAgregar;
    window.abrirModalEditar = abrirModalEditar;
    window.verDetalles = verDetalles;
    window.agregarProductoLista = agregarProductoLista;
    window.quitarProducto = quitarProducto;
    window.guardarCombo = guardarCombo;
    window.eliminarCombo = eliminarCombo;
    window.imprimirTabla = imprimirTabla;
}

function cargarProductosDisponibles() {
    fetch("api/combo/productos")
            .then(function (response) {
                return response.json();
            })
            .then(function (data) {
                productosDisponibles = data;
                mostrarSelectProductos();
            })
            .catch(function (error) {
                console.log("Error cargando productos: " + error);
            });
}

function mostrarSelectProductos() {
    var select = document.getElementById("selProducto");
    select.innerHTML = "<option value=''>-- Selecciona un producto --</option>";

    for (var i = 0; i < productosDisponibles.length; i++) {
        var p = productosDisponibles[i];
        var tipo = p.tipoProducto === "A" ? "🍽️ " : "🥤 ";
        var op = "<option value='" + p.idProducto + "' "
                + "data-precio='" + p.precio + "' "
                + "data-nombre='" + p.nombreProducto + "' "
                + "data-tipo='" + p.tipoProducto + "'>"
                + tipo + p.nombreProducto + " - $" + p.precio.toFixed(2)
                + "</option>";
        select.innerHTML = select.innerHTML + op;
    }
}

function cargarCombos() {
    var filtro = document.getElementById("txtFiltro").value.trim();
    fetch("api/combo/listar?filtro=" + encodeURIComponent(filtro))
            .then(function (response) {
                return response.json();
            })
            .then(function (data) {
                mostrarCombos(data);
            })
            .catch(function (error) {
                Swal.fire({
                    icon: "error",
                    title: "Error",
                    text: "No se pudo cargar la lista: " + error,
                    confirmButtonColor: "#C60000"
                });
            });
}

function mostrarCombos(lista) {
    var tbody = document.getElementById("cuerpoTabla");
    tbody.innerHTML = "";

    if (lista.length === 0) {
        tbody.innerHTML = "<tr><td colspan='5' class='text-center py-4' "
                + "style='color:var(--color-cafe);'>Sin registros</td></tr>";
        return;
    }

    for (var i = 0; i < lista.length; i++) {
        var c = lista[i];
        var fila = "<tr>"
                + "<td>" + c.idCombo + "</td>"
                + "<td>" + c.nombre + "</td>"
                + "<td>$" + c.total.toFixed(2) + "</td>"
                + "<td>"
                + "<button class='btn-zarape-cafe btn-sm' "
                + "onclick='verDetalles(" + c.idCombo + ", this)'>Ver productos</button>"
                + "</td>"
                + "<td>"
                + "<button class='btn-zarape-secondary btn-sm me-1' "
                + "onclick='abrirModalEditar(" + c.idCombo + ", " + JSON.stringify(c.nombre) + ", " + c.total + ")'>Editar</button>"
                + "<button class='btn-zarape-cafe btn-sm' "
                + "onclick='eliminarCombo(" + c.idCombo + ")'>Eliminar</button>"
                + "</td>"
                + "</tr>"
                + "<tr id='detalle-" + c.idCombo + "' style='display:none;'>"
                + "<td colspan='5' style='background:var(--color-claro); padding:8px 20px;'>"
                + "<div id='contenido-detalle-" + c.idCombo + "'>Cargando...</div>"
                + "</td>"
                + "</tr>";

        tbody.innerHTML = tbody.innerHTML + fila;
    }
}

function verDetalles(idCombo, boton) {
    var filaDetalle = document.getElementById("detalle-" + idCombo);

    if (filaDetalle.style.display !== "none") {
        filaDetalle.style.display = "none";
        boton.textContent = "Ver productos";
        return;
    }

    fetch("api/combo/detalles?id=" + idCombo)
            .then(function (response) {
                return response.json();
            })
            .then(function (data) {
                var html = "";
                if (data.length === 0) {
                    html = "<em style='color:var(--color-cafe);'>Sin productos</em>";
                } else {
                    for (var i = 0; i < data.length; i++) {
                        var tipo = data[i].tipoProducto === "A" ? "🍽️" : "🥤";
                        html = html + "<span class='me-3'>" + tipo + " "
                                + data[i].nombreProducto
                                + " <strong>$" + data[i].precio.toFixed(2) + "</strong></span>";
                    }
                }
                document.getElementById("contenido-detalle-" + idCombo).innerHTML = html;
                filaDetalle.style.display = "";
                boton.textContent = "Ocultar";
            })
            .catch(function (error) {
                console.log("Error detalles: " + error);
            });
}

function abrirModalAgregar() {
    document.getElementById("tituloModal").textContent = "Nuevo Combo";
    document.getElementById("hdnIdCombo").value = "";
    document.getElementById("txtNombre").value = "";
    document.getElementById("txtTotal").value = "0.00";
    document.getElementById("selProducto").value = "";
    productosEnCombo = [];
    refrescarTablaDetalles();
    modalCombo.show();
}

function abrirModalEditar(idCombo, nombre, total) {
    document.getElementById("tituloModal").textContent = "Editar Combo";
    document.getElementById("hdnIdCombo").value = idCombo;
    document.getElementById("txtNombre").value = nombre;
    document.getElementById("txtTotal").value = total.toFixed(2);
    document.getElementById("selProducto").value = "";
    productosEnCombo = [];

    fetch("api/combo/detalles?id=" + idCombo)
            .then(function (response) {
                return response.json();
            })
            .then(function (data) {
                for (var i = 0; i < data.length; i++) {
                    productosEnCombo.push({
                        idProducto: data[i].idProducto,
                        nombreProducto: data[i].nombreProducto,
                        precio: data[i].precio,
                        tipoProducto: data[i].tipoProducto
                    });
                }
                refrescarTablaDetalles();
                recalcularTotal();
            })
            .catch(function (error) {
                console.log("Error cargando detalles para editar: " + error);
            });

    modalCombo.show();
}

function agregarProductoLista() {
    var select = document.getElementById("selProducto");
    var idProducto = select.value;

    if (idProducto === "") {
        Swal.fire({
            icon: "warning",
            title: "Selecciona un producto",
            text: "Por favor elige un producto del listado.",
            confirmButtonColor: "#C60000"
        });
        return;
    }

    for (var i = 0; i < productosEnCombo.length; i++) {
        if (productosEnCombo[i].idProducto === parseInt(idProducto)) {
            Swal.fire({
                icon: "info",
                title: "Producto ya agregado",
                text: "Este producto ya esta en el combo.",
                confirmButtonColor: "#C60000"
            });
            return;
        }
    }

    var opcion = select.options[select.selectedIndex];
    var producto = {
        idProducto: parseInt(idProducto),
        nombreProducto: opcion.getAttribute("data-nombre"),
        precio: parseFloat(opcion.getAttribute("data-precio")),
        tipoProducto: opcion.getAttribute("data-tipo")
    };

    productosEnCombo.push(producto);
    refrescarTablaDetalles();
    recalcularTotal();
    select.value = "";
}

function quitarProducto(idProducto) {
    var nuevaLista = [];
    for (var i = 0; i < productosEnCombo.length; i++) {
        if (productosEnCombo[i].idProducto !== idProducto) {
            nuevaLista.push(productosEnCombo[i]);
        }
    }
    productosEnCombo = nuevaLista;
    refrescarTablaDetalles();
    recalcularTotal();
}

function refrescarTablaDetalles() {
    var tbody = document.getElementById("cuerpoDetalles");
    tbody.innerHTML = "";

    if (productosEnCombo.length === 0) {
        tbody.innerHTML = "<tr id='filaVacia'><td colspan='4' class='text-center py-2' "
                + "style='color:var(--color-cafe); font-size:0.85rem;'>Sin productos agregados</td></tr>";
        return;
    }

    for (var i = 0; i < productosEnCombo.length; i++) {
        var p = productosEnCombo[i];
        var tipo = p.tipoProducto === "A" ? "🍽️ Alimento" : "🥤 Bebida";
        var fila = "<tr>"
                + "<td>" + tipo + "</td>"
                + "<td>" + p.nombreProducto + "</td>"
                + "<td>$" + p.precio.toFixed(2) + "</td>"
                + "<td>"
                + "<button class='btn-zarape-cafe btn-sm' "
                + "onclick='quitarProducto(" + p.idProducto + ")'>Quitar</button>"
                + "</td>"
                + "</tr>";
        tbody.innerHTML = tbody.innerHTML + fila;
    }
}

function recalcularTotal() {
    var total = 0;
    for (var i = 0; i < productosEnCombo.length; i++) {
        total = total + productosEnCombo[i].precio;
    }
    document.getElementById("txtTotal").value = total.toFixed(2);
}

function guardarCombo() {
    var idCombo = document.getElementById("hdnIdCombo").value;
    var nombre = document.getElementById("txtNombre").value.trim();
    var total = parseFloat(document.getElementById("txtTotal").value);

    if (nombre === "") {
        Swal.fire({
            icon: "warning",
            title: "Campos requeridos",
            text: "Por favor ingresa el nombre del combo.",
            confirmButtonColor: "#C60000"
        });
        return;
    }

    if (productosEnCombo.length === 0) {
        Swal.fire({
            icon: "warning",
            title: "Sin productos",
            text: "Agrega al menos un producto al combo.",
            confirmButtonColor: "#C60000"
        });
        return;
    }

    var detalles = [];
    for (var i = 0; i < productosEnCombo.length; i++) {
        detalles.push({
            idProducto: productosEnCombo[i].idProducto,
            precio: productosEnCombo[i].precio
        });
    }

    var datos = {
        nombre: nombre,
        total: total,
        detalles: detalles
    };

    var url = "api/combo/agregar";

    if (idCombo !== "") {
        datos.idCombo = parseInt(idCombo);
        url = "api/combo/modificar";
    }

    fetch(url, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(datos)
    })
            .then(function (response) {
                return response.json();
            })
            .then(function (data) {
                if (data.ok) {
                    Swal.fire({
                        icon: "success",
                        title: "Listo",
                        text: data.mensaje,
                        confirmButtonColor: "#C60000",
                        timer: 1800,
                        showConfirmButton: false
                    });
                    modalCombo.hide();
                    cargarCombos();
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

function eliminarCombo(id) {
    Swal.fire({
        title: "Eliminar Combo",
        text: "Si el combo tiene tickets registrados no podra eliminarse. Deseas continuar?",
        icon: "warning",
        showCancelButton: true,
        confirmButtonColor: "#C60000",
        cancelButtonColor: "#805A3B",
        confirmButtonText: "Si, continuar",
        cancelButtonText: "Cancelar"
    }).then(function (result) {
        if (result.isConfirmed) {
            fetch("api/combo/eliminar?id=" + id)
                    .then(function (response) {
                        return response.json();
                    })
                    .then(function (data) {
                        Swal.fire({
                            icon: data.ok ? "success" : "error",
                            title: data.ok ? "Listo" : "No se puede eliminar",
                            text: data.mensaje,
                            confirmButtonColor: "#C60000",
                            timer: data.ok ? 1800 : undefined,
                            showConfirmButton: !data.ok
                        });
                        if (data.ok) {
                            cargarCombos();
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
    });
}

function imprimirTabla() {
    window.print();
}