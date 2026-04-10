/*
 *  Archivo:    sucursal.js
 *  Proyecto:   El Zarape
 *  Autor:      Axel Oliva
 *  Descripcion: CRUD de sucursales (RF02 / RDF0201-RDF0204)
 *               Exporta init() para ser usado desde main.js como modulo SPA.
 */

var modalSucursal = null;
var fotoBase64 = "";

export function init() {
    modalSucursal = new bootstrap.Modal(document.getElementById("modalSucursal"));
    cargarSucursales();

    window.cargarSucursales  = cargarSucursales;
    window.abrirModalAgregar = abrirModalAgregar;
    window.abrirModalEditar  = abrirModalEditar;
    window.previsualizarFoto = previsualizarFoto;
    window.guardarSucursal   = guardarSucursal;
    window.eliminarSucursal  = eliminarSucursal;
    window.imprimirTabla     = imprimirTabla;
}

function cargarSucursales() {
    var filtro = document.getElementById("txtFiltro").value.trim();
    fetch("api/sucursal/listar?filtro=" + encodeURIComponent(filtro))
        .then(function(response) { return response.json(); })
        .then(function(data) { mostrarSucursales(data); })
        .catch(function(error) {
            Swal.fire({ icon: "error", title: "Error", text: "No se pudo cargar la lista: " + error, confirmButtonColor: "#C60000" });
        });
}

function mostrarSucursales(lista) {
    var tbody = document.getElementById("cuerpoTabla");
    tbody.innerHTML = "";

    if (lista.length === 0) {
        tbody.innerHTML = "<tr><td colspan='8' class='text-center py-4' style='color:var(--color-cafe);'>Sin registros</td></tr>";
        return;
    }

    for (var i = 0; i < lista.length; i++) {
        var s = lista[i];

        var fotoHtml = "<span style='color:#ccc;'>Sin foto</span>";
        if (s.foto && s.foto !== "" && s.foto !== "null") {
            fotoHtml = "<img src='" + s.foto + "' class='foto-tabla' alt='foto'>";
        }

        var estatus = s.activo === 1
            ? "<span class='badge-activo'>Activo</span>"
            : "<span class='badge-inactivo'>Inactivo</span>";

        var direccion = s.calle + " " + s.numCalle + ", " + s.colonia;

        var fila = "<tr>"
            + "<td>" + s.idSucursal + "</td>"
            + "<td>" + fotoHtml + "</td>"
            + "<td>" + s.nombre + "</td>"
            + "<td>" + direccion + "</td>"
            + "<td>" + (s.urlWeb || "-") + "</td>"
            + "<td>" + (s.horarios || "-") + "</td>"
            + "<td>" + estatus + "</td>"
            + "<td>"
            +   "<button class='btn-zarape-secondary btn-sm me-1' onclick='abrirModalEditar(" + JSON.stringify(s) + ")'>Editar</button>"
            +   "<button class='btn-zarape-cafe btn-sm' onclick='eliminarSucursal(" + s.idSucursal + ")'>Eliminar</button>"
            + "</td>"
            + "</tr>";

        tbody.innerHTML = tbody.innerHTML + fila;
    }
}

function abrirModalAgregar() {
    document.getElementById("tituloModal").textContent = "Nueva Sucursal";
    document.getElementById("hdnIdSucursal").value = "";
    document.getElementById("txtNombre").value = "";
    document.getElementById("txtUrlWeb").value = "";
    document.getElementById("txtCalle").value = "";
    document.getElementById("txtNumCalle").value = "";
    document.getElementById("txtColonia").value = "";
    document.getElementById("txtLatitud").value = "";
    document.getElementById("txtLongitud").value = "";
    document.getElementById("txtIdCiudad").value = "";
    document.getElementById("txtHorarios").value = "";
    document.getElementById("fileFoto").value = "";
    document.getElementById("imgPreview").src = "";
    document.getElementById("imgPreview").classList.remove("visible");
    fotoBase64 = "";
    modalSucursal.show();
}

function abrirModalEditar(s) {
    document.getElementById("tituloModal").textContent = "Editar Sucursal";
    document.getElementById("hdnIdSucursal").value = s.idSucursal;
    document.getElementById("txtNombre").value = s.nombre;
    document.getElementById("txtUrlWeb").value = s.urlWeb || "";
    document.getElementById("txtCalle").value = s.calle;
    document.getElementById("txtNumCalle").value = s.numCalle;
    document.getElementById("txtColonia").value = s.colonia;
    document.getElementById("txtLatitud").value = s.latitud;
    document.getElementById("txtLongitud").value = s.longitud;
    document.getElementById("txtIdCiudad").value = s.idCiudad;
    document.getElementById("txtHorarios").value = s.horarios || "";
    document.getElementById("fileFoto").value = "";

    if (s.foto && s.foto !== "" && s.foto !== "null") {
        document.getElementById("imgPreview").src = s.foto;
        document.getElementById("imgPreview").classList.add("visible");
        fotoBase64 = s.foto;
    } else {
        document.getElementById("imgPreview").src = "";
        document.getElementById("imgPreview").classList.remove("visible");
        fotoBase64 = "";
    }
    modalSucursal.show();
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

function guardarSucursal() {
    var idSucursal = document.getElementById("hdnIdSucursal").value;
    var nombre     = document.getElementById("txtNombre").value.trim();
    var urlWeb     = document.getElementById("txtUrlWeb").value.trim();
    var calle      = document.getElementById("txtCalle").value.trim();
    var numCalle   = document.getElementById("txtNumCalle").value.trim();
    var colonia    = document.getElementById("txtColonia").value.trim();
    var latitud    = document.getElementById("txtLatitud").value.trim();
    var longitud   = document.getElementById("txtLongitud").value.trim();
    var idCiudad   = document.getElementById("txtIdCiudad").value.trim();
    var horarios   = document.getElementById("txtHorarios").value.trim();

    if (nombre === "" || calle === "" || numCalle === "" || colonia === ""
            || latitud === "" || longitud === "" || idCiudad === "") {
        Swal.fire({ icon: "warning", title: "Campos requeridos", text: "Por favor completa todos los campos obligatorios (*).", confirmButtonColor: "#C60000" });
        return;
    }

    var datos = { nombre: nombre, latitud: latitud, longitud: longitud, foto: fotoBase64,
        urlWeb: urlWeb, horarios: horarios, calle: calle, numCalle: numCalle,
        colonia: colonia, idCiudad: parseInt(idCiudad) };

    var url = "api/sucursal/agregar";
    if (idSucursal !== "") { datos.idSucursal = parseInt(idSucursal); url = "api/sucursal/modificar"; }

    fetch(url, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(datos) })
        .then(function(response) { return response.json(); })
        .then(function(data) {
            if (data.ok) {
                Swal.fire({ icon: "success", title: "Listo", text: data.mensaje, confirmButtonColor: "#C60000", timer: 1800, showConfirmButton: false });
                modalSucursal.hide();
                cargarSucursales();
            } else {
                Swal.fire({ icon: "error", title: "Error", text: data.mensaje, confirmButtonColor: "#C60000" });
            }
        })
        .catch(function(error) {
            Swal.fire({ icon: "error", title: "Error de conexion", text: "" + error, confirmButtonColor: "#C60000" });
        });
}

function eliminarSucursal(id) {
    Swal.fire({
        title: "Eliminar Sucursal", text: "Si tiene registros relacionados solo se desactivara. Deseas continuar?",
        icon: "warning", showCancelButton: true, confirmButtonColor: "#C60000", cancelButtonColor: "#805A3B",
        confirmButtonText: "Si, continuar", cancelButtonText: "Cancelar"
    }).then(function(result) {
        if (result.isConfirmed) {
            fetch("api/sucursal/eliminar?id=" + id)
                .then(function(response) { return response.json(); })
                .then(function(data) {
                    Swal.fire({ icon: data.ok ? "success" : "error", title: data.ok ? "Listo" : "Error",
                        text: data.mensaje, confirmButtonColor: "#C60000", timer: 1800, showConfirmButton: false });
                    if (data.ok) { cargarSucursales(); }
                })
                .catch(function(error) {
                    Swal.fire({ icon: "error", title: "Error", text: "" + error, confirmButtonColor: "#C60000" });
                });
        }
    });
}

function imprimirTabla() { window.print(); }