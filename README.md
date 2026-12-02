# Motor y Gestor de Bases de Datos con Árbol AVL

## Descripción del Proyecto

Este proyecto consiste en un motor de bases de datos relacional desarrollado en Java. Su principal característica es el uso interno de un Árbol AVL (árbol binario autobalanceado) para la indexación de la clave primaria, lo que garantiza que las operaciones de búsqueda, inserción y eliminación se realicen en un tiempo de complejidad O(log n).

El sistema permite la definición de esquemas, manipulación de datos (CRUD completo) y almacenamiento persistente en disco. Cuenta con una interfaz de línea de comandos (CLI) mediante un intérprete tipo SQL, y una interfaz gráfica (GUI) básica construida con Swing para facilitar la visualización de los datos.

## Tecnologías y Arquitectura

*   **Lenguaje:** Java (JDK 11 o superior).
*   **Estructuras de Datos:** Árbol AVL implementado desde cero (sin librerías externas).
*   **Persistencia:** Archivos de texto plano con escritura atómica para evitar corrupción de datos.
*   **Interfaz Gráfica:** Java Swing.
*   **Pruebas Unitarias:** JUnit 4 y Hamcrest.
*   **Entorno de Desarrollo:** NetBeans (Gestión de proyecto con Ant).

## Estructura del Repositorio

    ProyectoFinalCCI/
    ├── src/co/edu/udistrital/
    │   ├── App.java                  # Punto de entrada principal (GUI)
    │   ├── CargadorDatasets.java     # Script para carga masiva de datos
    │   ├── indice/
    │   │   ├── ArbolAVL.java         # Lógica del árbol autobalanceado
    │   │   ├── ComponenteArbol.java  # Interfaz de operaciones del árbol
    │   │   └── Nodo.java             # Nodo del árbol y rotaciones
    │   ├── motor/
    │   │   ├── Motor.java            # Orquestador central (API interna)
    │   │   └── Resultado.java        # Objeto de transferencia de resultados
    │   ├── parser/
    │   │   ├── Actualizar.java       # Instrucción UPDATE
    │   │   ├── Condicion.java        # Modelo de condiciones WHERE
    │   │   ├── CrearTabla.java       # Instrucción CREATE TABLE
    │   │   ├── Eliminar.java         # Instrucción DELETE
    │   │   ├── EliminarTabla.java    # Instrucción DROP TABLE
    │   │   ├── Insertar.java         # Instrucción INSERT
    │   │   ├── Instruccion.java      # Interfaz base para comandos
    │   │   ├── MostrarTablas.java    # Instrucción SHOW TABLES
    │   │   ├── Parser.java           # Analizador sintáctico
    │   │   ├── Salir.java            # Instrucción EXIT
    │   │   ├── Seleccionar.java      # Instrucción SELECT
    │   │   └── Tokenizador.java      # Analizador léxico
    │   ├── persistencia/
    │   │   └── Persistencia.java     # Gestión de archivos y escritura atómica
    │   ├── tablas/
    │   │   ├── Elemento.java         # Entidad de registro (fila)
    │   │   └── Tabla.java            # Modelo de tabla (esquema + árbol)
    │   └── vista/
    │       └── VentanaPrincipal.java # Interfaz Gráfica de Usuario (Swing)
    ├── test/co/edu/udistrital/
    │   └── MotorTest.java            # Suite de pruebas unitarias
    ├── data/                         # Archivos de texto con datasets
    ├── datos/                        # Directorio de persistencia (en ejecución)
    ├── build.xml                     # Configuración de Ant (NetBeans)
    └── README.md

## Requisitos y Ejecución

### Requisitos previos
*   Tener instalado Java JDK (versión 11 o superior).
*   Tener instalado NetBeans IDE (recomendado para ejecutar el proyecto con Ant).

### Pasos para ejecutar
1. Clonar o descargar este repositorio.
2. Abrir el proyecto en NetBeans (File -> Open Project).
3. Ejecutar el proyecto presionando F6 o haciendo clic derecho en el proyecto y seleccionando Run.
4. Se abrirá automáticamente la Interfaz Gráfica (GUI). Los datos se guardarán en la carpeta datos/ en la raíz del proyecto.

### Carga de Datasets (Opcional)
Para cargar un conjunto de datos de prueba predefinido:
1. Abrir el archivo CargadorDatasets.java.
2. Hacer clic derecho sobre el archivo y seleccionar Run File.
3. El sistema leerá el archivo data/dataset_pequeno.txt y ejecutará los comandos INSERT en la base de datos automáticamente.

## Comandos Soportados (Sintaxis SQL-like)

El motor incluye un intérprete que acepta los siguientes comandos (los cuales pueden ser probados en la caja de texto de la GUI):

### Gestión de Esquemas
*   **Crear una tabla:** La primera columna debe ser INT PRIMARY KEY.

    CREATE TABLE productos (id INT PRIMARY KEY, nombre TEXT, precio REAL, activo BOOLEAN);

*   **Eliminar una tabla:**

    DROP TABLE productos;

*   **Listar todas las tablas:**

    SHOW TABLES;

### Manipulación de Datos (CRUD)
*   **Insertar registros:**

    INSERT INTO productos VALUES (1, 'Laptop', 1500.50, true);

*   **Consultar registros (Búsqueda por igualdad):**

    SELECT * FROM productos WHERE id = 1;

*   **Consultar registros (Búsqueda por rango usando el Árbol AVL):**

    SELECT * FROM productos WHERE id BETWEEN 10 AND 20;

*   **Actualizar registros (Requiere WHERE):**

    UPDATE productos SET precio = 1400.00 WHERE id = 1;

*   **Eliminar registros (Requiere WHERE):**

    DELETE FROM productos WHERE id = 1;

*   **Salir de la aplicación:**

    EXIT;

## Pruebas Unitarias

El proyecto cuenta con una suite de pruebas unitarias (MotorTest.java) que valida el correcto funcionamiento de las operaciones CRUD, las restricciones de clave primaria y la persistencia tras reiniciar el sistema.

Para ejecutar las pruebas en NetBeans:
1. Verificar que las librerías JUnit 4.13.2 y Hamcrest 1.3 estén agregadas en Test Libraries.
2. Hacer clic derecho sobre el archivo MotorTest.java en la carpeta Test Packages.
3. Seleccionar la opción Test File.
4. NetBeans mostrará una ventana con los resultados (las 5 pruebas deben finalizar en verde).

## Autores
*   Nicolas Olivares Chica -  20251020008
*   Cristhian David Pulecio Herrera - 20242020002

Proyecto desarrollado para la asignatura de Ciencias de la Computacion I - Universidad Distrital Francisco José de Caldas.