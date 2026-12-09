# FotoLumen — Sistema de Registro de Clientes y Reservas Fotográficas

---
##  1. Descripción general del proyecto
FotoLumen es una aplicación de escritorio desarrollada para gestionar las operaciones de un estudio fotográfico, la cual busca solucionar problemáticas asociadas al registro manual, como la duplicación de códigos, los errores en el cálculo de cobros y las dificultades para organizar y realizar seguimiento de las reservas a través de este sistema con interfaz gráfica y persistencia de datos en MySQL. Reemplazando así las plantillas usadas para registrar clientes y reservas.
La aplicación permite:
- Gestión de clientes: registrar, consultar, editar y eliminar información de los clientes.
- Gestión de reservas: administrar solicitudes vinculadas a un cliente, incluyendo las funciones de registrar, consultar, editar, eliminar, buscar y validar, diferenciando  uno de dos tipos de servicios fotográficos:
  * Retrato: sesiones fotográficas de persona/as.
  * Producto: servicios de fotografía de productos.
- Cálculo automático de costos: determinar el valor total de cada reserva según el tipo de servicio y sus características.
- Seguimiento de reservas: administrar sus estados, permitiendo distinguir entre pendientes, en proceso y finalizadas.
  
El sistema genera automáticamente códigos únicos para identificar los registros:
- Clientes: ENT-0001.
- Reservas: FOT-0001.
---
## 2. Tecnologías utilizadas
| Tecnología              | Versión           | Uso                                                                   |
|-------------------------|-------------------|-----------------------------------------------------------------------|
| Java (JDK)              | 21                | Lenguaje de programación.                                             |
| JavaFX                  | 21.0.5            | Desarrollo de la interfaz gráfica.                                    |
|FXML       | —| Estructuración de las vistas de la aplicación.                        |
| CSS          | — | Personalización visual de las interfaces y tablas.                    |
| MySQL | 9.7.4     | Gestión y almacenamiento de datos.                                    |
| MySQL Connector/J | 9.5.0 | Conexión entre Java y MySQL mediante JDBC.                            |
| Intellij IDEA| 25.0.3 | Entorno de desarrollo integrado (IDE) utilizado como editor de código. |
| Maven | 3.9.16 | estión de dependencias del proyecto|

--- 
## 3. Instalación, configuración y ejecución
### 3.1 Requisitos previos
Antes de ejecutar el proyecto, es necesario contar con las siguientes herramientas instaladas:
- Java Development Kit (JDK) 21.
- Apache Maven 3.9 o superior.
- MySQL Server 8.0.16 o superior o una herramienta de administración similar.
- Un entorno de desarrollo compatible con proyectos Maven, como IntelliJ IDEA(incluye Maven; solo se requiere Apache Maven 3.9 o superior si se desea ejecutar desde la terminal).

### 3.2 Clonar el repositorio
Clonar el repositorio desde GitHub:
```bash
git clone https://github.com/patascxnpalta/Examen-Final---Desarrollo-Orientado-a-Objetos.git
cd Examen-Final---Desarrollo-Orientado-a-Objetos
```

### 3.3 Crear la base de datos

Ejecuta el script SQL de la sección 5 en tu cliente MySQL (línea de comandos, Workbench o el panel *Database* de IntelliJ):

```bash
mysql -u root -p < script_bd.sql
```

Esto crea la base de datos `reserva_fotos`, sus tablas y el usuario de conexión usado por la aplicación.

### 3.4 Configurar la conexión

Los parámetros de conexión se definen en
`src/main/java/cl/duoc/fotolumen/conexion/ConexionBD.java`:

```java
private static final String URL    = "jdbc:mysql://localhost:3306/reserva_fotos";
private static final String USUARIO = "alumno_java2";
private static final String CLAVE   = "TU_CLAVE_DE_MYSQL";
```

Ajusta `URL`, `USUARIO` y `CLAVE` si tu entorno MySQL utiliza otro host, puerto o credenciales.

### 3.5 Ejecutar la aplicación

```bash
# Compilar y ejecutar con el plugin de JavaFX
mvn clean javafx:run
```

La clase principal es `cl.duoc.fotolumen.App` (punto de entrada alternativo: `cl.duoc.fotolumen.Launcher`). Al iniciar se abre la ventana **"FotoLumen - Registro de clientes y reservas"**, desde la cual se accede a la gestión de clientes y de reservas.

> El proyecto compila con *preview features* de Java 21 (`--enable-preview`), ya configurado en el `pom.xml`.

---

## 4. Modelo Entidad-Relación (MER normalizado)
El modelo de datos de FotoLumen está formado por dos entidades, `CLIENTE` y `RESERVA_FOTO`, relacionadas de uno a muchos. El siguiente diagrama corresponde al modelo entidad-relación normalizado de la aplicación:

![Modelo MER normalizado de FotoLumen](MER_normalizado.jpg)

**Entidades y claves (según el diagrama):**

- **CLIENTE** — `id_cliente` (PK, `INT`, autoincremental), `codigo` (UNIQUE, `VARCHAR(8)`, permite `NULL` por modificación posterior), `nombre` y `correo` (`VARCHAR(50)`, obligatorios). Restricciones: `pk_cliente`, `uq_cliente_codigo`, `ck_cliente_nombre` (no permite nombres vacíos) y `ck_cliente_correo` (valida el formato del correo).


- **RESERVA_FOTO** — `id_reserva` (PK, `INT`, autoincremental), `codigo` (UNIQUE, `VARCHAR(8)`, obligatorio), `id_cliente` (FK, `INT`, obligatorio), `tipo_reserva` (`VARCHAR(20)`, obligatorio), `cantidad_sesiones` (`INT`, obligatorio), `cantidad_personas` (`INT`, opcional), `fondo` (`VARCHAR(20)`, opcional), `escala` y `edicion` (`VARCHAR(20)`, opcionales), y `estado` (`VARCHAR(30)`, obligatorio).

  Restricciones: clave primaria de `id_reserva`, unicidad de `codigo`, clave foránea hacia `cliente(id_cliente)`, `ck_tipo_reserva` (solo permite Retrato o Producto), `ck_sesiones` (cantidad mayor que cero), `ck_personas` (entre 1 y 500 cuando tiene valor), `ck_fondo` (Simple o Especial), `ck_escala` (Pequeña o Grande), `ck_edicion` (Básica o Avanzada) y `ck_atributos_tipo` (controla que cada subtipo utilice únicamente sus atributos correspondientes).


- **Relación:** `CLIENTE` **1 : N** `RESERVA_FOTO` — un cliente puede tener varias reservas (regla de negocio: máximo 5) y cada reserva pertenece a un único cliente. La relación se implementa mediante la clave foránea `id_cliente` de `reserva_foto`, que referencia a `cliente.id_cliente`.

---
## 5. Script de creación de la base de datos

Reproduce las dos tablas del diagrama de la sección 4: `CLIENTE` y `RESERVA_FOTO`, utilizando un diseño de tabla única para las reservas, con `tipo_reserva` como discriminador y los atributos propios de cada subtipo como columnas opcionales. Se mantienen las columnas y restricciones implementadas en el SQL de MySQL, respetando los tipos de datos y la obligatoriedad (`NOT NULL` o `NULL`) definidos.

```sql
-- Consultar información de la conexión
SELECT CURRENT_USER() AS usuario_autenticado,
       USER() AS usuario_sesion,
       VERSION() AS version_mysql,
       @@port AS puerto;

-- Crear base de datos
CREATE DATABASE IF NOT EXISTS reserva_fotos
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Crear usuario de conexión
CREATE USER IF NOT EXISTS 'alumno_java2'@'localhost'
IDENTIFIED BY 'TU_CLAVE_DE_MYSQL';

-- Asignar permisos al usuario
GRANT SELECT, INSERT, UPDATE, DELETE
      ON reserva_fotos.*
        TO 'alumno_java2'@'localhost';

SHOW GRANTS FOR 'alumno_java2'@'localhost';

-- Seleccionar base de datos
USE reserva_fotos;
SELECT CURRENT_USER(), DATABASE();

-- Creación de la tabla CLIENTE
CREATE TABLE IF NOT EXISTS cliente (
  id_cliente INT NOT NULL AUTO_INCREMENT,
  codigo VARCHAR(8) NOT NULL,
  nombre VARCHAR(50) NOT NULL,
  correo VARCHAR(50) NOT NULL,

  CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
  CONSTRAINT uq_cliente_codigo UNIQUE (codigo),
  CONSTRAINT ck_cliente_nombre
  CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
  CONSTRAINT ck_cliente_correo
  CHECK (correo REGEXP '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+[.][A-Za-z]{2,}$')
  );

DESCRIBE cliente;
SHOW CREATE TABLE cliente;

-- Modificar codigo para permitir NULL
ALTER TABLE cliente
  MODIFY codigo VARCHAR(8) NULL;

-- Consultar registros de CLIENTE
SELECT * FROM cliente;

SELECT codigo, nombre, correo
FROM cliente
ORDER BY codigo;

-- Creación de la tabla RESERVA_FOTO
CREATE TABLE IF NOT EXISTS reserva_foto (
  id_reserva INT AUTO_INCREMENT PRIMARY KEY,
  codigo VARCHAR(8) NOT NULL UNIQUE,
  id_cliente INT NOT NULL,

  tipo_reserva VARCHAR(20) NOT NULL,
  cantidad_sesiones INT NOT NULL,

  cantidad_personas INT NULL,
  fondo VARCHAR(20) NULL,

  escala VARCHAR(20) NULL,
  edicion VARCHAR(20) NULL,

  estado VARCHAR(30) NOT NULL,

  FOREIGN KEY (id_cliente)
  REFERENCES cliente(id_cliente),

  CONSTRAINT ck_tipo_reserva
  CHECK (tipo_reserva IN ('Retrato', 'Producto')),

  CONSTRAINT ck_sesiones
  CHECK (cantidad_sesiones > 0),

  CONSTRAINT ck_personas
  CHECK (cantidad_personas IS NULL OR cantidad_personas BETWEEN 1 AND 500),

  CONSTRAINT ck_fondo
  CHECK (fondo IS NULL OR fondo IN ('Simple', 'Especial')),

  CONSTRAINT ck_escala
  CHECK (escala IS NULL OR escala IN ('Pequeña', 'Grande')),

  CONSTRAINT ck_edicion
  CHECK (edicion IS NULL OR edicion IN ('Básica', 'Avanzada'))
  );

-- Restricción para validar los atributos según el tipo de reserva
ALTER TABLE reserva_foto
  ADD CONSTRAINT ck_atributos_tipo
    CHECK (
      (
        tipo_reserva = 'Retrato'
          AND cantidad_personas BETWEEN 1 AND 500
          AND fondo IN ('Simple', 'Especial')
          AND escala IS NULL
          AND edicion IS NULL
        ) OR (
        tipo_reserva = 'Producto'
          AND cantidad_personas IS NULL
          AND fondo IS NULL
          AND escala IN ('Pequeña', 'Grande')
          AND edicion IN ('Básica', 'Avanzada')
        )
      );

-- Consultar registros y estructura de RESERVA_FOTO
SELECT * FROM reserva_foto;
DESCRIBE reserva_foto;
```

> **Nota sobre los tipos de datos:** el MER utiliza `NUMBER` y `VARCHAR2`, mientras que la implementación utiliza sus equivalentes en MySQL: `INT` y `VARCHAR`.

### 5.2 Nota para ejecutar el código entregado

El esquema implementado presenta algunas diferencias respecto de la representación del MER:

- **Clave foránea:** en el MER aparece como `CLIENTE_id_cliente`, mientras que en MySQL se implementa como `id_cliente`, haciendo referencia a `cliente(id_cliente)`.
- **Código del cliente:** inicialmente se declara como `VARCHAR(8) NOT NULL`, pero posteriormente se modifica mediante `ALTER TABLE` para permitir `NULL`. Esto permite que la aplicación inserte primero el cliente y genere su código `ENT-####` mediante un `UPDATE`.
- **Restricciones:** además de las claves primarias, únicas y foráneas, se incorporan restricciones `CHECK` para validar los datos del cliente y las reservas, incluyendo la correspondencia entre los atributos de cada subtipo.
- **Costo de la reserva:** No se incorpora una columna `costo_reserva` en la base de datos, ya que el valor se calcula automáticamente mediante el método `calcularValor()` de las clases del modelo, considerando el tipo de reserva y sus características. Por lo tanto, el costo se obtiene a partir de la lógica de negocio y no necesita almacenarse como un dato independiente.
- **Usuario y permisos de conexión:** se crea el usuario alumno_java2 para establecer la conexión entre la aplicación y MySQL. Se le asignan los permisos SELECT, INSERT, UPDATE y DELETE exclusivamente sobre la base de datos reserva_fotos, necesarios para realizar las operaciones de consulta y modificación de registros.
---
## 6. Principales funcionalidades implementadas
### Gestión de clientes
- **Registrar cliente**: alta con nombre y correo; el sistema genera automáticamente el código con formato `ENT-0001` a partir del ID autoincremental.
- **Listar** todos los clientes en una tabla.
- **Buscar y filtrar** clientes en tiempo real.
- **Editar** nombre y correo de un cliente existente.
- **Eliminar** cliente, con **confirmación** previa y bloqueo si el cliente tiene reservas asociadas (integridad referencial).

### Gestión de reservas
- **Crear reserva** de tipo *Retrato* o *Producto*; el código `FOT-0001` se genera automáticamente.
- **Listar, buscar y filtrar** reservas por distintos campos.
- **Editar** los datos de una reserva existente.
- **Eliminar** reserva.
- **Avanzar estado** de forma secuencial: *Pendiente → En proceso → Finalizada*, sin permitir retroceder ni saltar estados.
- **Límite de negocio**: un cliente no puede superar las **5 reservas** registradas.
- **Cálculo automático del valor** (polimorfismo):
    - *Retrato* = `sesiones × personas × tarifa_fondo` (fondo especial = $150, simple = $50).
    - *Producto* = `sesiones × (tarifa_escala + recargo_edición)` (escala grande = $3.500, pequeña = $2.000; edición avanzada = +$500).

### Validaciones de datos (encapsuladas en el modelo)
- Código de cliente `ENT-####` y de reserva `FOT-####` validados por expresión regular.
- Correo con formato válido obligatorio.
- Rangos: sesiones entre 1 y 100; personas entre 1 y 500.
- Valores de dominio controlados para fondo, escala, edición y estado.

---
## 7. Arquitectura y estructura del proyecto
El proyecto sigue una **arquitectura por capas** con separación de responsabilidades, apoyada en los patrones **DAO** (abstracción del acceso a datos mediante interfaces e implementación MySQL) y **Repository** (punto de entrada que concentra las reglas de negocio de persistencia).

```
Vista (FXML + CSS)
      │
Controladores (JavaFX)  ── MainController, ClientesController, ReservasController
      │
Repository              ── reglas de negocio (límite de reservas, avance de estado)
      │
DAO (interfaz + MySQL)  ── ClienteDao/ReservaDAO  →  ClienteMySQLDAO/ReservaMySQLDAO
      │
Conexión JDBC           ── ConexionBD
      │
Base de datos MySQL
```

### Capas y clases

- **`model`** — Entidades y lógica de dominio:
    - `ReservaFoto` (clase abstracta base), `Retrato` y `Producto` (subtipos), `Cliente`.
    - `Resumible` (interfaz con `obtenerResumen()`), implementada por los subtipos.
- **`dao`** — Acceso a datos:
    - Interfaces `ClienteDao`, `ReservaDAO`.
    - Implementaciones `ClienteMySQLDAO`, `ReservaMySQLDAO` (JDBC + `PreparedStatement`, transacciones).
    - `PersistenciaException` (excepción *checked* propia de la capa).
- **`repository`** — `ClienteRepository`, `ReservaRepository`: orquestan el DAO y aplican reglas de negocio.
- **`controller`** — `MainController`, `ClientesController`, `ReservasController`: manejan la interacción con las vistas FXML.
- **`conexion`** — `ConexionBD`: fábrica centralizada de conexiones JDBC.
- **`App` / `Launcher`** — Punto de arranque de la aplicación JavaFX.

### Árbol de directorios

```
FotoLumen/
├── .gitignore
├── MER_normalizado.jpg
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/cl/duoc/fotolumen/
        │   ├── App.java
        │   ├── Launcher.java
        │   ├── conexion/
        │   │   └── ConexionBD.java
        │   ├── model/
        │   │   ├── ReservaFoto.java
        │   │   ├── Retrato.java
        │   │   ├── Producto.java
        │   │   ├── Cliente.java
        │   │   └── Resumible.java
        │   ├── dao/
        │   │   ├── ClienteDao.java
        │   │   ├── ReservaDAO.java
        │   │   ├── ClienteMySQLDAO.java
        │   │   ├── ReservaMySQLDAO.java
        │   │   └── PersistenciaException.java
        │   ├── repository/
        │   │   ├── ClienteRepository.java
        │   │   └── ReservaRepository.java
        │   └── controller/
        │       ├── MainController.java
        │       ├── ClientesController.java
        │       └── ReservasController.java
        └── resources/
            ├── main-view.fxml
            ├── clientes-view.fxml
            ├── reservas-view.fxml
            ├── estiloTablaCliente.css
            ├── estiloTablaReserva.css
            └── images/
```
---
## Autoría

Proyecto académico — **Examen Final, Desarrollo Orientado a Objetos**, Duoc UC.

### Integrantes:
#### LUCIANO ANTONIO ANDRADE LEON.
#### JOSEFINA ISIDORA VÁSQUEZ GUZMÁN.


### Docente:
#### ARTURO ALEX VARGAS REYES.
