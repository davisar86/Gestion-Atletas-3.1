package com.mycompany.View;

import com.mycompany.atletas.model.ReporteGeneralAtletas;
import com.mycompany.atletas.model.ReporteGeneralAtletasService;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class ReporteGeneralAtletasPanel extends JPanel {

    // --- Colores y Fuentes (Tomados de MenuPrincipal para consistencia) ---
    private final Color COLOR_FONDO_MAIN = new Color(30, 30, 30);
    private final Color COLOR_ACCENT = new Color(0, 120, 215);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);
    private final Color COLOR_INPUT = new Color(50, 50, 55);
    private final Color COLOR_TABLA_ROW = new Color(60, 63, 65);
    private final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 26);
    private final Font FUENTE_STD = new Font("Segoe UI", Font.PLAIN, 14);

    // Componentes de la Interfaz
    private JTextField txtAnio;
    private JButton btnGenerar;
    private JButton btnVolver; 
    private JTabbedPane tabbedPane;
    private JTable tablaActivos;
    private JTable tablaInactivos;
    private JTable tablaAtrasos;

    // Servicio
    private final ReporteGeneralAtletasService reporteService;
    
    // Referencia al CardLayout para la navegación de regreso 
    private JPanel parentPanel;
    private CardLayout parentCardLayout;


    public ReporteGeneralAtletasPanel() {
        this.reporteService = new ReporteGeneralAtletasService();
        setLayout(new BorderLayout(0, 10)); // 0 horizontal, 10 vertical
        setBackground(COLOR_FONDO_MAIN);
        setBorder(new EmptyBorder(20, 30, 20, 30));

        initComponents();
    }
    
    // Método setter para inyectar la referencia del CardLayout principal
    public void setParentNavigation(JPanel parentPanel, CardLayout parentCardLayout) {
        this.parentPanel = parentPanel;
        this.parentCardLayout = parentCardLayout;
    }

    private void initComponents() {
        // --- Título del Panel ---
        JLabel lblTitulo = new JLabel("Reporte General de Atletas");
        lblTitulo.setFont(FUENTE_TITULO);
        lblTitulo.setForeground(COLOR_TEXTO);
        
        // --- Panel de Control (Año, Botón Generar y Botón Volver) ---
        JPanel panelControl = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelControl.setBackground(COLOR_FONDO_MAIN);
        
        JLabel lblAnio = new JLabel("Año del Reporte:");
        lblAnio.setForeground(COLOR_TEXTO);
        lblAnio.setFont(FUENTE_STD);
        
        txtAnio = crearInputTextField(5); 
        
        // ***************************************************************
        // MODIFICACIÓN CLAVE: ELIMINAR TEXTO PREDETERMINADO
        // Se comenta o elimina la línea que asigna el año actual
        // txtAnio.setText(String.valueOf(LocalDate.now().getYear())); 
        // ***************************************************************
        
        btnGenerar = crearBotonGenerar("Generar Reporte");
        btnVolver = crearBotonVolver("Volver a Reportes"); 
        btnVolver.addActionListener(e -> {
            if (parentCardLayout != null && parentPanel != null) {
                parentCardLayout.show(parentPanel, "MENU");
            }
        });

        panelControl.add(lblAnio);
        panelControl.add(txtAnio);
        panelControl.add(btnGenerar);
        panelControl.add(Box.createHorizontalStrut(20)); 
        panelControl.add(btnVolver); 

        // --- Panel de Pestañas (JTabbedPane) ---
        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(COLOR_FONDO_MAIN);
        tabbedPane.setForeground(Color.BLACK); 
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Creación y Estilización de las Tablas
        tablaActivos = crearTabla();
        tablaInactivos = crearTabla();
        tablaAtrasos = crearTabla();

        // Estilizar los JScrollPanes y agregar a las pestañas
        tabbedPane.addTab("Activos", crearScrollPane(tablaActivos));
        tabbedPane.addTab("Inactivos", crearScrollPane(tablaInactivos));
        tabbedPane.addTab("Con Atrasos", crearScrollPane(tablaAtrasos));

        // Ensamblar el Panel Principal
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setBackground(COLOR_FONDO_MAIN);
        contentWrapper.add(panelControl, BorderLayout.NORTH);
        contentWrapper.add(tabbedPane, BorderLayout.CENTER);
        
        add(lblTitulo, BorderLayout.NORTH);
        add(contentWrapper, BorderLayout.CENTER);

        // Asignar Acción al Botón
        btnGenerar.addActionListener(e -> generarReporte());
    }

    // --- HELPERS UI ---

    private JButton crearBotonGenerar(String texto) {
        JButton btn = new JButton(texto);
        Color bg = COLOR_ACCENT.brighter();
        
        btn.setBackground(bg);
        btn.setForeground(Color.BLACK); 
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 15, 8, 15)); 
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bg.darker());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        
        return btn;
    }
    
    // Helper para crear el botón Volver
    private JButton crearBotonVolver(String texto) {
        JButton btn = new JButton(texto);
        Color bg = new Color(150, 150, 150); // Un gris neutral
        
        btn.setBackground(bg);
        btn.setForeground(Color.BLACK); // Letra negra
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 15, 8, 15)); 
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bg.darker());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }
    
    // --- LÓGICA DE NEGOCIO (MANTENER INALTERADA) ---
    private void generarReporte() {
        int anio;
        try {
            String anioText = txtAnio.getText().trim();
            if (anioText.isEmpty()) {
                 JOptionPane.showMessageDialog(this, "Debe ingresar el año del reporte.", "Error de Entrada", JOptionPane.ERROR_MESSAGE);
                 return;
            }
            anio = Integer.parseInt(anioText);
            if (anio <= 0) {
                 JOptionPane.showMessageDialog(this, "Ingrese un año válido.", "Error de Entrada", JOptionPane.ERROR_MESSAGE);
                 return;
            }
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El año debe ser un número entero válido.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ReporteGeneralAtletas reporte = reporteService.generarReporteGeneral(anio);

        if (reporte != null) {
            DefaultTableModel modeloActivos = (DefaultTableModel) tablaActivos.getModel();
            DefaultTableModel modeloInactivos = (DefaultTableModel) tablaInactivos.getModel();
            DefaultTableModel modeloAtrasos = (DefaultTableModel) tablaAtrasos.getModel();
            
            modeloActivos.setRowCount(0);
            modeloInactivos.setRowCount(0);
            modeloAtrasos.setRowCount(0);
            
            for (ReporteGeneralAtletas.AtletaResumen resumen : reporte.activos) {
                 modeloActivos.addRow(new Object[]{resumen.id, resumen.nombre, resumen.mesesAtrasados, resumen.totalAdeudado});
            }
            for (ReporteGeneralAtletas.AtletaResumen resumen : reporte.inactivos) {
                 modeloInactivos.addRow(new Object[]{resumen.id, resumen.nombre, resumen.mesesAtrasados, resumen.totalAdeudado});
            }
            for (ReporteGeneralAtletas.AtletaAtrasosDetalle detalle : reporte.conAtrasos) {
                 modeloAtrasos.addRow(new Object[]{detalle.id, detalle.nombre, detalle.mesesAtrasados, detalle.totalAdeudado});
            }
            
            JOptionPane.showMessageDialog(this, "Reporte generado para el año " + anio, "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } else {
             JOptionPane.showMessageDialog(this, "Error al generar el reporte.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // MÉTODOS AUXILIARES FALTANTES
    private JTable crearTabla() {
        String[] columnas = {"ID", "Nombre", "Meses Atrasados", "Total Adeudado (₡)"};
        DefaultTableModel model = new DefaultTableModel(null, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabla = new JTable(model);
        estilizarTabla(tabla);
        return tabla;
    }
    
    // Método auxiliar estilizarTabla (Copia idéntica del MenuPrincipal)
    private void estilizarTabla(JTable tabla) {
        tabla.setBackground(COLOR_TABLA_ROW);
        tabla.setForeground(COLOR_TEXTO);
        tabla.setFont(FUENTE_STD);
        tabla.setRowHeight(35);
        tabla.setGridColor(new Color(80, 80, 80));
        tabla.setShowVerticalLines(false);
        tabla.setSelectionBackground(COLOR_ACCENT);
        tabla.setSelectionForeground(Color.WHITE);

        tabla.getTableHeader().setBackground(Color.LIGHT_GRAY);
        tabla.getTableHeader().setForeground(Color.BLACK);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabla.getTableHeader().setBorder(null);
        ((DefaultTableCellRenderer)tabla.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);
    }
    
    // Método auxiliar crearScrollPane (Copia idéntica)
    private JScrollPane crearScrollPane(JTable tabla) {
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(COLOR_FONDO_MAIN);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_TABLA_ROW, 1));
        return scroll;
    }
    
    // Método auxiliar crearInputTextField (Copia idéntica)
    private JTextField crearInputTextField(int columns) {
        JTextField txt = new JTextField(columns);
        txt.setBackground(COLOR_INPUT);
        txt.setForeground(COLOR_TEXTO);
        txt.setCaretColor(COLOR_ACCENT);
        txt.setFont(FUENTE_STD);
        txt.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(100, 100, 100)), new EmptyBorder(5, 5, 5, 5)
        ));
        return txt;
    }
}