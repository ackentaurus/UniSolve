# UniSolve — Sistema Web de Reporte y Gestión de Incidencias Universitarias

**UniSolve** es una aplicación web full stack orientada a la comunidad universitaria (estudiantes, docentes, personal administrativo y áreas técnicas) para el **reporte, asignación, seguimiento, resolución y cierre de incidencias** dentro del campus.

El sistema cuenta con una arquitectura desacoplada compuesta por un **Backend REST API** en Spring Boot y una **Single Page Application (SPA)** en Vue 3, conectados a una base de datos relacional en MySQL.

---

## Características principales

* **Autenticación y Seguridad:**
  * Inicio de sesión y registro con **JSON Web Tokens (JWT)** sin estado (*stateless*).
  * Contraseñas encriptadas con **BCrypt** (`BCryptPasswordEncoder`).
  * Las cuentas creadas desde el registro público (`ESTUDIANTE` / `DOCENTE`) nacen **deshabilitadas por defecto** (`activo = false`) hasta ser aprobadas por un administrador.
* **Control de acceso por roles:**
  * **Estudiante:** registra incidencias, consulta únicamente las suyas, edita o cancela mientras estén *Pendientes*, comenta y confirma el cierre o reapertura cuando están *Resueltas*.
  * **Docente / Personal:** mismas capacidades que el estudiante, más visibilidad y comentarios sobre incidencias reportadas por estudiantes.
  * **Área responsable:** visualiza sus reportes e incidencias asignadas a su área, actualiza el estado (*En proceso* / *Resuelta*) y registra la solución técnica.
  * **Administrador (`ADMIN`):** acceso total, asigna área y prioridad, gestiona estados, comenta, cierra o reabre incidencias y administra usuarios del sistema.
* **Ciclo de vida y trazabilidad:**
  * Flujo de estados: `Pendiente` → `En proceso` → `Resuelta` → `Cerrada` (con soporte de reapertura a `En proceso`).
  * Línea de tiempo unificada (`seguimiento`) con registro automático de eventos del sistema y comentarios de usuarios.
  * Control de solución técnica vigente por incidencia (`solucion`).
* **Evidencias fotográficas:**
  * Carga opcional de imágenes (`jpg`, `jpeg`, `png`, `webp`) mediante `multipart/form-data`, almacenadas en `uploads/incidencias/` y servidas estáticamente en `/uploads/**`.
* **Panel de consulta:**
  * Tarjetas de resumen por estado y filtros reactivos por texto, estado, prioridad y categoría.

---

## Tecnologías utilizadas

### Backend (`unisolve-api`)
* **Java 21**
* **Spring Boot 4.2.0**
* **Spring Web MVC** (`@RestController`)
* **Spring Data JPA / Hibernate**
* **Spring Security** + **JJWT 0.12.6** (JWT + BCrypt)
* **Bean Validation** (`jakarta.validation`)
* **MySQL Connector/J**
* **Maven** (Wrapper incluido)

### Frontend (`unisolve-web`)
* **Vue 3** (Composition API con `<script setup>`)
* **Vite**
* **Vue Router** (rutas protegidas y guards por rol)
* **Pinia** (estado global de autenticación)
* **Axios** (instancia con interceptores para token JWT y manejo de `401`)
* **Bootstrap 5.3** + **Bootstrap Icons** + estilos visuales **Spark Admin**

### Base de datos
* **MySQL 8.0+** (`InnoDB`, `utf8mb4_unicode_ci`)

---

## Estructura del proyecto

```text
UniSolve/
├── README.md
│
├── unisolve-api/                              # Backend (Spring Boot)
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   ├── uploads/                               # Almacenamiento local de fotografías
│   └── src/main/
│       ├── java/com/unisolve/
│       │   ├── UnisolveApiApplication.java
│       │   ├── config/                        # Seguridad, JWT, CORS, archivos estáticos y seed
│       │   │   ├── AuthenticatedUser.java
│       │   │   ├── CorsConfig.java
│       │   │   ├── DataInitializer.java
│       │   │   ├── JwtAuthenticationFilter.java
│       │   │   ├── JwtService.java
│       │   │   ├── SecurityConfig.java
│       │   │   └── WebConfig.java
│       │   ├── controller/                    # Endpoints REST
│       │   │   ├── AuthController.java
│       │   │   ├── CatalogoController.java
│       │   │   ├── IncidenciaController.java
│       │   │   └── UsuarioController.java
│       │   ├── dto/                           # Java records (Request / Response)
│       │   ├── entity/                        # Entidades JPA y enums (Prioridad, TipoEvento)
│       │   ├── exception/                     # ApiException y GlobalExceptionHandler
│       │   ├── repository/                    # Interfaces JpaRepository
│       │   └── service/                       # Lógica de negocio y FileStorageService
│       └── resources/
│           └── application.properties
│
└── unisolve-web/                              # Frontend (Vue 3 + Vite)
    ├── index.html
    ├── package.json
    ├── vite.config.js
    ├── public/
    │   └── favicon.ico
    └── src/
        ├── main.js
        ├── App.vue
        ├── assets/css/                        # Estilos Spark y hojas por vista
        ├── components/                        # BadgeEstado, BadgePrioridad, PasosProgreso
        ├── layouts/                           # MainLayout (sidebar + navbar + footer)
        ├── router/                            # Definición de rutas y guards
        ├── services/                          # api.js, authService, catalogoService, incidenciaService, usuarioService
        ├── stores/                            # Store de Pinia (auth.js)
        └── views/                             # Login, Registro, Incidencias, Nueva, Editar, Detalle, Usuarios
```

---

## Requisitos previos

* **JDK 21**
* **Node.js 18+** y **npm**
* **MySQL 8.0+** (por ejemplo, mediante XAMPP)

---

## Instalación y ejecución local

### 1. Base de datos (MySQL)
1. Inicia el servicio de MySQL.
2. Crea la base de datos `unisolve` e importa el script SQL del esquema y catálogos iniciales (`rol`, `area`, `estado`, `categoria`).

### 2. Backend (`unisolve-api`)
1. Verifica la conexión en `unisolve-api/src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/unisolve?serverTimezone=America/Lima
   spring.datasource.username=root
   spring.datasource.password=
   server.port=8080
   ```
2. Ejecuta el servidor desde la carpeta `unisolve-api`:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   El backend quedará disponible en `http://localhost:8080`.

### 3. Frontend (`unisolve-web`)
1. Instala las dependencias dentro de `unisolve-web`:
   ```powershell
   npm install
   ```
2. Inicia el servidor de desarrollo de Vite:
   ```powershell
   npm run dev
   ```
   La aplicación estará disponible en `http://localhost:5173`.

---

## Usuarios iniciales de prueba

Al iniciar `unisolve-api` por primera vez (si la tabla `usuario` está vacía), `DataInitializer` crea automáticamente las siguientes cuentas con contraseña **`1234`** encriptada en BCrypt:

| Usuario | Rol | Área | Contraseña |
| :--- | :--- | :--- | :--- |
| `admin` | Administrador (`ADMIN`) | — | `1234` |
| `estudiante` | Estudiante (`ESTUDIANTE`) | — | `1234` |
| `docente` | Docente/Personal (`DOCENTE`) | — | `1234` |
| `area` | Área responsable (`AREA`) | Mantenimiento | `1234` |

---

## Endpoints principales de la API

* **Autenticación (`/api/auth`)**
  * `POST /api/auth/login` — Inicia sesión y devuelve el token JWT.
  * `POST /api/auth/register` — Registra una cuenta (`ESTUDIANTE` / `DOCENTE`) en estado inactivo hasta su aprobación.
  * `GET /api/auth/me` — Devuelve el perfil del usuario autenticado.
* **Catálogos (`/api/catalogos`)**
  * `GET /api/catalogos/roles` · `/areas` · `/estados` · `/categorias`
* **Incidencias (`/api/incidencias`)**
  * `GET /api/incidencias` — Lista incidencias filtradas por rol y parámetros (`estado`, `prioridad`, `idCategoria`, `q`).
  * `POST /api/incidencias` — Registra incidencia con fotografía opcional (`multipart/form-data`).
  * `GET /api/incidencias/{id}` — Detalle completo, solución vigente y línea de tiempo.
  * `PUT /api/incidencias/{id}` · `DELETE /api/incidencias/{id}` — Edita o cancela incidencias.
  * `PATCH /api/incidencias/{id}/asignar` — Asigna área y prioridad (`ADMIN`).
  * `PATCH /api/incidencias/{id}/estado` — Actualiza estado y registra solución técnica.
  * `PATCH /api/incidencias/{id}/cerrar` · `/reabrir` — Cierra o reabre incidencias resueltas.
  * `POST /api/incidencias/{id}/comentarios` — Agrega un comentario al seguimiento.
* **Usuarios (`/api/usuarios`)** *(solo `ADMIN`)*
  * `GET /api/usuarios` · `GET /api/usuarios/{id}` · `POST /api/usuarios` · `PUT /api/usuarios/{id}` · `PATCH /api/usuarios/{id}/estado`

---

## Compilación para producción

* **Backend:** `.\mvnw.cmd clean package` (en `unisolve-api`)
* **Frontend:** `npm run build` (en `unisolve-web`)
