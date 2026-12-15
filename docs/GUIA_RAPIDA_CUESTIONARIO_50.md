# Guía rápida — Cuestionario de Java (50 preguntas)

Repaso breve basado en el banco de preguntas y su clave de respuestas. Estudia primero los bloques y después tapa las respuestas de la sección 3.

## 1. Temas que se repiten

### Clases, acceso y objetos (preguntas 1–13)

- Una clase se declara dentro de un paquete con `package`; sus atributos suelen ser `private` para protegerlos.
- `private` permite acceso dentro de la misma clase; sin modificador, el acceso queda en el paquete; `protected` permite el acceso en el paquete y en subclases.
- Los métodos `get` leen y los `set` actualizan. Un setter también puede validar antes de guardar.
- `this` significa “este objeto”. Sirve para distinguir un atributo del parámetro con el mismo nombre:

```java
private String nombre;
public void setNombre(String nombre) {
    this.nombre = nombre; // atributo = parámetro
}
```

- `extends` expresa herencia. `super(...)` llama al constructor de la clase padre; `super.metodo()` llama una versión de la clase padre cuando el método fue sobrescrito.
- Una clase abstracta puede tener atributos y métodos, pero no se instancia directamente. Sus clases concretas deben implementar los métodos abstractos.
- Una interfaz define un contrato de métodos que su clase implementadora debe cumplir.

```java
interface UsuarioDAO { void insertar(Usuario usuario); }
class UsuarioDAOImpl implements UsuarioDAO {
    public void insertar(Usuario usuario) { /* guardar */ }
}
```

### Capas y recorrido MVC (preguntas 14–24)

- **FXML/Vista:** define los controles y la pantalla.
- **Controller:** recibe acciones de JavaFX, valida lo ingresado y coordina la respuesta visual.
- **Repository:** ofrece operaciones del negocio y delega al DAO.
- **DAO:** contiene la persistencia: SQL y acceso a la fuente de datos.
- **Model:** objetos del dominio, como `Estudiante` o `Guitarra`, que llevan la información entre capas.

Recorrido para guardar: **FXML → Controller → Repository → DAO → Oracle**. La respuesta o error vuelve hacia Controller, que informa al usuario. El SQL debe quedar únicamente en el DAO; Repository y DAO no deberían importar controles JavaFX. La interfaz DAO trabaja con tipos Java/modelo, no expone `Connection`, `ResultSet` ni `PreparedStatement`.

### CRUD, datos y dependencias (preguntas 25–36 y 49)

- CRUD significa **Create, Read, Update, Delete**: crear, leer, actualizar y eliminar. Listar es una lectura; cambiar un dato es actualizar.
- Una tabla relacional debe identificar cada fila con un ID único. Normalizar evita duplicaciones y permite encontrar, actualizar o borrar un registro sin ambigüedad.
- JDBC es la API Java para conectarse y ejecutar SQL. Para Oracle se agrega el driver JDBC correspondiente; las dependencias Maven se declaran en `pom.xml`.
- Gson convierte objetos Java a JSON y JSON a objetos. `java.io.File` (y lectores de archivos) permite acceder a archivos del disco.
- `ArrayList<T>` guarda una lista dinámica en memoria y el tipo genérico `T` limita qué objetos acepta:

```java
ArrayList<Profesor> profesores = new ArrayList<>();
profesores.add(new Profesor());
```

### Validación, errores y feedback (preguntas 37–41)

Valida antes de crear el objeto o dentro de sus setters. Sin validación, un objeto puede quedar inconsistente y causar errores después en Repository, DAO o interfaz. Si falla una operación, no se debe ocultar: DAO puede traducir el error técnico a una excepción propia y Controller capturarlo para mostrar un mensaje claro con `Label` o `Alert`.

### Herencia, polimorfismo y buenas prácticas (preguntas 42–50)

- No se puede hacer `new Usuario()` si `Usuario` es abstracta; sí se puede crear `new Estudiante()` o referirlo como `Usuario`.
- Una `ArrayList<Instrumento>` admite `Guitarra` y `Bateria` si ambas heredan de `Instrumento`.
- Una clase `implements` una interfaz debe implementar sus métodos o declararse abstracta.
- Al diseñar capas, SQL vive en DAO, Controller conoce JavaFX y el Model mantiene atributos privados con getters/setters validados.
- Si un parámetro y un atributo tienen el mismo nombre, `nombre = nombre` solo se refiere al parámetro; se necesita `this.nombre = nombre`.

## 2. Diferencias que conviene memorizar

| Capa | Recuerda esto | Evita esto |
|---|---|---|
| Controller | JavaFX, eventos, validación de entrada y feedback | SQL directo |
| Repository | Punto de acceso de la aplicación; delega en DAO | Componentes visuales y detalles JDBC |
| DAO | Consultas y persistencia; maneja errores técnicos | `Alert`, `TextField` y lógica de pantalla |

## 3. Clave de las 50 preguntas

| N.º | Correcta | Por qué |
|---:|:---:|---|
| 1 | A | Declara el paquete y una clase pública. |
| 2 | C | `private` encapsula los atributos. |
| 3 | B | Getters/setters permiten leer y modificar de forma controlada. |
| 4 | C | `private` limita el acceso a la propia clase. |
| 5 | C | `protected` cubre el paquete y las subclases. |
| 6 | B | Sin modificador, solo accede el mismo paquete. |
| 7 | C | Un setter asigna y puede validar el dato. |
| 8 | B | `this` identifica la instancia actual. |
| 9 | A | `super(...)` llama al constructor padre. |
| 10 | B | `super` permite invocar el método sobrescrito de la superclase. |
| 11 | B | Una clase abstracta no se instancia directamente. |
| 12 | A | Las clases concretas implementan el método abstracto. |
| 13 | B | Una interfaz define un contrato. |
| 14 | C | En el patrón del curso, Repository y DAO se definen como interfaces antes de implementarlos. |
| 15 | A | El DAO usa tipos Java/modelo, no tipos JDBC en su contrato. |
| 16 | B | El flujo correcto empieza en la vista y baja hasta DAO. |
| 17 | C | FXML define la estructura visual. |
| 18 | A | Controller es quien importa los componentes JavaFX. |
| 19 | B | Desacoplar capas facilita reutilizar y cambiar la interfaz. |
| 20 | B | Las capas transportan objetos del modelo. |
| 21 | B | La validación de negocio se hace en Controller o Repository, según la regla del curso, no en DAO. |
| 22 | C | DAO se encarga de persistencia y consultas. |
| 23 | C | El SQL se mantiene dentro de la implementación DAO. |
| 24 | B | Excepciones propias evitan filtrar detalles SQL a otras capas. |
| 25 | B | CRUD = Create, Read, Update, Delete. |
| 26 | B | Listar herramientas es leer (Read). |
| 27 | C | Modificar un dato existente es Update. |
| 28 | B | Un identificador único permite distinguir cada fila. |
| 29 | B | Normalizar reduce duplicación y permite operar sobre una fila específica. |
| 30 | B | JDBC conecta Java con bases relacionales y ejecuta SQL. |
| 31 | C | El driver `ojdbc` conecta con Oracle SQL. |
| 32 | B | Maven declara dependencias en `pom.xml`. |
| 33 | B | Gson serializa y deserializa JSON. |
| 34 | A | `java.io.File` representa/accede a una ruta de archivo. |
| 35 | A | `ArrayList` administra una lista dinámica en memoria. |
| 36 | A | La sintaxis genérica correcta es `ArrayList<Profesor>`. |
| 37 | B | Validar antes de crear o al asignar evita objetos inválidos. |
| 38 | B | Sin validación puede quedar un objeto inconsistente. |
| 39 | C | Se informa el problema claramente; no se oculta ni se congela la pantalla. |
| 40 | B | `Label` y `Alert` son componentes para comunicar feedback. |
| 41 | B | DAO lanza excepción propia; Controller la captura y presenta el mensaje. |
| 42 | C | No se puede instanciar una clase abstracta con `new`. |
| 43 | B | Herencia permite guardar subtipos bajo el padre; eso es polimorfismo. |
| 44 | B | O faltan implementaciones y no compila, o la clase también debe ser abstracta. |
| 45 | B | El contrato DAO retorna objetos de dominio y una excepción de persistencia, no JDBC ni UI. |
| 46 | B | Escribir SQL en Repository rompe el aislamiento: SQL corresponde a DAO. |
| 47 | B | DAO debe permanecer desacoplado de JavaFX; Controller presenta el Alert. |
| 48 | B | Sin `this`, el parámetro se asigna a sí mismo y el atributo no cambia. |
| 49 | B | File accede al disco, Gson interpreta JSON y ArrayList conserva objetos en memoria. |
| 50 | B | Resume encapsulación, herencia, interfaces, SQL aislado y feedback JavaFX. |

## 4. Conceptos para memorizar en 1 minuto

1. `private` protege; getters leen; setters modifican y pueden validar.
2. `this` es el objeto actual; `super` se refiere a la clase padre.
3. `extends` hereda; `implements` cumple una interfaz.
4. Una abstracta no se instancia; una interfaz es un contrato.
5. Controller: JavaFX; Repository: delega; DAO: SQL/persistencia.
6. Flujo: FXML → Controller → Repository → DAO → Oracle.
7. CRUD = crear, leer, actualizar, eliminar.
8. JDBC conecta con la base; `ojdbc` es el driver Oracle.
9. `pom.xml` declara dependencias; Gson trabaja con JSON; File con el disco.
10. `ArrayList<T>` guarda una lista dinámica del tipo indicado.
11. Validar evita objetos inválidos; errores claros se muestran con Label o Alert.
12. Un ID único identifica cada registro sin ambigüedad.

## 5. Mini simulacro

Responde antes de mirar la clave. Todas las preguntas repasan ideas incluidas en el cuestionario.

**1.** Dentro de `setPrecio(double precio)`, ¿qué guarda el parámetro en el campo?
A) `precio = this.precio;`  B) `this.precio = precio;`  C) `super.precio();`  D) `private precio;`

**2.** ¿Quién debería ejecutar `SELECT` según la arquitectura del cuestionario?
A) FXML  B) Controller  C) DAO  D) Alert

**3.** `Usuario` es abstracta. ¿Cuál puede instanciarse?
A) `new Usuario()`  B) `new Estudiante()` si Estudiante es concreta  C) `new abstract Usuario()`  D) Ninguna subclase

**4.** ¿Qué método responde a la operación Read de CRUD?
A) Crear  B) Listar  C) Modificar  D) Eliminar

**5.** ¿Qué devuelve normalmente el DAO al consultar un Profesor?
A) Un TextField  B) Un objeto del modelo  C) Un FXML  D) Una ventana Stage

**6.** Si una clase implementa una interfaz y no implementa sus métodos, ¿qué sucede?
A) Se implementan solos  B) Error de compilación, salvo que la clase sea abstracta  C) Se vuelven privados  D) Se convierten a SQL

**7.** ¿Cuál es el recorrido correcto de una acción de la vista?
A) DAO → Repository → Controller → FXML  B) FXML → Controller → Repository → DAO  C) Repository → FXML → DAO  D) Model → FXML → Oracle

**8.** ¿Qué combinación procesa JSON desde disco y guarda una lista en memoria?
A) Alert + JDBC + Label  B) File + Gson + ArrayList  C) FXML + super + DAO  D) ResultSet + Scene + Maven

**9.** ¿Por qué usar un ID único en la tabla?
A) Para ordenar imports  B) Para reconocer y operar una fila sin ambigüedad  C) Para reemplazar Java  D) Para evitar interfaces

**10.** ¿Quién captura una excepción del DAO y muestra un Alert?
A) El DAO  B) El Controller  C) La tabla Oracle  D) `pom.xml`

**Clave:** 1-B, 2-C, 3-B, 4-B, 5-B, 6-B, 7-B, 8-B, 9-B, 10-B.
