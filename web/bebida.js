/*
 *  Archivo:    bebida.js
 *  Proyecto:   El Zarape
 *  Autor:      Axel Oliva
 *  Descripcion: CRUD de bebidas (RF05 / RDF0501-RDF0504)
 *               Exporta init() para ser usado desde main.js como modulo SPA.
 */

var modalBebida = null;
var fotoBase64 = "";

export function init() {
    modalBebida = new bootstrap.Modal(document.getElementById("modalBebida"));
    cargarBebidas();

    window.cargarBebidas     = cargarBebidas;
    window.abrirModalAgregar = abrirModalAgregar;
    window.abrirModalEditar  = abrirModalEditar;
    window.previsualizarFoto = previsualizarFoto;
    window.guardarBebida     = guardarBebida;
    window.eliminarBebida    = eliminarBebida;
    window.imprimirTabla     = imprimirTabla;
}

function cargarCategorias() {
    fetch("api/categoria/listar?tipo=B")
        .then(function(response) { return response.json(); })
        .then(function(data) { mostrarCategorias(data); })
        .catch(function(error) { console.log("Error cargando categorias: " + error); });
}

function mostrarCategorias(lista) {
    var select = document.getElementById("selCategoria");
    select.innerHTML = "<option value=''>-- Selecciona --</option>";
    for (var i = 0; i < lista.length; i++) {
        select.innerHTML = select.innerHTML + "<option value='" + lista[i].idCategoria + "'>" + lista[i].descripcion + "</option>";
    }
}

function cargarBebidas() {
    var filtro = document.getElementById("txtFiltro").value.trim();
    fetch("api/bebida/listar?filtro=" + encodeURIComponent(filtro))
        .then(function(response) { return response.json(); })
        .then(function(data) { mostrarBebidas(data); })
        .catch(function(error) {
            Swal.fire({ icon: "error", title: "Error", text: "No se pudo cargar la lista: " + error, confirmButtonColor: "#C60000" });
        });
}

function mostrarBebidas(lista) {
    var tbody = document.getElementById("cuerpoTabla");
    tbody.innerHTML = "";

    if (lista.length === 0) {
        tbody.innerHTML = "<tr><td colspan='8' class='text-center py-4' style='color:var(--color-cafe);'>Sin registros</td></tr>";
        return;
    }

    for (var i = 0; i < lista.length; i++) {
        var b = lista[i];

        var fotoHtml = "<span style='color:#ccc;'>Sin foto</span>";
        if (b.foto && b.foto !== "" && b.foto !== "null") {
            fotoHtml = "<img src='" + b.foto + "' class='foto-tabla' alt='foto'>";
        }

        var estatus = b.activo === 1
            ? "<span class='badge-activo'>Activo</span>"
            : "<span class='badge-inactivo'>Inactivo</span>";

        var fila = "<tr>"
            + "<td>" + b.idBebida + "</td>"
            + "<td>" + fotoHtml + "</td>"
            + "<td>" + b.nombre + "</td>"
            + "<td>" + (b.descripcion || "-") + "</td>"
            + "<td>$" + b.precio.toFixed(2) + "</td>"
            + "<td>" + (b.nombreCategoria || "-") + "</td>"
            + "<td>" + estatus + "</td>"
            + "<td>"
            +   "<button class='btn-zarape-secondary btn-sm me-1' onclick='abrirModalEditar(" + JSON.stringify(b) + ")'>Editar</button>"
            +   "<button class='btn-zarape-cafe btn-sm' onclick='eliminarBebida(" + b.idProducto + ")'>Eliminar</button>"
            + "</td>"
            + "</tr>";

        tbody.innerHTML = tbody.innerHTML + fila;
    }
}

function abrirModalAgregar() {
    document.getElementById("tituloModal").textContent = "Nueva Bebida";
    document.getElementById("hdnIdBebida").value = "";
    document.getElementById("hdnIdProducto").value = "";
    document.getElementById("txtNombre").value = "";
    document.getElementById("txtPrecio").value = "";
    document.getElementById("txtDescripcion").value = "";
    document.getElementById("fileFoto").value = "";
    document.getElementById("imgPreview").src = "";
    document.getElementById("imgPreview").classList.remove("visible");
    fotoBase64 = "";
    cargarCategorias();
    modalBebida.show();
}

function abrirModalEditar(b) {
    document.getElementById("tituloModal").textContent = "Editar Bebida";
    document.getElementById("hdnIdBebida").value = b.idBebida;
    document.getElementById("hdnIdProducto").value = b.idProducto;
    document.getElementById("txtNombre").value = b.nombre;
    document.getElementById("txtPrecio").value = b.precio;
    document.getElementById("txtDescripcion").value = b.descripcion || "";
    document.getElementById("fileFoto").value = "";

    if (b.foto && b.foto !== "" && b.foto !== "null") {
        document.getElementById("imgPreview").src = b.foto;
        document.getElementById("imgPreview").classList.add("visible");
        fotoBase64 = b.foto;
    } else {
        document.getElementById("imgPreview").src = "";
        document.getElementById("imgPreview").classList.remove("visible");
        fotoBase64 = "";
    }

    cargarCategorias();
    setTimeout(function() { document.getElementById("selCategoria").value = b.idCategoria; }, 400);
    modalBebida.show();
}

function previsualizarFoto() {
    var archivo = document.getElementById("fileFoto").files[0];
    if (!archivo) { return; }
    var reader = new FileReader();
    reader.onload = function(e) {
        fotoBase64 = e.target.result;
        document.getElementById("imgPreview").src = fotoBase64;
        document.getElementById("imgPreview").classList.add("visible");
    };
    reader.readAsDataURL(archivo);
}

function guardarBebida() {
    var idBebida    = document.getElementById("hdnIdBebida").value;
    var idProducto  = document.getElementById("hdnIdProducto").value;
    var nombre      = document.getElementById("txtNombre").value.trim();
    var precio      = document.getElementById("txtPrecio").value.trim();
    var descripcion = document.getElementById("txtDescripcion").value.trim();
    var idCategoria = document.getElementById("selCategoria").value;

    if (nombre === "" || precio === "" || descripcion === "" || idCategoria === "") {
        Swal.fire({ icon: "warning", title: "Campos requeridos", text: "Por favor completa todos los campos obligatorios (*).", confirmButtonColor: "#C60000" });
        return;
    }

    var datos = { nombre: nombre, descripcion: descripcion, foto: fotoBase64, precio: parseFloat(precio), idCategoria: parseInt(idCategoria) };
    var url = "api/bebida/agregar";
    if (idBebida !== "") { datos.idBebida = parseInt(idBebida); datos.idProducto = parseInt(idProducto); url = "api/bebida/modificar"; }

    fetch(url, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(datos) })
        .then(function(response) { return response.json(); })
        .then(function(data) {
            if (data.ok) {
                Swal.fire({ icon: "success", title: "Listo", text: data.mensaje, confirmButtonColor: "#C60000", timer: 1800, showConfirmButton: false });
                modalBebida.hide();
                cargarBebidas();
            } else {
                Swal.fire({ icon: "error", title: "Error", text: data.mensaje, confirmButtonColor: "#C60000" });
            }
        })
        .catch(function(error) {
            Swal.fire({ icon: "error", title: "Error de conexion", text: "" + error, confirmButtonColor: "#C60000" });
        });
}

function eliminarBebida(idProducto) {
    Swal.fire({
        title: "Eliminar Bebida", text: "Si tiene registros relacionados solo se desactivara. Deseas continuar?",
        icon: "warning", showCancelButton: true, confirmButtonColor: "#C60000", cancelButtonColor: "#805A3B",
        confirmButtonText: "Si, continuar", cancelButtonText: "Cancelar"
    }).then(function(result) {
        if (result.isConfirmed) {
            fetch("api/bebida/eliminar?id=" + idProducto)
                .then(function(response) { return response.json(); })
                .then(function(data) {
                    Swal.fire({ icon: data.ok ? "success" : "error", title: data.ok ? "Listo" : "Error",
                        text: data.mensaje, confirmButtonColor: "#C60000", timer: 1800, showConfirmButton: false });
                    if (data.ok) { cargarBebidas(); }
                })
                .catch(function(error) {
                    Swal.fire({ icon: "error", title: "Error", text: "" + error, confirmButtonColor: "#C60000" });
                });
        }
    });
}

function imprimirTabla() { window.print(); }