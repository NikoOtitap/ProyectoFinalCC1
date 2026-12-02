/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.edu.udistrital.vista;

/**
 *
 * @author USER
 */

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import java.awt.event.KeyEvent;
import co.edu.udistrital.motor.Motor;
import co.edu.udistrital.motor.Resultado;

public class VentanaPrincipal extends JFrame {

    private final Motor motor;

    private final DefaultListModel<String> modeloTablas = new DefaultListModel<>();
    private final JList<String> listaTablas = new JList<>(modeloTablas);

    private final DefaultTableModel modeloDatos = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;                       // la tabla es solo de lectura
        }
    };
    private final JTable tablaDatos = new JTable(modeloDatos);

    private final JLabel titulo = new JLabel("Seleccione una tabla");
    private final JTextField campoComando = new JTextField();
    private final JButton botonEjecutar = new JButton("Ejecutar");
    private final JLabel estado = new JLabel(" ");

    private final List<String> historial = new ArrayList<>();
    private int posicionHistorial = 0;
    private boolean actualizandoLista = false;

    public VentanaPrincipal(Motor motor) {
        this.motor = motor;
        construirInterfaz();
        refrescarLista();
    }


    private void construirInterfaz() {
        setTitle("Gestor de Bases de Datos - Árbol AVL");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));


        listaTablas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaTablas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !actualizandoLista) {
                mostrarTabla(listaTablas.getSelectedValue());
            }
        });
        JScrollPane panelLista = new JScrollPane(listaTablas);
        panelLista.setBorder(BorderFactory.createTitledBorder("Tablas"));
        panelLista.setPreferredSize(new Dimension(180, 0));
        add(panelLista, BorderLayout.WEST);

 
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 14f));
        tablaDatos.setFillsViewportHeight(true);
        JPanel centro = new JPanel(new BorderLayout(4, 4));
        centro.add(titulo, BorderLayout.NORTH);
        centro.add(new JScrollPane(tablaDatos), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);


        campoComando.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        JPanel filaComando = new JPanel(new BorderLayout(6, 6));
        filaComando.add(new JLabel("Comando:"), BorderLayout.WEST);
        filaComando.add(campoComando, BorderLayout.CENTER);
        filaComando.add(botonEjecutar, BorderLayout.EAST);

        JPanel sur = new JPanel(new BorderLayout(4, 4));
        sur.add(filaComando, BorderLayout.NORTH);
        sur.add(estado, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);

 
        botonEjecutar.addActionListener(e -> ejecutarComando());
        campoComando.addActionListener(e -> ejecutarComando());      
        campoComando.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                navegarHistorial(e.getKeyCode());
            }
        });
    }


    private void ejecutarComando() {
        String comando = campoComando.getText().trim();
        if (comando.isEmpty()) {
            return;
        }
        historial.add(comando);
        posicionHistorial = historial.size();
        campoComando.setText("");

        Resultado resultado;
        try {
            resultado = motor.ejecutar(comando);
        } catch (RuntimeException ex) {  
            resultado = new Resultado(false, "Error interno: " + ex.getMessage(), List.of(), List.of());
        }
        mostrarEstado(resultado);

        String palabra = comando.split("\\s+")[0].toUpperCase();
        if (palabra.equals("EXIT")) {
            dispose();
            System.exit(0);
        }

        refrescarLista();
        if (!resultado.exitoso() || palabra.equals("SHOW")) {
            return;
        }
        if (palabra.equals("SELECT")) {        
            titulo.setText("Resultado de la consulta (" + resultado.filas().size() + " registros)");
            pintar(resultado);
        } else {                               
            mostrarTabla(listaTablas.getSelectedValue());
        }
    }

    private void refrescarLista() {
        String seleccionada = listaTablas.getSelectedValue();
        Resultado r = motor.ejecutar("SHOW TABLES");

        actualizandoLista = true;            
        modeloTablas.clear();
        for (LinkedHashMap<String, Object> fila : r.filas()) {
            modeloTablas.addElement(String.valueOf(fila.get("tabla")));
        }
        if (seleccionada != null && modeloTablas.contains(seleccionada)) {
            listaTablas.setSelectedValue(seleccionada, true);
        }
        actualizandoLista = false;
    }

    private void mostrarTabla(String nombre) {
        if (nombre == null) {
            titulo.setText("Seleccione una tabla");
            modeloDatos.setRowCount(0);
            modeloDatos.setColumnCount(0);
            return;
        }
        Resultado r = motor.ejecutar("SELECT * FROM " + nombre);
        if (!r.exitoso()) {
            mostrarEstado(r);
            return;
        }
        titulo.setText("Tabla: " + nombre + "  (" + r.filas().size() + " registros)");
        pintar(r);
    }

    private void pintar(Resultado r) {
        modeloDatos.setRowCount(0);
        modeloDatos.setColumnIdentifiers(r.columnas().toArray());

        for (LinkedHashMap<String, Object> fila : r.filas()) {
            Object[] datos = new Object[r.columnas().size()];
            for (int i = 0; i < datos.length; i++) {
                datos[i] = fila.get(r.columnas().get(i));
            }
            modeloDatos.addRow(datos);
        }
    }

    private void mostrarEstado(Resultado r) {
        estado.setForeground(r.exitoso() ? new Color(0, 120, 0) : Color.RED);
        estado.setText((r.exitoso() ? "✔ " : "✖ ") + r.mensaje());
    }


    private void navegarHistorial(int tecla) {
        if (historial.isEmpty()) {
            return;
        }
        if (tecla == KeyEvent.VK_UP && posicionHistorial > 0) {
            posicionHistorial--;
            campoComando.setText(historial.get(posicionHistorial));
        } else if (tecla == KeyEvent.VK_DOWN) {
            if (posicionHistorial < historial.size() - 1) {
                posicionHistorial++;
                campoComando.setText(historial.get(posicionHistorial));
            } else {
                posicionHistorial = historial.size();
                campoComando.setText("");
            }
        }
    }
}
