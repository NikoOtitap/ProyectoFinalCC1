package co.edu.udistrital;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */


/**
 *
 * @author USER
 */


import co.edu.udistrital.motor.Motor;
import java.io.IOException;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import co.edu.udistrital.persistencia.Persistencia;
import co.edu.udistrital.vista.VentanaPrincipal;

public class App {

    public static void main(String[] args) {
                     
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException e) {
            
        }
        SwingUtilities.invokeLater(() -> {
            try {
                new VentanaPrincipal(new Motor(new Persistencia(Path.of("datos")))).setVisible(true);
            } catch (IOException ex) {
                Logger.getLogger(App.class.getName()).log(Level.SEVERE, null, ex);
            }
        });
    }
}
