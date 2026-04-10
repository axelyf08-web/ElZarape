/*
 *  Archivo:    login.js
 *  Proyecto:   El Zarape
 *  Autor:      Axel Oliva
 *  Descripcion: Logica del login (RF01)
 */

document.getElementById("txtContrasenia").addEventListener("keydown", function (e) {
    if (e.key === "Enter") {
        iniciarSesion();
    }
});

function iniciarSesion() {
    var nombre = document.getElementById("txtNombre").value.trim();
    var contrasenia = document.getElementById("txtContrasenia").value.trim();

    if (nombre === "" || contrasenia === "") {
        Swal.fire({
            icon: "warning",
            title: "Campos requeridos",
            text: "Por favor ingresa tu usuario y contrasenia.",
            confirmButtonColor: "#C60000"
        });
        return;
    }

    fetch("api/usuario/login?nombre=" + encodeURIComponent(nombre) + "&contrasenia=" + encodeURIComponent(contrasenia))
            .then(function (response) {
                return response.json();
            })
            .then(function (data) {
                if (data.ok) {
                    sessionStorage.setItem("idUsuario", data.idUsuario);
                    sessionStorage.setItem("nombreUsuario", data.nombre);
                    window.location.href = "menu.html";
                } else {
                    Swal.fire({
                        icon: "error",
                        title: "Acceso denegado",
                        text: "Usuario o Contrasenia incorrectos.",
                        confirmButtonColor: "#C60000"
                    });
                }
            })
            .catch(function (error) {
                Swal.fire({
                    icon: "error",
                    title: "Error de conexion",
                    text: "No se pudo contactar al servidor: " + error,
                    confirmButtonColor: "#C60000"
                });
            });
}