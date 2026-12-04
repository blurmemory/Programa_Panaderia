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
├── .env                            Credencial local (no se versiona)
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

- Windows 10/11.
- JDK 17 o superior (JavaFX configurado en `pom.xml` es versión 21.0.6).
- Docker Desktop con Docker Compose.
- Puerto `1521` disponible.
- Maven instalado, o usar el Maven Wrapper `mvnw.cmd` incluido.

## Preparar Oracle y ejecutar en Windows

Abre PowerShell en la carpeta raíz del proyecto.

1. Comprueba que exista `.env` y que contenga una contraseña local, por ejemplo:

   ```dotenv
   ORACLE_PASSWORD=TuClaveLocal123
   ```

   No compartas ni publiques `.env`. Está excluido por `.gitignore`. La contraseña debe cumplir los requisitos de Oracle; evita colocar secretos reales del trabajo o de otras cuentas.

2. Inicia Oracle:

   ```powershell
   docker compose up -d
   docker compose ps
   ```

   Espera a que el servicio figure como `healthy`. El primer arranque puede tardar varios minutos.

3. Crea la tabla y carga los cinco productos de ejemplo. Ejecuta este paso una sola vez para una base vacía:

   ```powershell
   Get-Content .\sql\crear_tabla.sql | docker exec -i oracle-free sqlplus -L -s "system/$env:ORACLE_PASSWORD@//localhost:1521/FREEPDB1"
   ```

   El script crea la tabla `productos` y hace `COMMIT` de los registros de ejemplo. No lo repitas sobre una tabla existente; Oracle devolverá que la tabla ya existe.

4. Compila y abre la aplicación:

   ```powershell
   .\mvnw.cmd clean javafx:run
   ```

   Si tienes Maven instalado también puedes usar `mvn clean javafx:run`. El directorio de trabajo debe ser la raíz del repositorio para que `ConexionDB` encuentre `.env`.

5. Para detener Oracle sin borrar sus datos:

   ```powershell
   docker compose down
   ```

   `docker compose down -v` elimina el volumen de la base y sus datos; úsalo solo si quieres reiniciar la base desde cero.

## Configuración de conexión

`ConexionDB` busca las variables de entorno del sistema primero y después los valores del archivo `.env`. Acepta `DB_URL`, `DB_USER`, `DB_PASSWORD` y `ORACLE_PASSWORD`. La URL y el usuario predeterminados son:

```text
jdbc:oracle:thin:@//localhost:1521/FREEPDB1
system
```

Para la contraseña, prueba primero `DB_PASSWORD` y luego `ORACLE_PASSWORD`. El Compose también toma `ORACLE_PASSWORD` para inicializar Oracle. Cambiar la contraseña en `.env` **no cambia una contraseña ya establecida en el volumen de Docker**; ambas deben coincidir.

### Errores frecuentes

- **`module not found: javafx.controls` / `javafx.fxml` / `com.oracle.database.jdbc`:** abre el proyecto como Maven en IntelliJ, recarga los proyectos Maven y comprueba que Maven pueda descargar dependencias y que esté seleccionado JDK 17 o superior. Inicia con `mvnw.cmd javafx:run`, no ejecutando una clase suelta sin classpath.
- **Falta la contraseña (`DB_PASSWORD`):** define `ORACLE_PASSWORD` en `.env` y ejecuta desde la raíz del proyecto.
- **`ORA-01017` (credenciales rechazadas):** la clave configurada no coincide con la que Oracle guardó al inicializar el volumen. Restablece la contraseña de `SYSTEM` o actualiza `.env` a la clave vigente.
- **`ORA-00942` (tabla no existe):** conecta a `FREEPDB1` y ejecuta `sql/crear_tabla.sql` con el comando de arriba.
- **Puerto ocupado o Docker no listo:** revisa Docker Desktop, el estado del servicio con `docker compose ps` y que el puerto local `1521` esté libre.

## Compilar

Para comprobar el código sin abrir la ventana:

```powershell
.\mvnw.cmd -B clean compile
```

Este comando compila, pero no verifica por sí mismo que Oracle esté accesible ni prueba las operaciones CRUD contra una base real.
