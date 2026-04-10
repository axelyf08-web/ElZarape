/*
 *  Archivo:    alimento.js
 *  Proyecto:   El Zarape
 *  Autor:      Axel Oliva
 *  Descripcion: CRUD de alimentos (RF04 / RDF0401-RDF0404)
 *               Exporta init() para ser usado desde main.js como modulo SPA.
 */

var modalAlimento = null;
var fotoBase64 = "";

export function init() {
    modalAlimento = new bootstrap.Modal(document.getElementById("modalAlimento"));
    cargarAlimentos();

    window.cargarAlimentos   = cargarAlimentos;
    window.abrirModalAgregar = abrirModalAgregar;
    window.abrirModalEditar  = abrirModalEditar;
    window.previsualizarFoto = previsualizarFoto;
    window.guardarAlimento   = guardarAlimento;
    window.eliminarAlimento  = eliminarAlimento;
    window.imprimirTabla     = imprimirTabla;
}

function cargarCategorias() {
    fetch("api/categoria/listar?tipo=A")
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

function cargarAlimentos() {
    var filtro = document.getElementById("txtFiltro").value.trim();
    fetch("api/alimento/listar?filtro=" + encodeURIComponent(filtro))
        .then(function(response) { return response.json(); })
        .then(function(data) { mostrarAlimentos(data); })
        .catch(function(error) {
            Swal.fire({ icon: "error", title: "Error", text: "No se pudo cargar la lista: " + error, confirmButtonColor: "#C60000" });
        });
}

function mostrarAlimentos(lista) {
    var tbody = document.getElementById("cuerpoTabla");
    tbody.innerHTML = "";

    if (lista.length === 0) {
        tbody.innerHTML = "<tr><td colspan='8' class='text-center py-4' style='color:var(--color-cafe);'>Sin registros</td></tr>";
        return;
    }

    for (var i = 0; i < lista.length; i++) {
        var a = lista[i];

        var fotoHtml = "<span style='color:#ccc;'>Sin foto</span>";
        if (a.foto && a.foto !== "" && a.foto !== "null") {
            fotoHtml = "<img src='" + a.foto + "' class='foto-tabla' alt='foto'>";
        }

        var estatus = a.activo === 1
            ? "<span class='badge-activo'>Activo</span>"
            : "<span class='badge-inactivo'>Inactivo</span>";

        var fila = "<tr>"
            + "<td>" + a.idAlimento + "</td>"
            + "<td>" + fotoHtml + "</td>"
            + "<td>" + a.nombre + "</td>"
            + "<td>" + (a.descripcion || "-") + "</td>"
            + "<td>$" + a.precio.toFixed(2) + "</td>"
            + "<td>" + (a.nombreCategoria || "-") + "</td>"
            + "<td>" + estatus + "</td>"
            + "<td>"
            +   "<button class='btn-zarape-secondary btn-sm me-1' onclick='abrirModalEditar(" + JSON.stringify(a) + ")'>Editar</button>"
            +   "<button class='btn-zarape-cafe btn-sm' onclick='eliminarAlimento(" + a.idProducto + ")'>Eliminar</button>"
            + "</td>"
            + "</tr>";

        tbody.innerHTML = tbody.innerHTML + fila;
    }
}

function abrirModalAgregar() {
    document.getElementById("tituloModal").textContent = "Nuevo Alimento";
    document.getElementById("hdnIdAlimento").value = "";
    document.getElementById("hdnIdProducto").value = "";
    document.getElementById("txtNombre").value = "";
    document.getElementById("txtPrecio").value = "";
    document.getElementById("txtDescripcion").value = "";
    document.getElementById("fileFoto").value = "";
    document.getElementById("imgPreview").src = "";
    document.getElementById("imgPreview").classList.remove("visible");
    fotoBase64 = "";
    cargarCategorias();
    modalAlimento.show();
}

function abrirModalEditar(a) {
    document.getElementById("tituloModal").textContent = "Editar Alimento";
    document.getElementById("hdnIdAlimento").value = a.idAlimento;
    document.getElementById("hdnIdProducto").value = a.idProducto;
    document.getElementById("txtNombre").value = a.nombre;
    document.getElementById("txtPrecio").value = a.precio;
    document.getElementById("txtDescripcion").value = a.descripcion || "";
    document.getElementById("fileFoto").value = "";

    if (a.foto && a.foto !== "" && a.foto !== "null") {
        document.getElementById("imgPreview").src = a.foto;
        document.getElementById("imgPreview").classList.add("visible");
        fotoBase64 = a.foto;
    } else {
        document.getElementById("imgPreview").src = "";
        document.getElementById("imgPreview").classList.remove("visible");
        fotoBase64 = "";
    }

    cargarCategorias();
    setTimeout(function() { document.getElementById("selCategoria").value = a.idCategoria; }, 400);
    modalAlimento.show();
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

function guardarAlimento() {
    var idAlimento  = document.getElementById("hdnIdAlimento").value;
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
    var url = "api/alimento/agregar";
    if (idAlimento !== "") { datos.idAlimento = parseInt(idAlimento); datos.idProducto = parseInt(idProducto); url = "api/alimento/modificar"; }

    fetch(url, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(datos) })
        .then(function(response) { return response.json(); })
        .then(function(data) {
            if (data.ok) {
                Swal.fire({ icon: "success", title: "Listo", text: data.mensaje, confirmButtonColor: "#C60000", timer: 1800, showConfirmButton: false });
                modalAlimento.hide();
                cargarAlimentos();
            } else {
                Swal.fire({ icon: "error", title: "Error", text: data.mensaje, confirmButtonColor: "#C60000" });
            }
        })
        .catch(function(error) {
            Swal.fire({ icon: "error", title: "Error de conexion", text: "" + error, confirmButtonColor: "#C60000" });
        });
}

function eliminarAlimento(idProducto) {
    Swal.fire({
        title: "Eliminar Alimento", text: "Si tiene registros relacionados solo se desactivara. Deseas continuar?",
        icon: "warning", showCancelButton: true, confirmButtonColor: "#C60000", cancelButtonColor: "#805A3B",
        confirmButtonText: "Si, continuar", cancelButtonText: "Cancelar"
    }).then(function(result) {
        if (result.isConfirmed) {
            fetch("api/alimento/eliminar?id=" + idProducto)
                .then(function(response) { return response.json(); })
                .then(function(data) {
                    Swal.fire({ icon: data.ok ? "success" : "error", title: data.ok ? "Listo" : "Error",
                        text: data.mensaje, confirmButtonColor: "#C60000", timer: 1800, showConfirmButton: false });
                    if (data.ok) { cargarAlimentos(); }
                })
                .catch(function(error) {
                    Swal.fire({ icon: "error", title: "Error", text: "" + error, confirmButtonColor: "#C60000" });
                });
        }
    });
}

function imprimirTabla() { window.print(); }