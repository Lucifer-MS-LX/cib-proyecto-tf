# BiblioSystem — Sistema de Gestión Bibliotecaria

Proyecto Final de **Lenguaje de Programación I** (IES Cibertec — 3.er ciclo), orientado a la gestión bibliotecaria de un instituto de educación superior bajo metodología **RUP**.

## Stack tecnológico

- **Lenguaje / JDK:** Java 21 LTS (`--release 21`, sin funcionalidades preview)
- **Servidor:** Apache Tomcat 10.1 (Jakarta EE 10 / Servlet 6.0)
- **Base de datos:** MySQL 8.0 + JDBC puro (`WEB-INF/lib/mysql-connector-j-9.7.0.jar`)
- **Frontend:** HTML5, Bootstrap 5.3.2 (local en `assets/vendor/`), Bootstrap Icons 1.11.3 (local), CSS (`@media print` para reportes) y JavaScript vanilla (`fetch` / AJAX)
- **Arquitectura:** MVC (Model 2), DAO, Abstract Factory (`DAOFactory` / `MySQLDAOFactory`), Filters (`EncodingFilter`, `AuthFilter`), Listeners (`AppContextListener`, `SesionListener`) y Custom Tags (`SimpleTagSupport` + `WEB-INF/etiquetas.tld`)

## Alcance técnico completo

- Autenticación y cierre de sesión por `POST` con **PBKDF2WithHmacSHA256** (600,000 iteraciones y salt individual).
- Gestión de `HttpSession`, rotación de ID de sesión, protección **CSRF**, escape **XSS**, bloqueo HTTP `404` de archivos sensibles (`/src/`, `database.sql`, `.git`, `.properties`) y autorización por ruta/acción en servidor para **ADMINISTRADOR** y **BIBLIOTECARIO**.
- **Dashboard real** desde MySQL 8 + monitoreo en vivo de **sesiones HTTP activas** vs. **usuarios autenticados** (solo Administrador, vía Listeners) y Custom Tags (`estadoBadge`, `resumenLibros`).
- **3 mantenimientos CRUD completos** (parámetro `type`, `PreparedStatement`, `try-with-resources`, validaciones cliente + servidor y patrón PRG):
  1. **Categorías** (`/CategoriaServlet`, exclusivo Administrador).
  2. **Libros** (`/LibroServlet`, Administrador completo; Bibliotecario consulta, registra y edita sin activar/inactivar).
  3. **Lectores** (`/LectorServlet`, Administrador y Bibliotecario).
- **Caso de uso transaccional maestro-detalle completo + AJAX** (`/PrestamoServlet`, Administrador y Bibliotecario):
  - Registro atómico de préstamos (`1` a `3` títulos distintos, `1` ejemplar por título) con `setAutoCommit(false)`, bloqueos `SELECT ... FOR UPDATE` ordenados (`id_libro ASC`), `RETURN_GENERATED_KEYS`, `commit`/`rollback` y comprobante PRG.
  - Registro atómico de **devoluciones parciales y completas** (`type=devoluciones` / `returnItems`) reponiendo `stock_disponible` sin exceder `stock_total` y derivando estado `PARCIAL` o `DEVUELTO`.
  - Búsqueda dinámica **AJAX** (`fetch` + JSON seguro, `AbortController`, DOM sin `innerHTML`) de lectores elegibles y libros disponibles.
- **2 casos de uso de consulta independientes** (`/ConsultaServlet`, Administrador y Bibliotecario, solo lectura):
  1. **Catálogo y disponibilidad** (`type=catalogo`: título, autor, ISBN, categoría y disponibilidad).
  2. **Historial de préstamos** (`type=prestamos`: código, lector, rango de fechas y estado diferenciando estados persistidos vs. `VENCIDO` calculado).
- **2 casos de uso de reporte consolidados** (`/ReporteServlet`, exclusivo Administrador, con `@media print` y exportación CSV segura para Excel):
  1. **Préstamos por período** (`type=periodo` / `periodoCsv`).
  2. **Libros más prestados** (`type=libros` / `librosCsv`).

## Estructura del proyecto (portable IntelliJ IDEA ↔ Eclipse)

```text
cib-proyecto-tf/
├── index.jsp                          # Redirección de entrada a LoginServlet/DashboardServlet
├── database.sql                       # Esquema MySQL 8 (8 tablas) + semillas PBKDF2 (idempotente)
├── assets/
│   ├── css/                           # app.css (con @media print), login.css
│   ├── js/                            # app.js, http.js, prestamos-ajax.js
│   └── vendor/                        # Bootstrap 5.3.2 y Bootstrap Icons 1.11.3 locales (sin CDN)
├── docs/                              # Artefactos RUP y documentación académica
├── src/                               # Código fuente Java (separado de WEB-INF/classes)
│   ├── db.properties.example          # Plantilla versionada sin credenciales reales
│   ├── database/                      # MysqlConexion, TestConexion
│   ├── entidades/                     # JavaBeans y DTOs (DashboardKpiDTO, Reporte*DTO)
│   ├── interfaces/                    # Contratos DAO (Login, Dashboard, Categoria, Libro, Lector, Prestamo, Consulta, Reporte)
│   ├── modelos/                       # Implementaciones JDBC puras
│   ├── dao/                           # DAOFactory, MySQLDAOFactory (solo MySQL)
│   ├── servlet/                       # Controladores HttpServlet (Login, Dashboard, Categoria, Libro, Lector, Prestamo, Consulta, Reporte)
│   ├── filtros/                       # EncodingFilter, AuthFilter
│   ├── listeners/                     # AppContextListener, SesionListener
│   ├── etiquetas/                     # EstadoBadgeTag, ResumenLibrosTag
│   └── util/                          # PasswordUtil, CsrfUtil, HtmlUtil, JsonUtil, CsvUtil, ValidadorUtil, FlashUtil, NegocioException
└── WEB-INF/
    ├── web.xml                        # Descriptor Jakarta EE 6.0
    ├── etiquetas.tld                  # Descriptor Custom Tags Jakarta 3.1
    ├── views/                         # Vistas JSP protegidas y snippets/
    ├── lib/                           # mysql-connector-j-9.7.0.jar
    └── classes/                       # Única carpeta de salida compilada .class (ignorada por Git)
```

---

## Instalación desde una clonación limpia

### 1. Prerrequisitos
- **JDK 21 LTS** (sin preview; no usar JDK 25 para compilar).
- **Apache Tomcat 10.1.x** (Jakarta EE 10).
- **MySQL Server 8.0** (en ejecución en el puerto `3306`).

### 2. Base de datos MySQL 8
1. Ejecutar `database.sql` en MySQL Workbench o por consola:
   ```powershell
   mysql -u root -p < database.sql
   ```
   El script es idempotente (`CREATE DATABASE IF NOT EXISTS bd_bibliosystem`) y no elimina bases de datos existentes.
2. Si utilizas un usuario MySQL dedicado (recomendado en lugar de `root`), otórgale permisos `SELECT, INSERT, UPDATE, DELETE` sobre `bd_bibliosystem.*`.

### 3. Configurar credenciales locales (ignorado por Git)
1. Copiar `src/db.properties.example` como `src/db.properties`.
2. Editar `src/db.properties` con tu `db.user` y `db.password` locales.
3. Si compilas por consola, copiar también `src/db.properties` a `WEB-INF/classes/db.properties` (en IntelliJ/Eclipse, al compilar desde `src/` hacia `WEB-INF/classes/`, el IDE lo copia automáticamente).
4. **Nunca** subir `db.properties` ni contraseñas reales al repositorio (ya están protegidos en `.gitignore`).

### 4. Ejecutar en IntelliJ IDEA + Smart Tomcat 10.1
1. Abrir la carpeta raíz `cib-proyecto-tf` como proyecto en IntelliJ IDEA.
2. **File → Project Structure → Project:**
   - **SDK:** Java 21 LTS.
   - **Language level:** `21` (sin *Preview*).
3. **File → Project Structure → Modules:**
   - **Sources:** marcar `src` como **Sources Root**.
   - **Paths:** elegir **Use module compile output path** apuntando a `<RUTA_PROYECTO>/WEB-INF/classes` (evita duplicidad entre `out/` y `WEB-INF/classes`).
   - **Dependencies:**
     - `WEB-INF/lib/mysql-connector-j-9.7.0.jar` con alcance **`Compile`**.
     - Desde `<TOMCAT_10_1>/lib/`, agregar `servlet-api.jar`, `jsp-api.jar` y `el-api.jar` con alcance **`Provided`**.
4. **Run → Edit Configurations → + → Smart Tomcat:**
   - **Tomcat Server:** carpeta de Apache Tomcat 10.1.
   - **Deployment Directory:** raíz del repositorio (`cib-proyecto-tf`).
   - **Context Path:** `/bibliosystem`.
   - **Server Port:** `8080`.
5. Iniciar Smart Tomcat y abrir `http://localhost:8080/bibliosystem/`.

### 5. Ejecutar en Eclipse IDE (Dynamic Web Project + Tomcat 10.1)
1. Crear o importar el proyecto como *Dynamic Web Project* apuntando a Java 21 y **Target Runtime: Apache Tomcat v10.1**.
2. Configurar **Java Build Path**:
   - **Source:** `src`
   - **Default output folder:** `WEB-INF/classes`
   - **Libraries:** `WEB-INF/lib/mysql-connector-j-9.7.0.jar` y el runtime de Tomcat 10.1.
3. En **Deployment Assembly**, verificar que la raíz del proyecto publique hacia `/` y `src` hacia `/WEB-INF/classes`.
4. Publicar el proyecto en el servidor Tomcat 10.1 de Eclipse y abrir `http://localhost:8080/bibliosystem/`.

### 6. Compilación y prueba de conexión por consola (Windows PowerShell)
```powershell
$tomcatHome = "<RUTA_APACHE_TOMCAT_10_1>"
$cp = "WEB-INF\classes;WEB-INF\lib\*;$tomcatHome\lib\*"
$sources = Get-ChildItem -Recurse -Path "src" -Filter "*.java" | ForEach-Object { $_.FullName }
javac --release 21 -encoding UTF-8 -cp $cp -d "WEB-INF\classes" $sources
Copy-Item -Force "src\db.properties" "WEB-INF\classes\db.properties"
java -cp "WEB-INF\classes;WEB-INF\lib\*" database.TestConexion
```

## Cuentas de demostración (semillas en `database.sql`)

Las contraseñas están almacenadas únicamente como hashes PBKDF2 en `database.sql`. Consultar con el coordinador del equipo las claves locales de demostración para:
- `admin@bibliosystem.edu.pe` (`ADMINISTRADOR`)
- `biblio1@bibliosystem.edu.pe` (`BIBLIOTECARIO`)
- `biblio2@bibliosystem.edu.pe` (`BIBLIOTECARIO`)
