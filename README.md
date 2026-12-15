# Sistema de inventario de panadería y pastelería

Aplicación de escritorio para administrar el inventario de una panadería: registra, lista, busca, actualiza y elimina panes, pasteles y galletas. Resuelve el control manual de productos y stock en un solo catálogo. Está hecha con Java 17+, Maven, JavaFX/FXML, JDBC y Oracle Database Free.

## Funcionalidades

- CRUD de `Pan`, `Pastel` y `Galleta`, con ID generado por Oracle.
- La tabla muestra los tres tipos y sus detalles; seleccionar una fila carga el formulario.
- “Buscar en tabla” conserva la búsqueda anterior por ID. “Consultar detalle por ID” es independiente y presenta un `Alert` sin cambiar el contenido de la tabla.
- Confirmación antes de actualizar o eliminar.
- Validación tanto en los formularios como en setters del modelo.
- Nivel de stock calculado en Java: menor que 5 = **Crítico**, menor que 20 = **Bajo**, otro caso = **Normal**. No se guarda en Oracle.

## Modelo

`Producto` es la clase abstracta con ID, vegano, descripción, stock y precio. `Pan` añade integral y tipo (`Marraqueta`, `Hallulla`, `Molde`); `Pastel` añade relleno y sabor (`Chocolate`, `Vainilla`, `Frutilla`); `Galleta` añade tipo (`Avena`, `Chocolate`, `Mantequilla`), sin azúcar, unidades por paquete (1–100) y peso en gramos (>0 y ≤5000).

## Arquitectura y estructura

El flujo de persistencia es **FXML/View → Controller → Repository → DAO → ConexionDB → Oracle**. El camino de lectura vuelve del DAO al Controller.

| Ruta | Responsabilidad |
|---|---|
| `model/` | `Producto`, `Pan`, `Pastel`, `Galleta`; datos y reglas de modelo |
| `ejecutar-panaderia.bat` | Comprueba JDK y configuración local y ejecuta la aplicación en Windows |
| `controller/ProductoController.java` | Eventos JavaFX, validación de formulario, alertas y coordinación |
| `resources/.../producto-view.fxml` | Controles, formulario, acciones y `TableView` |
| `resources/.../producto-view.css` | Estilos de la vista |
| `repository/ProductoRepository*.java` | Contrato que usa el controller y delegación a DAO |
| `dao/ProductoDao*.java` | SQL con JDBC, parámetros, lectura y mapeo de filas |
| `database/ConexionDB.java` | Lee configuración local y abre conexión Oracle |
| `sql/crear_usuario.sql` | Usuario de aplicación en una instalación nueva |
| `sql/crear_tabla.sql` | Esquema inicial para Pan, Pastel y Galleta, con ejemplos |
| `sql/migracion_galleta.sql` | Amplía una tabla existente sin modificar filas |
| `docs/GUIA_ESTUDIO_PRESENTACION.md` | Explicación detallada y preparación oral |

El DAO usa `PreparedStatement`, `try-with-resources`, recuperación de ID con `getGeneratedKeys()` y traduce errores a `ProductoDaoException`. `categoria` discrimina la subclase en la tabla `PRODUCTOS`. Los booleanos se guardan como `NUMBER(1)` para compatibilidad con Oracle anteriores a 23c; el nivel de stock es solo una propiedad calculada de presentación.

## Requisitos

- JDK 17 o superior (JavaFX está configurado desde Maven).
- No hace falta instalar Maven si se usa el Maven Wrapper incluido (`mvnw.cmd`).
- Acceso a un esquema Oracle `PANADERIA`; Docker Desktop/Compose y puerto 1521 solo son necesarios si cada PC alojará su propia base local.
- IntelliJ IDEA es opcional. La primera compilación requiere conexión a Internet para descargar dependencias.

Oracle Free tiene límites de recursos (hasta 2 CPU, 2 GB para SGA/PGA y 12 GB de datos de usuario). Docker Desktop requiere virtualización habilitada y espacio suficiente para descargar la imagen. Si el computador institucional no permite usar Docker, puedes conectar la aplicación a una base Oracle compartida; consulta **Base Oracle compartida** más abajo. [Requisitos de Oracle Database Free](https://www.oracle.com/database/free/faq/)

## Pasar el proyecto a otro PC Windows

No copies únicamente `target/` ni una carpeta de clases compiladas. Clona el repositorio completo, porque el Wrapper, FXML, CSS, SQL y configuración Maven están versionados:

```powershell
git clone https://github.com/blurmemory/Programa_Panaderia.git
Set-Location .\Programa_Panaderia
```

Instala JDK 17 o superior y, si usarás Oracle en ese mismo PC, Docker Desktop con Docker Compose. El proyecto no incluye Java ni el motor Oracle: Maven descarga las dependencias Java al compilar y Docker descarga Oracle Free. Para la primera ejecución se necesita conexión a Internet.

Después configura `.env` en esa copia y prepara la base siguiendo **Instalación nueva de Oracle** o **Base existente: agregar Galleta**. Si usarás una base compartida, sigue la siguiente sección. Cuando Oracle y la tabla estén disponibles, inicia la aplicación con:

```powershell
.\ejecutar-panaderia.bat
```

El archivo `.bat` trabaja desde su propia carpeta, comprueba que exista JDK 17+ y crea `.env` desde `.env.example` si falta; abre el Bloc de notas para que completes la clave. No crea ni modifica tablas. En equipos sin políticas que permitan ejecutar `.bat`, puedes usar los comandos Maven de la sección **Compilar y ejecutar en Windows**.

## Base Oracle compartida

Si Oracle corre en otro computador o servidor, no uses `localhost`: esa dirección apunta al computador donde se ejecuta la aplicación. En el `.env` de cada equipo configura `DB_URL` con el nombre o la IP del servidor Oracle, por ejemplo:

```text
DB_URL=jdbc:oracle:thin:@//192.168.1.25:1521/FREEPDB1
```

Usa la dirección real que entregue el administrador de la base. El servidor debe estar encendido, aceptar conexiones de red en el puerto 1521, y el usuario `PANADERIA` debe tener la tabla actualizada con la migración. En este modo no necesitas levantar el servicio Docker local; tampoco necesitas distribuir ni copiar su volumen. No subas `.env`: cada PC configura su propio archivo local.

## Configuración local

En PowerShell, desde la raíz:

```powershell
if (!(Test-Path .env)) { Copy-Item .env.example .env }
```

Si `.env` ya existe, consérvalo y edita solo las variables que necesites.

Edita únicamente el archivo local `.env` y define:

| Variable | Uso |
|---|---|
| `ORACLE_PASSWORD` | Contraseña administrativa `SYSTEM` inicial del contenedor Oracle nuevo |
| `DB_USER` | Usuario que usa la aplicación; normalmente `PANADERIA` |
| `DB_PASSWORD` | Contraseña de ese usuario de aplicación |
| `DB_URL` | URL JDBC; por defecto `jdbc:oracle:thin:@//localhost:1521/FREEPDB1` |

`.env.example` contiene solo valores ficticios. No compartas ni subas `.env`. Cambiar `ORACLE_PASSWORD` en `.env` no cambia una contraseña de `SYSTEM` almacenada en un volumen que ya existe; `ORACLE_PASSWORD` solo inicializa una base nueva. `ConexionDB` lee variables del sistema y luego el `.env` en el directorio desde el cual se ejecuta.

## Instalación nueva de Oracle

Estos pasos crean una base nueva. No los repitas sobre una base de datos existente: `crear_tabla.sql` crea la tabla y carga ejemplos.

1. Acepta los términos de Oracle Database Free y autentícate con Docker:

   ```powershell
   docker login container-registry.oracle.com
   ```

2. Completa `.env` con contraseñas locales propias e inicia Oracle:

   ```powershell
   docker compose up -d
   docker compose ps
   ```

   Espera a que `oracle-free` indique estado saludable.

3. Crea el usuario `PANADERIA` en `FREEPDB1`:

   ```powershell
   docker compose cp .\sql\crear_usuario.sql oracle-free:/tmp/crear_usuario.sql
   docker compose exec -it oracle-free sqlplus -L system@//localhost:1521/FREEPDB1
   ```

   Cuando SQL*Plus pida contraseña, escribe `ORACLE_PASSWORD`; luego en `SQL>`:

   ```sql
   @/tmp/crear_usuario.sql
   exit
   ```

   Cuando el script lo pida, introduce la clave que configuraste como `DB_PASSWORD`.

4. Crea la tabla y seis datos de demostración conectándote como `PANADERIA`:

   ```powershell
   docker compose cp .\sql\crear_tabla.sql oracle-free:/tmp/crear_tabla.sql
   docker compose exec -it oracle-free sqlplus -L PANADERIA@//localhost:1521/FREEPDB1
   ```

   Escribe `DB_PASSWORD` y ejecuta `@/tmp/crear_tabla.sql`, luego `exit`.

## Base existente: agregar Galleta

No vuelvas a ejecutar `crear_tabla.sql` si `PANADERIA.PRODUCTOS` ya existe. Usa la migración dedicada, conectada como `PANADERIA` a `FREEPDB1`:

```powershell
docker compose cp .\sql\migracion_galleta.sql oracle-free:/tmp/migracion_galleta.sql
docker compose exec -it oracle-free sqlplus -L PANADERIA@//localhost:1521/FREEPDB1
```

Escribe la contraseña de `PANADERIA` y ejecuta:

```sql
@/tmp/migracion_galleta.sql
exit
```

La migración agrega las cuatro columnas si faltan y amplía la restricción de categoría; no inserta, cambia ni elimina registros y no recrea la tabla. Está diseñada para repetirse. El script se entrega para que lo ejecute el dueño de la base; este repositorio no ha aplicado la migración a una Oracle en vivo.

## Compilar y ejecutar en Windows

Instala JDK 17 y configura `JAVA_HOME` a su carpeta. Ejemplo para la sesión actual de PowerShell (ajusta la ruta):

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd -B clean compile
.\mvnw.cmd javafx:run
```

Maven puede invocarse directamente si está instalado (`mvn clean compile`, `mvn javafx:run`). Para usar IntelliJ, abre el `pom.xml` como proyecto Maven, selecciona JDK 17+ y recarga dependencias.

## Uso de la aplicación

Elige tipo de producto y completa campos comunes y específicos; **Guardar** registra un elemento. La tabla presenta el inventario. **Buscar en tabla** localiza por ID y selecciona el resultado; **Consultar detalle por ID** muestra los campos en un `Alert` sin filtrar la tabla. Seleccionar una fila carga los datos y habilita **Actualizar** y **Eliminar**, ambos con confirmación. **Ver todos** repone el listado.

## Errores comunes

- **Módulos JavaFX o driver Oracle no encontrados:** recarga Maven y ejecuta por `mvnw.cmd`, no como clase Java suelta; comprueba `JAVA_HOME` y conexión a Internet.
- **No se encontró `DB_PASSWORD`:** crea `.env` desde `.env.example` y completa la clave del usuario `PANADERIA`.
- **ORA-01017:** comprueba usuario, clave de aplicación y `FREEPDB1`; la clave `SYSTEM` es distinta.
- **ORA-00942:** comprueba que estés conectado como `PANADERIA` al servicio correcto y que hayas creado la tabla.
- **ORA-00904 con `PESOGRAMOS`, `TIPOGALLETA` u otra columna de Galleta:** aplica `sql/migracion_galleta.sql` en la base a la que apunta `DB_URL`, conectado como `PANADERIA`.
- **`oracle-free` no está ejecutándose:** inicia Docker Desktop y corre `docker compose up -d` desde esta carpeta.
- **No aparecen galletas en una tabla antigua:** aplica `sql/migracion_galleta.sql` conectado como `PANADERIA`.

La compilación no demuestra acceso a Oracle ni sustituye una prueba de CRUD contra una base real.
