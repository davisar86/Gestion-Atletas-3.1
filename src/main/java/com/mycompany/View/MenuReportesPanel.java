package com.mycompany.View;

import com.mycompany.atletas.controller.AtletaController;
import com.mycompany.atletas.model.ReportePagosService;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MenuReportesPanel extends JPanel {

    // --- Colores y Fuentes de la aplicación ---
    private final Color COLOR_FONDO_MAIN = new Color(30, 30, 30);
    private final Color COLOR_ACCENT = new Color(0, 120, 215);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);
    private final Color COLOR_TEXTO_SEC = new Color(150, 150, 150);
    private final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 26);
    private final Font FUENTE_STD = new Font("Segoe UI", Font.PLAIN, 14);
    
    private JPanel contentPanel; 
    private CardLayout cardLayout; 

    public MenuReportesPanel() {
        setLayout(new BorderLayout());
        setBackground(COLOR_FONDO_MAIN);
        
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(COLOR_FONDO_MAIN);

        // 1. Crear el Panel de Menú (Donde están los botones)
        JPanel menuPrincipal = crearPanelMenuPrincipal();
        
        // 2. Crear el Panel de Reporte General 
        ReporteGeneralAtletasPanel reporteGeneral = new ReporteGeneralAtletasPanel();
        
        // 3. Inyectar la navegación en el panel de reporte para que pueda volver
        reporteGeneral.setParentNavigation(contentPanel, cardLayout); 

        // 4. Agregar las vistas al CardLayout
        contentPanel.add(menuPrincipal, "MENU");
        contentPanel.add(reporteGeneral, "REPORTE_GENERAL"); 

        add(contentPanel, BorderLayout.CENTER);
        cardLayout.show(contentPanel, "MENU"); // Mostrar el menú al inicio
    }

    private JPanel crearPanelMenuPrincipal() {
    JPanel p = new JPanel(new BorderLayout());
    p.setBackground(COLOR_FONDO_MAIN);
    p.setBorder(new EmptyBorder(20, 30, 20, 30));

    JLabel lblTitulo = new JLabel("Reportes y Estadísticas"); 
    lblTitulo.setFont(FUENTE_TITULO);
    lblTitulo.setForeground(COLOR_TEXTO);
    p.add(lblTitulo, BorderLayout.NORTH);

    JPanel gridBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20)); 
    gridBotones.setBackground(COLOR_FONDO_MAIN);
    gridBotones.setBorder(new EmptyBorder(30, 0, 0, 0));

    JButton btnGeneral = crearBotonReporte("Reporte General de Atletas");
    btnGeneral.addActionListener(e -> cardLayout.show(contentPanel, "REPORTE_GENERAL")); 
    gridBotones.add(btnGeneral);

    JButton btnPagos = crearBotonReporte("Reporte de Pagos Anual");
    btnPagos.addActionListener(e -> {

        JReportePagosAtleta panelAnual = new JReportePagosAtleta(
            new AtletaController(), 
            new ReportePagosService()
        );

        contentPanel.add(panelAnual, "REPORTE_ANUAL");
        cardLayout.show(contentPanel, "REPORTE_ANUAL");
    });
    gridBotones.add(btnPagos);

    JPanel centerWrapper = new JPanel(new BorderLayout());
    centerWrapper.setBackground(COLOR_FONDO_MAIN);
    centerWrapper.add(gridBotones, BorderLayout.NORTH);

    p.add(centerWrapper, BorderLayout.CENTER);

    return p;
}

    
    // Helper para estilizar los botones (CORREGIDO: Efecto Hover)
    private JButton crearBotonReporte(String texto) {
        JButton btn = new JButton(texto);
        
        // Colores base
        Color normalBg = Color.WHITE;
        Color hoverBg = new Color(200, 220, 255); // Un azul/gris claro para el hover
        
        // 1. Estado Normal (Texto Negro sobre Fondo Blanco)
        btn.setBackground(normalBg); 
        btn.setForeground(Color.BLACK); 
        
        btn.setFont(FUENTE_STD);
        btn.setPreferredSize(new Dimension(250, 50));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.setBorder(BorderFactory.createCompoundBorder(
            // Borde de acento
            BorderFactory.createLineBorder(COLOR_ACCENT, 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        // 2. Efecto Hover (Mantiene la letra negra y cambia el fondo a un color claro)
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                // Al pasar el mouse: Fondo Gris Claro y Letra NEGRA
                btn.setBackground(hoverBg); 
                btn.setForeground(Color.BLACK); // <-- Mantiene la letra negra
            }
            @Override
            public void mouseExited(MouseEvent e) {
                // Al salir: Vuelve al Fondo Blanco y Letra NEGRA
                btn.setBackground(normalBg);
                btn.setForeground(Color.BLACK); // <-- Mantiene la letra negra
            }
        });
        
        return btn;
    }
}