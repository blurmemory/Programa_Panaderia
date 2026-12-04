# Enunciado de trabajo: Mantenedor de Panadería y Pastelería (Caso 6)

Panadería de barrio que controla su inventario diario.

## Modelo
- **Producto** (clase abstracta): ID (Long), Vegano (Boolean), Descripción (String), Stock (numérico), Precio (Double).
- **Pan** extends Producto: Es integral (Boolean), Tipo de pan (String: Marraqueta, Hallulla, Molde).
- **Pastel** extends Producto: Lleva relleno (Boolean), Sabor (String: Chocolate, Vainilla, Frutilla).

## Campo calculado
Columna **Nivel de Stock** en la TableView (no se persiste): stock < 5 → `Crítico`, stock < 20 → `Bajo`, en otro caso `Normal`.

## Reglas del proyecto
- Java + Maven + JavaFX (vista en FXML). Oracle con driver ojdbc (Docker).
- Campos String con opciones → ComboBox, validados contra la lista de opciones.
- Validar todos los campos, en el formulario y en el modelo (setters).
- CRUD completo: crear, actualizar, eliminar por ID, listar y mostrar por ID.
- DB: script que cree la tabla que persista todas las subclases.
- MVC: Model, View, Controller, Repository + interfaz, DAO + interfaz, clase de conexión y excepción custom.
- Formulario con ComboBox, Label, TextField, Button, Alert y CheckBox.
- TableView que lista la superclase `Producto`:
  - Click en un ítem → carga el formulario.
  - Se activa **Eliminar** (pide confirmación).
  - Se activa **Actualizar** (pide confirmación).

## Estructura de paquetes (misma del proyecto de referencia)
```
com.duoc.panaderia
├── PanaderiaApplication.java   (extends Application)
├── Launcher.java               (main → Application.launch)
├── module-info.java
├── model/        Producto.java, Pan.java, Pastel.java
├── database/     ConexionDB.java
├── dao/          ProductoDao.java, ProductoDaoImpl.java, ProductoDaoException.java (RuntimeException)
├── repository/   ProductoRepository.java, ProductoRepositoryImpl.java (delega al DAO)
├── controller/   ProductoController.java
└── resources/com/duoc/panaderia/producto-view.fxml
```

## Base de datos
Tabla `productos` (ver `sql/crear_tabla.sql`). La columna `categoria` ('pan' | 'pastel') actúa de discriminador;
los campos de la subclase contraria quedan en `FALSE` / `NULL`.
