package com.mycompany.View;

import com.mycompany.View.MenuPrincipal;
import com.mycompany.atletas.model.ConexionBD;
import javax.swing.*;
import java.awt.*;

public class Main {
    
    public static void main(String[] args) {
        configurarLookAndFeel();
        mostrarSplashScreen();
        inicializarBaseDatos();
        
        SwingUtilities.invokeLater(() -> {
            try {
                MenuPrincipal ventanaPrincipal = new MenuPrincipal();
                ventanaPrincipal.setVisible(true);
                System.out.println("✓ Aplicación iniciada correctamente");
            } catch (Exception e) {
                mostrarErrorCritico("Error al iniciar la aplicación", e);
            }
        });
    }
    
    private static void configurarLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            UIManager.put("Button.font", new Font("Segoe UI", Font.PLAIN, 14));
            UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 14));
            UIManager.put("TextField.font", new Font("Segoe UI", Font.PLAIN, 14));
            UIManager.put("Table.font", new Font("Segoe UI", Font.PLAIN, 13));
            UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 13));
            UIManager.put("ComboBox.font", new Font("Segoe UI", Font.PLAIN, 14));
            
            UIManager.put("Table.selectionBackground", new Color(52, 152, 219));
            UIManager.put("Table.selectionForeground", Color.WHITE);
            
            System.out.println("✓ Look and Feel configurado correctamente");
            
        } catch (Exception e) {
            System.err.println("⚠ No se pudo configurar el Look and Feel del sistema");
            e.printStackTrace();
        }
    }
    
    private static void mostrarSplashScreen() {
        JWindow splash = new JWindow();
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(new Color(41, 128, 185), 3));
        panel.setBackground(Color.WHITE);
        
        JLabel titulo = new JLabel("Sistema de Gestión de Atletas", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(new Color(41, 128, 185));
        titulo.setBorder(BorderFactory.createEmptyBorder(40, 20, 10, 20));
        
        JLabel subtitulo = new JLabel("Asociación ACEVOLI", SwingConstants.CENTER);
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subtitulo.setForeground(new Color(127, 140, 141));
        
        JLabel cargando = new JLabel("Inicializando aplicación...", SwingConstants.CENTER);
        cargando.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        cargando.setForeground(new Color(149, 165, 166));
        cargando.setBorder(BorderFactory.createEmptyBorder(20, 20, 40, 20));
        
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setForeground(new Color(41, 128, 185));
        progressBar.setBorder(BorderFactory.createEmptyBorder(0, 40, 30, 40));
        
        JLabel version = new JLabel("v1.0.0 - 2025", SwingConstants.CENTER);
        version.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        version.setForeground(new Color(189, 195, 199));
        version.setBorder(BorderFactory.createEmptyBorder(0, 20, 15, 20));
        
        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setBackground(Color.WHITE);
        textos.add(titulo);
        textos.add(subtitulo);
        textos.add(cargando);
        
        panel.add(textos, BorderLayout.CENTER);
        panel.add(progressBar, BorderLayout.SOUTH);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(version, BorderLayout.SOUTH);
        panel.add(bottomPanel, BorderLayout.PAGE_END);
        
        splash.setContentPane(panel);
        splash.setSize(500, 300);
        splash.setLocationRelativeTo(null);
        splash.setVisible(true);
        
        new Thread(() -> {
            try {
                Thread.sleep(2000);
                splash.dispose();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    private static void inicializarBaseDatos() {
        try {
            System.out.println("═══════════════════════════════════════════════");
            System.out.println("  INICIALIZANDO BASE DE DATOS");
            System.out.println("═══════════════════════════════════════════════");
            
            ConexionBD.inicializarBaseDatos();
            
            System.out.println("✓ Base de datos inicializada correctamente");
            System.out.println("✓ Archivo: atletas.db");
            System.out.println("═══════════════════════════════════════════════\n");
            
        } catch (Exception e) {
            System.err.println("✗ ERROR CRÍTICO al inicializar la base de datos");
            e.printStackTrace();
            mostrarErrorCritico("No se pudo inicializar la base de datos", e);
            System.exit(1);
        }
    }
    
    private static void mostrarErrorCritico(String mensaje, Exception e) {
        String detalles = e != null ? "\n\nDetalles técnicos:\n" + e.getMessage() : "";
        
        JOptionPane.showMessageDialog(
            null,
            mensaje + detalles + "\n\nLa aplicación se cerrará.",
            "Error Crítico",
            JOptionPane.ERROR_MESSAGE
        );
        
        System.exit(1);
    }
    
    static {
        System.out.println("\n");
        System.out.println("╔═══════════════════════════════════════════════╗");
        System.out.println("║   SISTEMA DE GESTIÓN DE ATLETAS       ║");
        System.out.println("║   Asociación ACEVOLI                  ║");
        System.out.println("║   Versión 1.0.0 - 2025                ║");
        System.out.println("╚═══════════════════════════════════════════════╝");
        System.out.println();
    }
}