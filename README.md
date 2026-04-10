# 🌮 El Zarape - Sistema de Gestión de Restaurante

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![NetBeans IDE](https://img.shields.io/badge/NetBeansIDE-1B6AC6?style=for-the-badge&logo=apache-netbeans&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-00000F?style=for-the-badge&logo=mysql&logoColor=white)
![REST API](https://img.shields.io/badge/REST_API-005C84?style=for-the-badge&logo=codeigniter&logoColor=white)

Bienvenido al repositorio oficial de **El Zarape**, un sistema integral para la gestión de un restaurante de comida mexicana rápida. Este proyecto fue desarrollado como parte de la materia de **Desarrollo Web Orientado a Servicios**, implementando una arquitectura robusta de API RESTful.

---

## 🎯 Objetivo del Proyecto

El sistema está diseñado para administrar de manera eficiente las operaciones diarias de "El Zarape", separando claramente la capa de acceso a datos, la lógica de negocio y la exposición de servicios (REST). Esto permite que cualquier cliente (aplicación web, móvil o de escritorio) pueda consumir los servicios del restaurante de forma estandarizada.

---

## 🛠️ Tecnologías y Herramientas

* **Lenguaje:** Java
* **Entorno de Desarrollo (IDE):** Apache NetBeans
* **Base de Datos:** MySQL
* **Modelado de Datos:** MySQL Workbench
* **Arquitectura:** REST (Representational State Transfer)

---

## 🏗️ Arquitectura del Proyecto

El código está estructurado en tres capas principales para mantener un código limpio y escalable:

### 1. Modelos (Entidades)
Clases que representan la estructura de los datos y el mapeo con la base de datos MySQL.
* `Alimento.java`
* `Bebida.java`
* `Categoria.java`
* `Comando.java`
* `Combo.java`
* `Conexion.java` *(Clase encargada de la gestión con la BD MySQL)*
* `DetalleCombo.java`
* `DetalleTicket.java`
* `Producto.java`
* `Sucursal.java`
* `Ticket.java`
* `Usuario.java`

### 2. Controladores (Lógica de Negocio)
Clases encargadas de procesar la información, aplicar las reglas del negocio y comunicarse con la base de datos a través de `Conexion.java`.
* `AlimentoControlador.java`
* `BebidaControlador.java`
* `CategoriaControlador.java`
* `ComandoControlador.java`
* `ComboControlador.java`
* `SucursalControlador.java`
* `UsuarioControlador.java`

### 3. API REST (Servicios Web)
Puntos de enlace (Endpoints) que exponen las funcionalidades del sistema mediante peticiones HTTP (GET, POST, PUT, DELETE).
* `ApplicationConfig.java` *(Configuración principal de los servicios REST)*
* `AlimentoRest.java`
* `BebidaRest.java`
* `CategoriaRest.java`
* `ComandaRest.java`
* `ComboRest.java`
* `SucursalRest.java`
* `UsuarioRest.java`

---

## 🚀 Instalación y Configuración

Sigue estos pasos para desplegar el proyecto en tu entorno local:

1.  **Clonar el repositorio:**
    ```bash
    git clone (https://github.com/axelyf08-web/ElZarape)
    ```
2.  **Configurar la Base de Datos:**
    * Abre MySQL Workbench.
    * Importa el script SQL (si está disponible en el repositorio) para crear la estructura de la base de datos.
    * Verifica que las credenciales (usuario y contraseña) en el archivo `Conexion.java` coincidan con tu servidor local de MySQL.
3.  **Abrir en NetBeans:**
    * Abre Apache NetBeans.
    * Ve a `File > Open Project` y selecciona la carpeta clonada.
4.  **Configurar Servidor de Aplicaciones:**
    * Asegúrate de tener un servidor como **GlassFish** o **Apache Tomcat** configurado en NetBeans.
    * Haz clic derecho sobre el proyecto y selecciona `Run` (o `Deploy`).

---

## 📡 Endpoints Principales (Ejemplos)

Una vez que el proyecto esté corriendo, los servicios estarán disponibles bajo la ruta configurada en `ApplicationConfig.java` (por lo general `/api/` o `/rest/`). Por ejemplo:

* `GET /api/alimentos` - Obtiene la lista de alimentos.
* `POST /api/usuarios` - Registra un nuevo usuario en el sistema.
* `GET /api/sucursal/{id}` - Obtiene los detalles de una sucursal específica.

---

## 📜 Licencia

Este proyecto fue desarrollado con fines académicos. Siéntete libre de explorar, bifurcar y mejorar el código.

## 👥 Colaboradores.

- Axel Gabriel Oliva Martínez
- Andrea Joseline Resendiz Ortiz
- David Martinez Mariano
- Karen Paulina Juarez Munoz
- Jessica Valeria Rendon Martinez
