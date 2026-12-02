/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.edu.udistrital;


import co.edu.udistrital.motor.Motor;
import co.edu.udistrital.motor.Resultado;
import co.edu.udistrital.persistencia.Persistencia;
import java.nio.file.Files;
import java.nio.file.Path;
/**
 *
 * @author oliva
 */
public class CargadorDatasets {

    private static final Path ARCHIVO = Path.of("data", "dataset_pequeno.txt");

    public static void main(String[] args) throws Exception {
        Motor motor = new Motor(new Persistencia(Path.of("datos")));

        for (String linea : Files.readAllLines(ARCHIVO)) {
            linea = linea.trim();
            if (linea.isEmpty() || linea.startsWith("#")) continue;

            Resultado r = motor.ejecutar(linea);
        }
        System.out.println("Listo");
    }
}
