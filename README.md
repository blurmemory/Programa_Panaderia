# Sistema de inventario de panadería y pastelería

Proyecto del **Caso 6**: aplicación de escritorio para administrar productos de una panadería. Está desarrollado en Java 17, Maven y JavaFX, usa FXML para la vista y Oracle Database Free para guardar panes y pasteles.

## Qué permite hacer

- Crear productos de tipo pan o pastel.
- Listar el inventario completo y buscar un producto por ID.
- Seleccionar un producto de la tabla para cargarlo en el formulario.
- Actualizar y eliminar el producto seleccionado, previa confirmación.
- Ver el nivel de stock calculado en pantalla:
  - Menos de 5 unidades: **Crítico**.
  - De 5 a 19 unidades: **Bajo**.
  - 20 unidades o más: **Normal**.

El nivel de stock se deriva del valor actual de `stock` en Java. **No es una columna de Oracle ni se persiste.**

## Modelo de productos

`Producto` es abstracta y reúne los campos compartidos: ID, indicador vegano, descripción, stock y precio. `Pan` y `Pastel` heredan esos campos y agregan sus datos propios:

| Clase | Datos específicos | Opciones válidas |
| --- | --- | --- |
| `Pan` | Integral, tipo de pan | Marraqueta, Hallulla, Molde |
| `Pastel` | Lleva relleno, sabor | Chocolate, Vainilla, Frutilla |

Los valores se validan en el formulario antes de crear o actualizar, y también en los setters del modelo. La base impone restricciones adicionales para los valores y el stock.

## Estructura del repositorio

```text
Programa_Panaderia/
├── pom.xml                         Dependencias y configuración de Maven/JavaFX
├── docker-compose.yml              Servicio local Oracle Database Free
├── .env.example                    Plantilla de configuración local
├── .env                            Credenciales locales (no se versionan)
├── sql/crear_usuario.sql           Crea el usuario de aplicación en Oracle
├── sql/crear_tabla.sql             Esquema y datos de ejemplo
└── src/main/
    ├── java/module-info.java       Módulos Java y accesos JavaFX
    ├── java/com/duoc/panaderia/
    │   ├── Launcher.java           Punto de entrada alternativo
    │   ├── PanaderiaApplication.java Arranca la ventana JavaFX
    │   ├── model/                  Producto, Pan y Pastel
    │   ├── view/                   La vista se encuentra en resources, no en paquete Java
    │   ├── controller/             ProductoController: eventos y presentación
    │   ├── repository/             Interfaz y delegación de operaciones
    │   ├── dao/                    SQL JDBC, interfaz y excepción propia
    │   └── database/               ConexionDB: configuración y conexión Oracle
    └── resources/com/duoc/panaderia/
        ├── producto-view.fxml      Formulario, botones y TableView
        └── producto-view.css       Estilos de la interfaz
```

La vista está en FXML bajo `resources`; `view/` se muestra en el árbol como responsabilidad lógica, pero **no existe un paquete Java `view`**. La arquitectura separa estas responsabilidades:

- **Model:** representa y valida los productos.
- **View:** define controles y layout en FXML, con estilos CSS.
- **Controller:** recibe los eventos de los controles, valida entradas, muestra alertas y coordina la pantalla.
- **Repository:** interfaz que consume el controlador e implementación que delega al DAO.
- **DAO:** interfaz y `ProductoDaoImpl`, que ejecuta consultas preparadas JDBC y convierte filas en objetos.
- **ConexionDB:** obtiene la URL, el usuario y la contraseña y abre conexiones con `DriverManager`.

Las operaciones SQL usan `PreparedStatement`, recursos autocerrables (`try-with-resources`) y una excepción de dominio `ProductoDaoException` para comunicar errores de persistencia.

## Cómo se representan los subtipos en Oracle

El script `sql/crear_tabla.sql` crea una tabla `productos` para las dos subclases. La columna `categoria` es el discriminador: `pan` o `pastel`. Los campos propios de ambos subtipos están en la misma tabla; los que no corresponden se guardan como `NULL` o con el indicador apagado. El DAO consulta la categoría y reconstruye un objeto `Pan` o `Pastel`.

Los campos booleanos se almacenan como `NUMBER(1)` con restricciones a `0` y `1`, para funcionar también con Oracle anterior a 23c, donde `BOOLEAN` no es un tipo de columna SQL. El precio se define como `BINARY_DOUBLE`. La clave primaria usa una identidad de Oracle.

## Requisitos

- Windows, macOS o Linux con soporte para Docker Desktop/Docker Engine y la imagen Oracle Database Free.
- JDK 17 o superior (JavaFX configurado en `pom.xml` es versión 21.0.6).
- Docker Desktop con Docker Compose.
- Puerto `1521` disponible.
- Conexión a Internet en la primera compilación para descargar Maven y dependencias.
- Una cuenta Oracle Container Registry que haya aceptado los términos de la imagen Database Free.

## Preparar Oracle y ejecutar

Los pasos de base de datos se ejecutan una vez en una instalación nueva. Para Windows, abre PowerShell en la raíz del proyecto. En macOS/Linux usa la terminal y cambia `.\` por `./` en las rutas locales.

1. En [Oracle Container Registry](https://container-registry.oracle.com/ords/ocr/ba/database/free), inicia sesión y acepta los términos de uso de **Oracle Database Free**. Después inicia sesión con Docker:

   ```bash
   docker login container-registry.oracle.com
   ```

2. Crea la configuración privada a partir de la plantilla:

   ```powershell
   Copy-Item .env.example .env
   ```

   En macOS/Linux: `cp .env.example .env`.

   Edita `.env` y reemplaza las dos contraseñas de ejemplo. `ORACLE_PASSWORD` es para el usuario administrativo `SYSTEM` del contenedor nuevo; `DB_PASSWORD` será la contraseña del usuario de aplicación `PANADERIA`. Usa una clave local compatible con Oracle. No compartas ni publiques `.env`.

3. Inicia Oracle y espera a que el servicio esté listo:

   ```powershell
   docker compose up -d
   docker compose ps
   ```

   Espera a que el servicio figure como `healthy`. El primer arranque puede tardar varios minutos y descargar una imagen grande. Docker Compose asigna un nombre propio al contenedor para evitar choques con otros proyectos.

4. Crea el usuario de aplicación en la PDB `FREEPDB1`. Copia el script al contenedor e inicia SQL*Plus conectado como `SYSTEM`:

   ```powershell
   docker compose cp .\sql\crear_usuario.sql oracle-free:/tmp/crear_usuario.sql
   docker compose exec -it oracle-free sqlplus -L system@//localhost:1521/FREEPDB1
   ```

   En macOS/Linux, usa `./sql/crear_usuario.sql` como ruta local en el comando `docker compose cp`.

   SQL*Plus solicitará la clave `ORACLE_PASSWORD`. En el prompt `SQL>` ejecuta:

   ```sql
   @/tmp/crear_usuario.sql
   exit
   ```

   Cuando el script la solicite, escribe la misma clave definida como `DB_PASSWORD` en `.env`. El usuario obtiene permisos solo para conectarse y crear sus tablas.

5. Crea `PANADERIA.PRODUCTOS` y carga los cinco datos de ejemplo conectándote como el usuario de aplicación:

   ```powershell
   docker compose cp .\sql\crear_tabla.sql oracle-free:/tmp/crear_tabla.sql
   docker compose exec -it oracle-free sqlplus -L PANADERIA@//localhost:1521/FREEPDB1
   ```

   En macOS/Linux, usa `./sql/crear_tabla.sql` como ruta local en el comando `docker compose cp`.

   Escribe la clave `DB_PASSWORD` cuando SQL*Plus la solicite y ejecuta:

   ```sql
   @/tmp/crear_tabla.sql
   exit
   ```

   Este script se ejecuta una sola vez en una base nueva. No lo ejecutes si ya existe `PANADERIA.PRODUCTOS`: incluye la creación de la tabla y los datos de ejemplo.

6. Configura `JAVA_HOME` para que apunte a la carpeta del JDK instalado. En PowerShell, reemplaza la ruta de ejemplo por la ruta real de tu JDK:

   ```powershell
   $env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
   $env:Path = "$env:JAVA_HOME\bin;$env:Path"
   ```

   En macOS/Linux, configura `JAVA_HOME` según la ubicación de tu JDK y añade `$JAVA_HOME/bin` a `PATH`.

7. Compila y abre la aplicación desde la raíz del proyecto:

   ```powershell
   .\mvnw.cmd clean javafx:run
   ```

   En macOS/Linux, ejecuta `bash ./mvnw clean javafx:run` (el wrapper incluido no depende de que Git conserve permisos de ejecución). El Maven Wrapper descarga la versión de Maven declarada por el repositorio; no es necesario instalar Maven por separado. `ConexionDB` lee `.env` desde el directorio actual.

8. Para detener Oracle sin borrar sus datos:

   ```powershell
   docker compose down
   ```

   `docker compose down -v` elimina el volumen de la base y sus datos; no lo uses para detener el proyecto normalmente.

## Configuración de conexión

`ConexionDB` busca las variables de entorno del sistema primero y después los valores del archivo `.env`. Acepta `DB_URL`, `DB_USER` y `DB_PASSWORD`. La URL y el usuario predeterminados son:

```text
jdbc:oracle:thin:@//localhost:1521/FREEPDB1
PANADERIA
```

La aplicación usa `DB_PASSWORD`; Docker usa `ORACLE_PASSWORD` solo para inicializar la clave de `SYSTEM` al crear una base nueva. Son credenciales separadas. Cambiar `.env` no cambia las contraseñas guardadas en un volumen ya existente. En ese caso, conserva las claves vigentes o actualiza conscientemente la configuración local.

### Errores frecuentes

- **`module not found: javafx.controls` / `javafx.fxml` / `com.oracle.database.jdbc`:** abre el proyecto como Maven en IntelliJ, recarga los proyectos Maven y comprueba que Maven pueda descargar dependencias y que esté seleccionado JDK 17 o superior. Inicia con `mvnw.cmd javafx:run`, no ejecutando una clase suelta sin classpath.
- **Falta la contraseña (`DB_PASSWORD`):** copia `.env.example` a `.env`, configura `DB_PASSWORD` y ejecuta desde la raíz del proyecto.
- **`ORA-01017` (credenciales rechazadas):** comprueba que `DB_PASSWORD` coincida con la clave de `PANADERIA` y que `ORACLE_PASSWORD` coincida con la clave de `SYSTEM` guardada en el volumen.
- **`ORA-00942` (tabla no existe):** verifica `DB_USER=PANADERIA`, el servicio `FREEPDB1` y que hayas creado la tabla conectándote como PANADERIA.
- **Puerto ocupado o Docker no listo:** revisa Docker Desktop, el estado del servicio con `docker compose ps` y que el puerto local `1521` esté libre.

## Compilar

Para comprobar el código sin abrir la ventana:

```powershell
.\mvnw.cmd -B clean compile
```

En macOS/Linux: `bash ./mvnw -B clean compile`.

Este comando compila, pero no verifica por sí mismo que Oracle esté accesible ni prueba las operaciones CRUD contra una base real.
