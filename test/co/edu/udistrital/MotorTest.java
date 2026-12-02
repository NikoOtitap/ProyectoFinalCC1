/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package co.edu.udistrital;

import co.edu.udistrital.motor.Motor;
import co.edu.udistrital.motor.Resultado;
import co.edu.udistrital.persistencia.Persistencia;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author oliva
 */
public class MotorTest {

    private Path directorioTemporal;
    private Motor motor;

    @Before
    public void setUp() throws IOException {
        directorioTemporal = Files.createTempDirectory("avl_db_test_");
        motor = new Motor(new Persistencia(directorioTemporal));
    }

    @After
    public void tearDown() {
        if (directorioTemporal != null && Files.exists(directorioTemporal)) {
            try (Stream<Path> walk = Files.walk(directorioTemporal)) {
                walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (Exception ignored) {
                    }
                });
            } catch (Exception ignored) {
            }
        }
    }

    @Test
    public void testCrearTablaEInsertar() {
        Resultado r1 = motor.ejecutar("CREATE TABLE alumnos (id INT PRIMARY KEY, nombre TEXT, nota REAL);");
        assertTrue("La tabla debería crearse sin errores", r1.exitoso());

        Resultado r2 = motor.ejecutar("INSERT INTO alumnos VALUES (1, 'Ana', 4.5);");
        assertTrue("El primer insert debería ser exitoso", r2.exitoso());

        Resultado r3 = motor.ejecutar("INSERT INTO alumnos VALUES (1, 'Pedro', 3.0);");
        assertFalse("El sistema debe rechazar claves primarias duplicadas", r3.exitoso());
    }

    @Test
    public void testBusquedaIgualdadYPorRango() {
        motor.ejecutar("CREATE TABLE productos (id INT PRIMARY KEY, precio REAL);");
        motor.ejecutar("INSERT INTO productos VALUES (10, 50.0);");
        motor.ejecutar("INSERT INTO productos VALUES (20, 150.0);");
        motor.ejecutar("INSERT INTO productos VALUES (30, 300.0);");

        Resultado rIgualdad = motor.ejecutar("SELECT * FROM productos WHERE id = 20;");
        assertTrue(rIgualdad.exitoso());
        assertEquals("Debe encontrar exactamente 1 registro", 1, rIgualdad.filas().size());

        Resultado rRango = motor.ejecutar("SELECT * FROM productos WHERE id BETWEEN 10 AND 20;");
        assertTrue(rRango.exitoso());
        assertEquals("El rango debe incluir el 10 y el 20", 2, rRango.filas().size());
    }

    @Test
    public void testActualizarRegistros() {
        motor.ejecutar("CREATE TABLE usuarios (id INT PRIMARY KEY, edad INT);");
        motor.ejecutar("INSERT INTO usuarios VALUES (1, 20);");
        motor.ejecutar("INSERT INTO usuarios VALUES (2, 25);");

        Resultado rUpdate = motor.ejecutar("UPDATE usuarios SET edad = 30 WHERE id = 1;");
        assertTrue(rUpdate.exitoso());

        Resultado r1 = motor.ejecutar("SELECT * FROM usuarios WHERE id = 1;");
        assertEquals("La edad de id=1 debió actualizarse", 30, r1.filas().get(0).get("edad"));

        Resultado r2 = motor.ejecutar("SELECT * FROM usuarios WHERE id = 2;");
        assertEquals("La edad de id=2 NO debió alterarse", 25, r2.filas().get(0).get("edad"));
    }

    @Test
    public void testEliminarRegistros() {
        motor.ejecutar("CREATE TABLE cuentas (id INT PRIMARY KEY, saldo REAL);");
        motor.ejecutar("INSERT INTO cuentas VALUES (1, 100.0);");
        motor.ejecutar("INSERT INTO cuentas VALUES (2, 200.0);");

        Resultado rDelete = motor.ejecutar("DELETE FROM cuentas WHERE id = 1;");
        assertTrue(rDelete.exitoso());

        Resultado rSelect = motor.ejecutar("SELECT * FROM cuentas WHERE id = 1;");
        assertTrue("El registro eliminado no debe existir", rSelect.filas().isEmpty());

        Resultado rTotal = motor.ejecutar("SELECT * FROM cuentas;");
        assertEquals("Solo debe quedar 1 registro en la tabla", 1, rTotal.filas().size());
    }

    @Test
    public void testPersistenciaTrasReinicio() throws IOException {
        motor.ejecutar("CREATE TABLE inventario (id INT PRIMARY KEY, item TEXT);");
        motor.ejecutar("INSERT INTO inventario VALUES (99, 'Laptop');");

        Motor motorReiniciado = new Motor(new Persistencia(directorioTemporal));

        Resultado r = motorReiniciado.ejecutar("SELECT * FROM inventario WHERE id = 99;");
        
        assertTrue("La tabla debió recuperarse del disco", r.exitoso());
        assertEquals("El registro debe estar presente tras reiniciar", 1, r.filas().size());
        assertEquals("El dato recuperado debe ser correcto", "Laptop", r.filas().get(0).get("item"));
    }
}