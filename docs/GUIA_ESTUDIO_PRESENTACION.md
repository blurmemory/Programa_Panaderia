# Guía de estudio y presentación — Programa Panadería

Material basado en el código de este repositorio. Se incorpora `Galleta` como tercer subtipo y una consulta independiente que muestra el detalle de un ID en una ventana `Alert`.

## A. Qué se agregó

- `Galleta` extiende `Producto` y valida tipo, indicador sin azúcar, unidades y peso.
- El DAO lee y escribe las columnas nuevas, reconstruye Galleta desde `categoria` y conserva el IDENTITY de Oracle.
- FXML añade el panel de Galleta y el botón “Consultar detalle por ID”.
- Controller valida el formulario, construye/carga Galleta, la muestra en la tabla y formatea el detalle en un Alert.
- `crear_tabla.sql` contempla Galleta para instalaciones nuevas; `migracion_galleta.sql` amplía una tabla existente sin tocar filas.
- Se actualizan el tamaño de ventana y las guías de instalación.

La acción “Buscar en tabla” permanece y sigue filtrando/seleccionando la fila. La nueva consulta no cambia la tabla.

## B. Archivos nuevos y modificados

| Ruta | Cambio | Motivo y requisito |
|---|---|---|
| `src/main/java/com/duoc/panaderia/model/Galleta.java` | Nueva subclase con validaciones | Modelo Galleta |
| `src/main/java/com/duoc/panaderia/dao/ProductoDaoImpl.java` | SELECT/INSERT/UPDATE, mapeo y asignación | CRUD Oracle completo |
| `src/main/java/com/duoc/panaderia/controller/ProductoController.java` | Formulario, validación, tabla y consulta Alert | Integración JavaFX |
| `src/main/resources/com/duoc/panaderia/producto-view.fxml` | Campos y botones nuevos | Vista FXML |
| `src/main/resources/com/duoc/panaderia/producto-view.css` | Estilo de campos inválidos | Feedback de validación |
| `src/main/java/com/duoc/panaderia/PanaderiaApplication.java` | Título/tamaño de ventana | Acomodar controles |
| `src/main/java/com/duoc/panaderia/database/ConexionDB.java` | DDL auxiliar sincronizado | Evitar un esquema auxiliar antiguo |
| `sql/crear_tabla.sql` | Esquema fresco con Galleta | Instalaciones nuevas |
| `sql/migracion_galleta.sql` | Nuevo ALTER condicional y restricciones | Actualizar tabla existente preservando filas |
| `README.md` | Instalación, migración y uso | Incorporar/ejecutar el proyecto |
| `docs/GUIA_ESTUDIO_PRESENTACION.md` | Nueva guía | Estudio oral |
| `.env.example` | Marcadores ficticios | No distribuir credenciales reales |

`ProductoDao`, `ProductoRepository` y `ProductoRepositoryImpl` no requieren cambios: sus contratos aceptan/devuelven `Producto`, incluyendo subclases.

## C. Explicación de Galleta

Fragmento real:

```java
public class Galleta extends Producto {
    public static final List<String> TIPOS_GALLETA =
            List.of("Avena", "Chocolate", "Mantequilla");
    private String tipoGalleta;
    private Boolean sinAzucar;
    private Integer unidadesPorPaquete;
    private Double pesoGramos;

    public Galleta(Long id, Boolean vegano, String descripcion, Integer stock, Double precio,
                   String tipoGalleta, Boolean sinAzucar, Integer unidadesPorPaquete, Double pesoGramos) {
        super(id, vegano, descripcion, stock, precio);
        this.setTipoGalleta(tipoGalleta);
        this.setSinAzucar(sinAzucar);
        this.setUnidadesPorPaquete(unidadesPorPaquete);
        this.setPesoGramos(pesoGramos);
    }
}
```

- `extends Producto`: hereda ID, vegano, descripción, stock y precio.
- `super(...)`: ejecuta el constructor padre para asignar y validar los atributos comunes.
- `String` guarda el tipo; `Boolean` representa sí/no y permite detectar `null`; `Integer` es apropiado para contar paquetes; `Double` permite peso fraccionario.
- `List.of` contiene opciones fijas no modificables.
- El constructor usa setters para que incluso la creación inicial cumpla las mismas reglas.

Setter real:

```java
public void setPesoGramos(Double pesoGramos) {
    if (pesoGramos == null || !Double.isFinite(pesoGramos)
            || pesoGramos <= 0 || pesoGramos > 5000) {
        throw new IllegalArgumentException(
                "El peso debe ser mayor que 0 y no superar 5000 gramos.");
    }
    this.pesoGramos = pesoGramos;
}
```

Rechaza null, NaN, infinito, cero, negativos y valores superiores a 5000. Si falla, lanza `IllegalArgumentException` y no asigna. Los otros setters comprueban tipo permitido, boolean no nulo y unidades de 1 a 100.

El Controller valida primero para mostrar mensajes y marcar el campo en pantalla. El Model vuelve a validar para mantener sus reglas aunque se construya el objeto desde otra parte del programa. Son protecciones complementarias.

## D. Oracle y DAO

### Esquema y migración

La tabla `PRODUCTOS` almacena los tres subtipos. `CATEGORIA` es un discriminador que permite recrear la clase correcta. Galleta necesita `TIPOGALLETA`, `SINAZUCAR`, `UNIDADESPORPAQUETE` y `PESOGRAMOS`. Los boolean se almacenan como `NUMBER(1)` 0/1 por compatibilidad Oracle.

`ALTER TABLE ... ADD` amplía el esquema. La migración revisa `USER_TAB_COLUMNS` y `USER_CONSTRAINTS` antes de agregar columnas/reglas. Crea la restricción amplia de categoría y después quita la antigua que solo admitía Pan/Pastel. No contiene DML ni `DROP TABLE`, `DELETE` o `TRUNCATE`, así que no reescribe ni elimina productos ni IDs. Las columnas nuevas permanecen nullable para filas viejas; una CHECK específica obliga valores válidos cuando la categoría es galleta. Usa `CASE`/`NVL` para que null no pase por el estado SQL UNKNOWN.

No se ejecutó contra Oracle en vivo porque Docker no estaba disponible en este entorno.

### SQL parametrizado

El INSERT tiene 13 parámetros, en orden: 1 descripción, 2 vegano, 3 stock, 4 precio, 5 integral, 6 tipoPan, 7 relleno, 8 sabor, 9 tipoGalleta, 10 sinAzucar, 11 unidades, 12 peso, 13 categoria. UPDATE usa esos 13 y agrega el ID en índice 14 para el `WHERE`.

`?` es un marcador que se asocia mediante `setString`, `setInt`, `setDouble`, `setNull` o `setLong`. JDBC indexa desde 1 y el orden debe corresponder al orden de columnas. `PreparedStatement` evita concatenar directamente el dato en SQL.

- `executeQuery()` ejecuta SELECT y devuelve un `ResultSet`.
- `executeUpdate()` ejecuta INSERT/UPDATE/DELETE y devuelve filas afectadas.
- `rs.next()` mueve el cursor a una fila y devuelve si existe una.
- `try-with-resources` cierra Connection, Statement y ResultSet automáticamente.
- `ProductoDaoException` presenta fallas de persistencia; los datos inválidos lanzan `IllegalArgumentException`.

Oracle genera la identidad: `crearProducto()` prepara el INSERT con `new String[]{"ID"}` y recoge el valor con `ps.getGeneratedKeys()`. No se calcula un ID manual.

### Mapeo polimórfico y CRUD

`mapearProducto(ResultSet rs)` lee campos y mira `categoria`: crea `Pan`, `Pastel` o `Galleta`. `asignarParametros(PreparedStatement ps, Producto producto)` usa `instanceof` para guardar los campos de la subclase concreta y nulos/ceros para los que no corresponden.

`crearProducto` hace INSERT; `obtenerProductos` lista; `obtenerProductoPorId` busca; `actualizarProducto` actualiza por ID; `eliminarProductoPorId` borra solo el ID indicado. Los contratos reciben `Producto`, así una lista `List<Producto>` puede almacenar cualquiera de las subclases.

## E. Flujo completo

**Guardar:** FXML → `guardarProducto()` valida → `construirProducto(null)` crea Galleta → Repository → DAO asigna parámetros → `ConexionDB` abre JDBC → Oracle inserta/genera ID → `getGeneratedKeys()` asigna el ID → Controller recarga tabla.

**Consultar:** DAO ejecuta SELECT → ResultSet → `mapearProducto()` recrea el subtipo → Repository → Controller construye texto específico → Alert. Model representa/valida datos; no ejecuta SQL. Repository separa el Controller del DAO y DAO concentra JDBC.

## F. Consulta por ID

El FXML vincula el botón con `#consultarDetallePorId`. El método verifica texto no vacío, entero positivo, llama a `repo.obtenerProductoPorId(id)` y maneja null (ID no existe) o error de base. `formatearDetalle()` incluye campos comunes y usa `instanceof` para agregar los campos específicos de cada clase. `Alert.showAndWait()` presenta el resultado. El método no contiene SQL. `buscarProducto()` sigue siendo la acción independiente que filtra/selecciona la tabla.

## G. Conceptos posibles

| Término | En este proyecto |
|---|---|
| MVC | Vista FXML, Controller y modelos; Repository/DAO separan persistencia. |
| Herencia | `Galleta extends Producto`. |
| Polimorfismo | `List<Producto>` almacena objetos Pan, Pastel y Galleta. |
| Encapsulamiento | Campos privados, acceso por getters/setters. |
| Clase abstracta | `Producto` agrupa estado común y no se instancia. |
| Interface | `ProductoRepository`/`ProductoDao` declaran contratos. |
| Repository | Intermediario usado por Controller que delega al DAO. |
| DAO | `ProductoDaoImpl` ejecuta SQL y mapea datos. |
| JDBC | API Java para conectar y ejecutar sentencias en Oracle. |
| PreparedStatement | Sentencia SQL con parámetros `?`. |
| ResultSet | Filas devueltas por SELECT. |
| CRUD | Crear, leer, actualizar, eliminar. |
| Excepción | `ProductoDaoException` para persistencia; `IllegalArgumentException` para valores inválidos. |
| Validación | Reglas de Controller para feedback y de Model para invariantes. |
| `instanceof` | Detecta subtipo al leer/escribir. |
| `super()` / `extends` | Llama al constructor padre / declara herencia. |
| JavaFX / FXML | Toolkit gráfico / descripción declarativa de controles. |
| `@FXML` | Vincula miembros y handlers con FXML. |
| `initialize()` | Configura controles luego de cargar FXML; no inserta productos. |
| Stage | Ventana principal configurada por `PanaderiaApplication`. |
| Alert | Diálogo de información, error o confirmación. |
| TableView | Tabla JavaFX que muestra Productos y subtipos. |
| Oracle IDENTITY | Columna genera ID en INSERT; DAO recoge clave generada. |
| ISP | Interfaces pequeñas con operaciones de producto. No se afirma que todo SOLID esté aplicado. |

## H. 30 preguntas de interrogatorio

Las preguntas 21–30 plantean situaciones prácticas. Cada respuesta explica las alternativas incorrectas en conjunto.

**1. ¿Qué significa `extends Producto`?** A) Conexión Oracle. B) Heredar estado y comportamiento común. C) Producto hereda Galleta. D) Interface. **Respuesta: B.** A es otra capa, C invierte la relación y D no es una clase.

**2. ¿Qué hace `super(...)`?** A) Inicializa datos comunes con constructor padre. B) Crea tabla. C) Abre Stage. D) Asigna parámetros SQL. **Respuesta: A.** B es SQL; C es Application; D es DAO.

**3. ¿Para qué `List.of`?** A) Ordenar filas. B) Lista no modificable de tipos permitidos. C) Columnas SQL. D) Convertir Double. **Respuesta: B.** A no es su propósito; C es DDL; D es conversión.

**4. ¿Qué exige setter de peso?** A) Acepta cualquier valor. B) Finito, >0 y ≤5000. C) Entero. D) Igual al stock. **Respuesta: B.** A viola reglas; C no es requisito; D no existe.

**5. ¿Por qué validar también en Controller?** A) Reemplaza Model. B) Da feedback antes de construir. C) Evita Repository. D) Sustituye Oracle. **Respuesta: B.** A/C/D describen responsabilidades que no se delegan así.

**6. ¿Qué indica `categoria`?** A) Nivel stock. B) Subtipo persistido. C) Contraseña. D) Precio. **Respuesta: B.** A se calcula; C es configuración; D es otra columna.

**7. ¿Qué hace `mapearProducto()`?** A) Fila ResultSet a objeto subtipo. B) Alert. C) Conexión. D) FXML. **Respuesta: A.** B es Controller; C ConexionDB; D vista.

**8. ¿Qué hace `asignarParametros()`?** A) Vincula datos JDBC según subtipo. B) Genera vista. C) Lee env. D) Borra tabla. **Respuesta: A.** B/C/D son otras funciones o no se hacen.

**9. ¿Por qué importa orden de `?`?** A) JDBC asigna índices desde 1. B) Orden alfabético. C) Oracle ignora índices. D) No importa. **Respuesta: A.** B no decide binds; C/D causan errores o valores cruzados.

**10. `executeQuery()` devuelve:** A) Filas afectadas. B) ResultSet. C) Stage. D) ID. **Respuesta: B.** A corresponde a `executeUpdate`; C/D no son retorno del SELECT.

**11. ¿Qué hace `rs.next()`?** A) Avanza y dice si hay fila. B) Cierra. C) Inserta. D) Avanza parámetro. **Respuesta: A.** B es cierre; C DML; D confunde objetos.

**12. ¿Qué hace `getGeneratedKeys()` aquí?** A) Lee ID creado por Oracle. B) MAX(ID)+1. C) Crea identidad. D) Lee .env. **Respuesta: A.** B no se usa; C es DDL; D ConexionDB.

**13. ¿Qué parámetro 14 de UPDATE?** A) ID del WHERE. B) Categoría. C) Tipo galleta. D) Precio. **Respuesta: A.** Categoría es 13; tipo 9; precio 4.

**14. try-with-resources permite:** A) Cerrar JDBC automáticamente. B) Ignorar error. C) Omitir validación. D) Reintentar. **Respuesta: A.** B/C/D no son su función.

**15. ¿Qué hace RepositoryImpl?** A) Delega al DAO. B) CSS. C) Ventana. D) CHECK. **Respuesta: A.** B es CSS; C Application; D SQL.

**16. ¿Por qué SQL no está en Controller?** A) Separación UI/persistencia. B) Java prohíbe SQL. C) JavaFX prohíbe Strings. D) Oracle exige FXML. **Respuesta: A.** B/C/D son falsos.

**17. ¿Cómo se mapea checkbox Oracle?** A) 1/0. B) Texto. C) Boolean SQL universal. D) ID. **Respuesta: A.** B/C/D no corresponden al esquema compatible.

**18. Nivel de stock es:** A) Persistido. B) Calculado para tabla. C) Secuencia. D) Campo Galleta. **Respuesta: B.** A contradice diseño; C genera ID; D no existe.

**19. Nuevo botón:** A) Consulta por Repository y muestra Alert. B) Borra. C) Filtra tabla obligatoriamente. D) Inserta. **Respuesta: A.** B/C/D son otras acciones.

**20. ConexionDB:** A) Lee configuración y abre conexión JDBC. B) Valida relleno. C) Dibuja tabla. D) Formatea Alert. **Respuesta: A.** B modelo; C UI; D Controller.

**21. Ingresan peso -4. ¿Qué pasa?** A) Controller lo marca y el setter lo rechaza. B) Lo cambia a 0. C) Lo usa como ID. D) Borra tabla. **Respuesta: A.** B/C/D no existen.

**22. El ID no existe.** A) DAO devuelve null y Controller informa. B) Inserta. C) Usa fila anterior. D) Borra. **Respuesta: A.** B/C/D no son comportamiento de SELECT.

**23. ¿Por qué seleccionar columnas Galleta?** A) Para recuperar atributos y mapear completo. B) Cambiar Stage. C) Cambiar clave. D) No hace falta dato. **Respuesta: A.** B/C no relacionados; D incumple listado/detalle.

**24. Se olvida rama Galleta en INSERT.** A) No guarda bien sus campos/categoría. B) Oracle los adivina. C) Objeto Java se persiste solo. D) Solo afecta CSS. **Respuesta: A.** B/C/D no son capacidades de JDBC.

**25. La columna ya existe y se corre migración.** A) Detecta USER_TAB_COLUMNS y no la repite. B) Borra tabla. C) Duplica filas. D) Reinicia ID. **Respuesta: A.** B/C/D no está en script.

**26. ¿La migración modifica datos?** A) No; cambia esquema y reglas. B) Cambia descripciones. C) Borra IDs altos. D) Inserta galletas. **Respuesta: A.** B/C/D no son operaciones de migración.

**27. Binds corridos.** A) Valores van a columnas equivocadas o falla SQL. B) JDBC reordena por nombre. C) Se ignoran. D) No importa. **Respuesta: A.** B/C/D describen falso el binding posicional.

**28. Galleta con categoría errónea.** A) El mapeo no la reconoce como Galleta o CHECK rechaza. B) UI arregla fila sola. C) Cambia ID. D) Ordena tabla. **Respuesta: A.** B/C/D no ocurren.

**29. ¿Por qué actualizar por el mismo ID?** A) Identifica la fila destino. B) ID manual nuevo. C) CSS. D) Quita Alert. **Respuesta: A.** B contradice identity; C/D irrelevantes.

**30. Docker no disponible al compilar.** A) Separar evidencia de compilación y prueba DB; no afirmar CRUD real. B) Decir que DB funciona. C) Borrar migración. D) Cambiar clave a ciegas. **Respuesta: A.** B inventa; C/D no resuelven.

## I. Guion oral de 5–8 minutos

“Voy a presentar el sistema de inventario de una panadería. Es una aplicación de escritorio en JavaFX y permite mantener productos en una tabla Oracle. El problema que resuelve es tener en un lugar las características y existencias de panes, pasteles y galletas, junto con acciones para crear, consultar, actualizar y eliminar productos.

El proyecto ya tenía las clases Pan y Pastel. Mi trabajo fue agregar Galleta sin reemplazar el diseño que existía. La clase abstracta Producto reúne los campos que todos comparten: el ID, si es vegano, la descripción, el stock y el precio. Pan, Pastel y Galleta heredan esos datos y cada uno aporta sus atributos específicos. Por eso el Controller puede manejar objetos de tipo Producto, aunque en ejecución cada elemento sea de una subclase concreta.

Galleta guarda el tipo, si es sin azúcar, cuántas unidades trae el paquete y su peso en gramos. El tipo se limita a Avena, Chocolate o Mantequilla; las unidades van de 1 a 100; el peso debe ser mayor que cero y no puede pasar de 5000 gramos. También se rechazan valores nulos donde no tienen sentido. Los setters lanzan IllegalArgumentException si se intenta crear un objeto incorrecto.

Hay dos niveles de validación. El Controller revisa el formulario antes de intentar guardar y puede marcar el campo y explicar cómo corregirlo. Después el modelo vuelve a comprobar sus reglas. Así, aunque en el futuro otra parte del programa construya una Galleta sin pasar por la pantalla, las reglas básicas siguen protegidas.

En la vista FXML se agregó una opción Galleta y un panel que solo aparece cuando se selecciona ese tipo. Ese panel incluye el ComboBox, el CheckBox y los campos para unidades y peso. Al cambiar el tipo, el Controller muestra el grupo de campos correspondiente. La selección de una fila sigue llenando el formulario y ahora también reconoce los tres subtipos.

La tabla se declara para Producto, no para cada subtipo por separado. Esto es posible por herencia y polimorfismo. Su columna de detalle distingue con instanceof si se trata de Pan, Pastel o Galleta y muestra la información propia. El nivel de stock se calcula al presentar la fila: menor que cinco es Crítico, menor que veinte es Bajo y el resto Normal. No existe como dato guardado en Oracle.

El recorrido de un registro empieza en FXML, que llama al método guardarProducto del Controller. El Controller valida y construye una Galleta. Luego llama a ProductoRepository. La implementación de Repository delega en ProductoDao, y ProductoDaoImpl arma un PreparedStatement con marcadores de pregunta. Los valores se asignan por índice, por eso el orden de las columnas y de los parámetros tiene que coincidir exactamente. ConexionDB obtiene URL, usuario y contraseña de la configuración local y abre la conexión JDBC. Oracle inserta el producto y genera su ID con la columna IDENTITY. El DAO recupera el identificador mediante getGeneratedKeys y el Controller vuelve a cargar la tabla.

En sentido de lectura, el DAO ejecuta un SELECT y recorre el ResultSet. El método mapearProducto mira la columna categoria y construye la clase correcta. La categoría es el discriminador: permite almacenar las tres clases en una sola tabla y luego recuperar el tipo original. El método asignarParametros resuelve la escritura en sentido contrario, revisando el subtipo con instanceof. El Repository mantiene separado al Controller de los detalles SQL y el DAO concentra las consultas.

También agregué “Consultar detalle por ID”. El usuario ingresa un ID, el Controller comprueba que sea un entero positivo y llama al Repository. No hay SQL en el Controller. Si el producto existe, formatearDetalle incluye los campos comunes y los específicos, y un Alert los presenta. Si no existe, se informa; si falla la base, se muestra un mensaje de error. La búsqueda anterior “Buscar en tabla” se mantiene como una acción separada que filtra y selecciona la fila.

Para la base de datos hay dos caminos. En una instalación nueva se ejecuta crear_tabla.sql, que crea el esquema y carga ejemplos de las tres categorías. Si ya hay una tabla con productos, se usa migracion_galleta.sql; esta agrega columnas si faltan y amplía las restricciones de categoría, evitando rehacer la tabla o tocar registros. El script está preparado, pero no pude probar su ejecución contra Oracle en vivo en esta sesión porque Docker no estaba disponible. Sí pude compilar el código y revisar la correspondencia de controles y eventos de FXML.

En resumen, la ampliación incorpora un nuevo producto de extremo a extremo, desde el formulario hasta Oracle, conserva las funciones anteriores y mantiene separadas las responsabilidades de vista, Controller, Repository, DAO, conexión y modelo.”

## J. Repaso final

**Resumen:** modelo Galleta, DAO polimórfico, FXML/formulario, validaciones, alerta por ID, scripts compatibles con instalaciones nuevas y existentes, documentación.

**Diez conceptos:** herencia; `super`; encapsulamiento; validación UI/modelo; Repository; DAO; PreparedStatement; ResultSet; discriminador `categoria`; Oracle IDENTITY y `getGeneratedKeys()`.

**Archivos/métodos:** `Galleta.java`; `ProductoController` (`configurarFormulario`, `configurarColumnas`, `guardarProducto`, `actualizarProducto`, `construirProducto`, `reglasDeNegocio`, `buscarProducto`, `consultarDetallePorId`, `formatearDetalle`); `ProductoDaoImpl` (`crearProducto`, `obtenerProductoPorId`, `actualizarProducto`, `eliminarProductoPorId`, `asignarParametros`, `mapearProducto`); FXML; scripts SQL.

**Último repaso:** explica FXML → Controller → Repository → DAO → ConexionDB → Oracle; distingue búsqueda de tabla y Alert; recuerda INSERT índices 1–13 y UPDATE 14 para ID; di que la compilación no equivale a CRUD real.
