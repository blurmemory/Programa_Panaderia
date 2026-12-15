# Programa Panadería

En este proyecto hice una aplicación para llevar el inventario de una panadería. Desde la ventana se pueden registrar, buscar, actualizar y eliminar panes, pasteles y galletas. Los datos quedan guardados en Oracle.

La aplicación está hecha en Java y JavaFX. La pantalla está en FXML y para comunicar el programa con Oracle se usa JDBC.

## ¿Qué puedo hacer en el programa?

- Agregar y ver productos de tipo Pan, Pastel o Galleta.
- Buscar un producto por su ID y cargarlo en el formulario.
- Consultar el detalle de un ID en una ventana aparte.
- Seleccionar un producto de la tabla para editarlo o eliminarlo. Antes de esas acciones aparece una confirmación.
- Ver el nivel de stock: menos de 5 es **Crítico**, menos de 20 es **Bajo** y 20 o más es **Normal**. Este nivel se calcula al mostrar la tabla; no se guarda en Oracle.

## Cómo están organizados los productos

`Producto` es la clase base abstracta. Tiene los datos que comparten todos los productos: ID, si es vegano, descripción, stock y precio.

- `Pan` agrega si es integral y su tipo: Marraqueta, Hallulla o Molde.
- `Pastel` agrega si lleva relleno y su sabor: Chocolate, Vainilla o Frutilla.
- `Galleta` agrega su tipo (Avena, Chocolate o Mantequilla), si es sin azúcar, las unidades por paquete (1 a 100) y el peso (más de 0 y hasta 5000 gramos).

Los datos se revisan en el formulario y también en los setters de los modelos. Así, un valor incorrecto no depende solamente de la pantalla para ser rechazado.

## Cómo se conectan las partes

Cuando alguien usa la pantalla, el recorrido para guardar es:

**FXML → Controller → Repository → DAO → ConexionDB → Oracle**

- **FXML y CSS:** describen la pantalla y sus estilos.
- **Controller:** recibe los clics, revisa los datos y actualiza la pantalla.
- **Repository:** recibe las solicitudes del Controller y las pasa al DAO.
- **DAO:** contiene las consultas SQL y convierte las filas de Oracle en objetos Java.
- **ConexionDB:** lee la configuración y abre la conexión con Oracle.
- **Model:** representa los productos y valida sus datos.

El DAO usa consultas con parámetros (`PreparedStatement`) y cierra las conexiones automáticamente. Oracle genera el ID al insertar el producto y el DAO lo devuelve al objeto.

## Archivos principales

| Archivo o carpeta | Para qué sirve |
|---|---|
| `src/main/java/.../model/` | Clases `Producto`, `Pan`, `Pastel` y `Galleta` |
| `src/main/java/.../controller/ProductoController.java` | Acciones y validación de la pantalla |
| `src/main/java/.../repository/` | Interfaz Repository y su implementación |
| `src/main/java/.../dao/` | Interfaz DAO, consultas SQL y excepción de datos |
| `src/main/java/.../database/ConexionDB.java` | Conexión y lectura de `.env` |
| `src/main/resources/.../producto-view.fxml` | Diseño de la pantalla y controles |
| `src/main/resources/.../producto-view.css` | Estilos de la pantalla |
| `sql/crear_usuario.sql` | Crea el usuario `PANADERIA` en una base nueva |
| `sql/crear_tabla.sql` | Crea la tabla y agrega datos de ejemplo en una base nueva |
| `sql/migracion_galleta.sql` | Agrega las columnas de Galleta a una tabla existente |
| `ejecutar-panaderia.bat` | Comprueba el JDK y ejecuta la aplicación en Windows |
| `docs/GUIA_ESTUDIO_PRESENTACION.md` | Explicación del código y guía para la presentación |
| `docs/GUIA_RAPIDA_CUESTIONARIO_50.md` | Repaso del cuestionario de Java |

## Qué necesito para usarlo en otro PC

Para instalar el proyecto en otro Windows, clona el repositorio completo. No copies solamente la carpeta `target`, porque ahí quedan archivos temporales de compilación.

```powershell
git clone https://github.com/blurmemory/Programa_Panaderia.git
Set-Location .\Programa_Panaderia
```

Necesitas:

- JDK 17 o superior.
- Internet para que Maven descargue las dependencias la primera vez.
- Acceso a una base de datos Oracle con el usuario y la tabla configurados.
- Docker Desktop y Docker Compose solo si quieres tener Oracle en ese mismo PC.

El programa no incluye Java ni Oracle. Si el computador del instituto no permite instalar Docker, igual puedes usar el programa si tienes acceso a un servidor Oracle compartido. Oracle Free tiene límites de uso de recursos; se pueden revisar en la [página oficial de Oracle](https://www.oracle.com/database/free/faq/).

## Configurar la conexión

Cada PC necesita su propio archivo `.env`. Si no existe, créalo desde la plantilla. En PowerShell, desde la carpeta del proyecto:

```powershell
if (!(Test-Path .env)) { Copy-Item .env.example .env }
```

Si el archivo ya existe, no lo reemplaces. Ábrelo y completa estos valores:

| Variable | Qué significa |
|---|---|
| `ORACLE_PASSWORD` | Clave de `SYSTEM` al iniciar una base Oracle local nueva con Docker |
| `DB_USER` | Usuario de la aplicación; normalmente `PANADERIA` |
| `DB_PASSWORD` | Clave del usuario `PANADERIA` |
| `DB_URL` | Dirección del servicio Oracle |

La plantilla `.env.example` tiene valores de ejemplo. Cámbialos en `.env` y no compartas ese archivo.

Si Oracle está en el mismo PC que el programa, normalmente se usa:

```text
DB_URL=jdbc:oracle:thin:@//localhost:1521/FREEPDB1
```

Si Oracle está en otro computador, reemplaza `localhost` por el nombre o la IP real de ese servidor. Por ejemplo:

```text
DB_URL=jdbc:oracle:thin:@//192.168.1.25:1521/FREEPDB1
```

Ese ejemplo de IP es ficticio: usa la dirección que te dé el administrador de la base. El servidor también debe aceptar conexiones desde el PC donde ejecutas la aplicación.

## Opción 1: crear Oracle en este PC

Usa estos pasos solo si vas a crear una base local nueva. Si ya tienes una base con productos, salta a **Opción 2**.

1. Acepta las condiciones de Oracle Database Free y luego inicia sesión en el registro de Oracle:

   ```powershell
   docker login container-registry.oracle.com
   ```

2. Completa `.env` y levanta Oracle:

   ```powershell
   docker compose up -d
   docker compose ps
   ```

   Espera a que el servicio `oracle-free` aparezca como saludable. La primera vez puede tardar y descargar una imagen grande.

3. Crea el usuario `PANADERIA`. Copia el script al contenedor y conéctate como `SYSTEM`:

   ```powershell
   docker compose cp .\sql\crear_usuario.sql oracle-free:/tmp/crear_usuario.sql
   docker compose exec -it oracle-free sqlplus -L system@//localhost:1521/FREEPDB1
   ```

   SQL*Plus te pedirá la clave de `SYSTEM` (`ORACLE_PASSWORD`). Después ejecuta:

   ```sql
   @/tmp/crear_usuario.sql
   ```

   Cuando el script lo pida, escribe la misma clave que pusiste en `DB_PASSWORD`. Luego escribe `exit` para salir.

4. Crea la tabla y los productos de ejemplo. Conéctate como `PANADERIA`:

   ```powershell
   docker compose cp .\sql\crear_tabla.sql oracle-free:/tmp/crear_tabla.sql
   docker compose exec -it oracle-free sqlplus -L PANADERIA@//localhost:1521/FREEPDB1
   ```

   Escribe la clave de `DB_PASSWORD` y ejecuta:

   ```sql
   @/tmp/crear_tabla.sql
   exit
   ```

   Ejecuta `crear_tabla.sql` una sola vez en una base nueva. Si `PRODUCTOS` ya existe, no lo ejecutes porque intenta crearla otra vez.

## Opción 2: agregar Galleta a una base que ya existe

Si ya tienes `PANADERIA.PRODUCTOS`, no vuelvas a ejecutar `crear_tabla.sql`. Para agregar las columnas de Galleta, ejecuta esta migración conectado como `PANADERIA` a `FREEPDB1`:

```powershell
docker compose cp .\sql\migracion_galleta.sql oracle-free:/tmp/migracion_galleta.sql
docker compose exec -it oracle-free sqlplus -L PANADERIA@//localhost:1521/FREEPDB1
```

Escribe la clave de `PANADERIA`; en SQL*Plus ejecuta:

```sql
@/tmp/migracion_galleta.sql
exit
```

El script agrega las columnas que falten y actualiza las reglas de categoría. No borra ni modifica los productos existentes y se puede ejecutar más de una vez.

## Iniciar la aplicación

Antes de abrir la aplicación, Oracle debe estar iniciado y la tabla `PANADERIA.PRODUCTOS` debe existir. En Windows, puedes hacer doble clic en `ejecutar-panaderia.bat` o correrlo desde PowerShell:

```powershell
.\ejecutar-panaderia.bat
```

El archivo comprueba que tengas JDK 17 o superior. Si falta `.env`, crea una copia de la plantilla y la abre para que completes la clave. No crea ni modifica tablas.

También puedes ejecutarla desde PowerShell sin el `.bat`:

```powershell
.\mvnw.cmd -B clean compile
.\mvnw.cmd javafx:run
```

No hace falta instalar Maven: `mvnw.cmd` usa el Maven Wrapper incluido. Si usas IntelliJ, abre `pom.xml` como proyecto Maven y selecciona JDK 17 o superior.

## Cómo uso la pantalla

Elijo el tipo de producto y completo sus campos. **Guardar** crea un producto. Si busco con **Buscar en tabla**, la fila encontrada aparece en la tabla y puedo seleccionarla. **Consultar detalle por ID** muestra los datos en una ventana aparte y no filtra la tabla.

Al seleccionar una fila, sus datos aparecen en el formulario. Desde ahí puedo **Actualizar** o **Eliminar**; el programa pide confirmación antes de guardar cambios o borrar. **Ver todos** vuelve a cargar la lista completa.

## Problemas comunes

- **JavaFX o el driver Oracle no aparece:** abre o recarga el proyecto Maven y ejecútalo con `mvnw.cmd`; no ejecutes una clase Java sin las dependencias.
- **Falta `DB_PASSWORD`:** crea `.env` desde `.env.example` y completa la clave de `PANADERIA`.
- **ORA-01017:** revisa usuario y contraseña. La clave de `PANADERIA` (`DB_PASSWORD`) no es la clave de `SYSTEM` (`ORACLE_PASSWORD`).
- **ORA-00942:** revisa que estés usando el servicio `FREEPDB1`, el usuario `PANADERIA` y que exista la tabla.
- **ORA-00904 con `PESOGRAMOS`, `TIPOGALLETA` u otra columna de Galleta:** ejecuta `sql/migracion_galleta.sql` en la base configurada en `DB_URL`, conectado como `PANADERIA`.
- **No se inicia `oracle-free`:** abre Docker Desktop y ejecuta `docker compose up -d` desde la carpeta del proyecto.
- **La aplicación no encuentra Oracle desde otro PC:** revisa `DB_URL`, la dirección del servidor y que la red permita conectarse al puerto 1521.

Compilar el proyecto confirma que el código Java compila; para probar las operaciones también se necesita una base Oracle disponible.
