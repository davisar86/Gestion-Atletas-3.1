package com.mycompany.View;

import com.mycompany.atletas.controller.AtletaController;
import com.mycompany.atletas.model.Atleta;
import com.mycompany.atletas.model.Entrenador;
import com.mycompany.atletas.model.EntrenadorService;
import com.mycompany.atletas.model.Torneo;
import com.mycompany.atletas.model.TorneoService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import java.util.List;
import java.util.Objects; 

public class MenuPrincipal extends JFrame {

    // --- COLORES y FUENTES ---
    private final Color COLOR_FONDO_MAIN = new Color(30, 30, 30);
    private final Color COLOR_MENU_LATERAL = new Color(40, 40, 45);
    private final Color COLOR_ACCENT = new Color(0, 120, 215);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);
    private final Color COLOR_TEXTO_SEC = new Color(150, 150, 150);
    private final Color COLOR_TABLA_HEAD = new Color(50, 50, 55);
    private final Color COLOR_TABLA_ROW = new Color(60, 63, 65);
    private final Color COLOR_CARD_BG = new Color(50, 50, 55);

    private final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 26);
    private final Font FUENTE_STD = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font FUENTE_BIG_NUMBER = new Font("Segoe UI", Font.BOLD, 48);

    // --- SERVICIOS ---
    private final AtletaController atletaController;
    private final EntrenadorService entrenadorService;
    private final TorneoService torneoService;

    // --- COMPONENTES UI ---
    private JPanel panelContenido;
    private CardLayout cardLayout;
    private JPanel panelMenu;

    // TABLAS
    private DefaultTableModel modeloTablaAtletas, modeloTablaEntrenadores, modeloTablaTorneos;
    private JTable tablaAtletas, tablaEntrenadores, tablaTorneos;

    // LABELS
    private JLabel lblTotalAtletas, lblTotalEntrenadores;

    public MenuPrincipal() {
        atletaController = new AtletaController();
        entrenadorService = new EntrenadorService();
        torneoService = new TorneoService();

        configurarVentana();
        iniciarComponentes();
    }

    private void configurarVentana() {
        setTitle("Gestión de Atletas Voleibol - SYSTEMA ACEVOLI");
        setSize(1200, 620); 
        setResizable(false); 
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO_MAIN);
    }

    private void iniciarComponentes() {
        // MENU LATERAL
        panelMenu = new JPanel();
        panelMenu.setBackground(COLOR_MENU_LATERAL);
        panelMenu.setPreferredSize(new Dimension(260, 0));
        panelMenu.setLayout(new BoxLayout(panelMenu, BoxLayout.Y_AXIS));
        panelMenu.setBorder(new EmptyBorder(20, 0, 0, 0));

        JLabel lblLogo = new JLabel("PANEL PRINCIPAL");
        lblLogo.setForeground(COLOR_ACCENT);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblLogo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblLogo.addMouseListener(new MouseAdapter() {
            
            public void mouseClicked(MouseEvent e) {
                actualizarEstadisticasInicio();
                cardLayout.show(panelContenido, "INICIO");
            }
        });
        panelMenu.add(lblLogo);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 50)));

        // PANEL CENTRAL
        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setBackground(COLOR_FONDO_MAIN);

        panelContenido.add(crearPanelInicio(), "INICIO");
        panelContenido.add(crearPanelAtletas(), "ATLETAS");
        panelContenido.add(crearPanelEntrenadores(), "ENTRENADORES");
        panelContenido.add(crearPanelTorneos(), "TORNEOS");   
        panelContenido.add(new MenuReportesPanel(), "REPORTES"); 

        // BOTONES MENU
        agregarBotonMenu("ATLETAS", "ATLETAS");
        agregarBotonMenu("ENTRENADORES", "ENTRENADORES");
        agregarBotonMenu("TORNEOS", "TORNEOS");
        agregarBotonMenu("REPORTES", "REPORTES");

        panelMenu.add(Box.createVerticalGlue());
        agregarBotonMenu("Cerrar Sesión", "EXIT");

        add(panelMenu, BorderLayout.WEST);
        add(panelContenido, BorderLayout.CENTER);

        actualizarEstadisticasInicio();
    }

    // --- PANELES ---

    private JPanel crearPanelInicio() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(COLOR_FONDO_MAIN);
        p.setBorder(new EmptyBorder(40, 40, 40, 40));

        JLabel lblWelcome = new JLabel("Bienvenido: Sistema de Gestión Deportiva");
        lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        lblWelcome.setForeground(COLOR_TEXTO);
        p.add(lblWelcome, BorderLayout.NORTH);

        JPanel gridStats = new JPanel(new GridLayout(1, 3, 30, 0));
        gridStats.setBackground(COLOR_FONDO_MAIN);
        gridStats.setBorder(new EmptyBorder(40, 0, 200, 0));

        lblTotalAtletas = new JLabel("0");
        lblTotalEntrenadores = new JLabel("0");

        gridStats.add(crearTarjetaEstadistica("Total Atletas", lblTotalAtletas, new Color(0, 120, 215)));
        gridStats.add(crearTarjetaEstadistica("Entrenadores", lblTotalEntrenadores, new Color(40, 160, 100)));

        JLabel lblEstado = new JLabel("En Línea");
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblEstado.setForeground(Color.WHITE);
        gridStats.add(crearTarjetaEstadistica("Estado Sistema", lblEstado, new Color(100, 100, 110)));

        p.add(gridStats, BorderLayout.CENTER);

        // Footer
        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        panelFooter.setBackground(COLOR_FONDO_MAIN);

        JLabel lblInfo = new JLabel("SYSTEM ACEVOLI - V1.0");
        lblInfo.setForeground(COLOR_TEXTO_SEC);
        lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        JLabel lblSoporte = new JLabel("LUCEN ASPICIO");
        lblSoporte.setIcon(new VectorIcon(VectorIcon.Type.SETTINGS, 16, COLOR_ACCENT));
        lblSoporte.setForeground(COLOR_ACCENT);
        lblSoporte.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSoporte.setHorizontalTextPosition(SwingConstants.LEFT);
        lblSoporte.setCursor(new Cursor(Cursor.HAND_CURSOR));

        panelFooter.add(lblInfo);
        panelFooter.add(lblSoporte);
        p.add(panelFooter, BorderLayout.SOUTH);

        return p;
    }

    private JPanel crearTarjetaEstadistica(String titulo, JLabel lblValor, Color colorBorde) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(COLOR_CARD_BG);
        card.setBorder(BorderFactory.createMatteBorder(0, 0, 4, 0, colorBorde));
        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblTit.setForeground(COLOR_TEXTO_SEC);
        lblTit.setBorder(new EmptyBorder(15, 20, 0, 0));
        lblValor.setFont(FUENTE_BIG_NUMBER);
        lblValor.setForeground(COLOR_TEXTO);
        lblValor.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    private void actualizarEstadisticasInicio() {
        List<Atleta> listaA = atletaController.listarAtletas();
        if (lblTotalAtletas != null) lblTotalAtletas.setText(String.valueOf(listaA.size()));

        List<Entrenador> listaE = entrenadorService.listarTodos();
        if (lblTotalEntrenadores != null) lblTotalEntrenadores.setText(String.valueOf(listaE.size()));
    }

    // --- ATLETAS (AHORA CON LUPA) ---
    private JPanel crearPanelAtletas() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(COLOR_FONDO_MAIN);
        JPanel header = crearHeader("GESTION DE ATLETAS");

        // Panel Derecho (2 filas)
        JPanel panelDerecho = new JPanel(new GridLayout(2, 1, 0, 5));
        panelDerecho.setBackground(COLOR_FONDO_MAIN);

        // Fila 1: Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        panelBotones.setBackground(COLOR_FONDO_MAIN);

        // Fila 2: Buscador
        JPanel panelBuscador = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        panelBuscador.setBackground(COLOR_FONDO_MAIN);

        // -- Lógica de Búsqueda Atletas --
        JTextField txtBuscar = crearBuscador();
        JButton btnBuscar = crearBotonAccion("", COLOR_ACCENT, new VectorIcon(VectorIcon.Type.SEARCH, 12, Color.WHITE));
        btnBuscar.setPreferredSize(new Dimension(40, 30)); 
        btnBuscar.setToolTipText("Buscar Atleta");
        
        ActionListener accionBuscar = e -> cargarDatosAtletas(txtBuscar.getText());
        btnBuscar.addActionListener(accionBuscar);
        txtBuscar.addActionListener(accionBuscar); 
        txtBuscar.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                if (txtBuscar.getText().isEmpty()) cargarDatosAtletas("");
            }
        });

        JButton btnNuevo = crearBotonAccion("Nuevo", Color.BLUE, new VectorIcon(VectorIcon.Type.ADD, 12, Color.WHITE));
        btnNuevo.addActionListener(e -> {
            AtletaFormDialog dialog = new AtletaFormDialog(this, atletaController, null);
            dialog.setVisible(true);
            if (dialog.isGuardadoExitoso()) {
                cargarDatosAtletas("");
                actualizarEstadisticasInicio();
            }
        });

        JButton btnEditar = crearBotonAccion("Editar", new Color(40, 160, 60), new VectorIcon(VectorIcon.Type.EDIT, 12, Color.WHITE));
        btnEditar.addActionListener(e -> editarAtletaSeleccionado());

        JButton btnEliminar = crearBotonAccion("Eliminar", new Color(200, 60, 60), new VectorIcon(VectorIcon.Type.DELETE, 12, Color.WHITE));
        btnEliminar.addActionListener(e -> eliminarAtletaSeleccionado());

        JButton btnGestionarMembresia = crearBotonAccion("Membresía", new Color(0, 120, 200), new VectorIcon(VectorIcon.Type.USER, 12, Color.WHITE));
        btnGestionarMembresia.addActionListener(e -> gestionarMembresiaSeleccionada());
     
        panelBotones.add(btnNuevo);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnGestionarMembresia);
        
        panelBuscador.add(txtBuscar);
        panelBuscador.add(btnBuscar); // Agregamos la lupa aquí también

        panelDerecho.add(panelBotones);
        panelDerecho.add(panelBuscador);

        header.add(panelDerecho, BorderLayout.EAST);

        String[] cols = {"ID", "Cédula", "Nombre", "Teléfono", "Correo", "Estado", "Federado"};
        modeloTablaAtletas = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaAtletas = new JTable(modeloTablaAtletas);
        estilizarTabla(tablaAtletas);

        p.add(header, BorderLayout.NORTH);
        p.add(new JScrollPane(tablaAtletas), BorderLayout.CENTER);
        return p;
    }
    
    private void gestionarMembresiaSeleccionada() {
        int fila = tablaAtletas.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccioná un atleta primero.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            int idAtleta = Integer.parseInt(tablaAtletas.getValueAt(fila, 0).toString());
            Atleta atleta = atletaController.buscarPorId(idAtleta);
            if (atleta == null) {
                JOptionPane.showMessageDialog(this, "Atleta no encontrado.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            com.mycompany.atletas.model.MembresiaService membresiaService = new com.mycompany.atletas.model.MembresiaService();
            com.mycompany.atletas.model.PagoMensualService pagoService = new com.mycompany.atletas.model.PagoMensualService();

            JMembresiasPagos panelMemb = new JMembresiasPagos(atleta, membresiaService, pagoService);

            panelContenido.add(panelMemb, "MEMBRESIAS_PANEL");
            cardLayout.show(panelContenido, "MEMBRESIAS_PANEL");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al abrir gestor de membresías: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- ENTRENADORES ---
    private JPanel crearPanelEntrenadores() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(COLOR_FONDO_MAIN);
        JPanel header = crearHeader("GESTION DE ENTRENADORES");

        // Panel Derecho
        JPanel panelDerecho = new JPanel(new GridLayout(2, 1, 0, 5));
        panelDerecho.setBackground(COLOR_FONDO_MAIN);

        // Fila 1: Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        panelBotones.setBackground(COLOR_FONDO_MAIN);

        // Fila 2: Buscador + Botón
        JPanel panelBuscador = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        panelBuscador.setBackground(COLOR_FONDO_MAIN);

        // Buscador Lógica
        JTextField txtBuscar = crearBuscador();
        JButton btnBuscar = crearBotonAccion("", COLOR_ACCENT, new VectorIcon(VectorIcon.Type.SEARCH, 12, Color.WHITE));
        btnBuscar.setPreferredSize(new Dimension(40, 30)); 
        btnBuscar.setToolTipText("Buscar Entrenador");
        
        ActionListener buscarAction = e -> cargarDatosEntrenadores(txtBuscar.getText());
        btnBuscar.addActionListener(buscarAction);
        txtBuscar.addActionListener(buscarAction); 
        txtBuscar.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                if(txtBuscar.getText().isEmpty()) cargarDatosEntrenadores(""); 
            }
        });

        panelBuscador.add(txtBuscar);
        panelBuscador.add(btnBuscar);

        // Botones CRUD
        JButton btnNuevo = crearBotonAccion("Nuevo", Color.BLUE, new VectorIcon(VectorIcon.Type.ADD, 12, Color.WHITE));
        btnNuevo.addActionListener(e -> {
             EntrenadorFormDialog dialog = new EntrenadorFormDialog(this, entrenadorService, null);
             dialog.setVisible(true);
             if(dialog.isGuardadoExitoso()){ cargarDatosEntrenadores(""); actualizarEstadisticasInicio(); }
        });

        JButton btnEditar = crearBotonAccion("Editar", new Color(40, 160, 60), new VectorIcon(VectorIcon.Type.EDIT, 12, Color.WHITE));
        btnEditar.addActionListener(e -> editarEntrenadorSeleccionado());

        JButton btnEliminar = crearBotonAccion("Eliminar", new Color(200, 60, 60), new VectorIcon(VectorIcon.Type.DELETE, 12, Color.WHITE));
        btnEliminar.addActionListener(e -> eliminarEntrenadorSeleccionado());

        panelBotones.add(btnNuevo);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);

        panelDerecho.add(panelBotones);
        panelDerecho.add(panelBuscador);

        header.add(panelDerecho, BorderLayout.EAST);

        String[] cols = {"ID", "Nombre", "Teléfono", "Correo", "Licencia", "Categoría"};
        modeloTablaEntrenadores = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; }};
        tablaEntrenadores = new JTable(modeloTablaEntrenadores);
        estilizarTabla(tablaEntrenadores);

        p.add(header, BorderLayout.NORTH);
        p.add(new JScrollPane(tablaEntrenadores), BorderLayout.CENTER);
        return p;
    }

    // --- TORNEOS ---
    private JPanel crearPanelTorneos() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(COLOR_FONDO_MAIN);
        JPanel header = crearHeader("CATÁLOGO DE TORNEOS");

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelAcciones.setBackground(COLOR_FONDO_MAIN);

        JButton btnNuevo = crearBotonAccion("Nuevo Torneo", Color.BLUE, new VectorIcon(VectorIcon.Type.ADD, 12, Color.WHITE));
        btnNuevo.addActionListener(e -> {
             TorneoFormDialog dialog = new TorneoFormDialog(this, torneoService, null);
             dialog.setVisible(true);
             if(dialog.isGuardadoExitoso()) cargarDatosTorneos();
        });

        JButton btnEditar = crearBotonAccion("Editar", new Color(40, 160, 60), new VectorIcon(VectorIcon.Type.EDIT, 12, Color.WHITE));
        btnEditar.addActionListener(e -> editarTorneoSeleccionado());

        JButton btnEliminar = crearBotonAccion("Eliminar", new Color(200, 60, 60), new VectorIcon(VectorIcon.Type.DELETE, 12, Color.WHITE));
        btnEliminar.addActionListener(e -> eliminarTorneoSeleccionado());

        panelAcciones.add(btnNuevo); panelAcciones.add(btnEditar); panelAcciones.add(btnEliminar);
        header.add(panelAcciones, BorderLayout.EAST);

        String[] cols = {"ID", "Torneo", "Año", "Nacional"};
        modeloTablaTorneos = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; }};
        tablaTorneos = new JTable(modeloTablaTorneos);
        estilizarTabla(tablaTorneos);

        p.add(header, BorderLayout.NORTH);
        p.add(new JScrollPane(tablaTorneos), BorderLayout.CENTER);
        return p;
    }

    // --- CARGA DE DATOS ---
    private void cargarDatosAtletas(String filtro) {
        modeloTablaAtletas.setRowCount(0);
        List<Atleta> lista = (filtro==null||filtro.isEmpty()) ? atletaController.listarAtletas() : atletaController.buscarAtleta(filtro);
        for(Atleta a : lista) modeloTablaAtletas.addRow(new Object[]{a.getId(), a.getCedula(), a.getNombre(), a.getTelefono(), a.getCorreo(), a.getEstado(), a.getEsFederado()});
    }

    // MODIFICADO PARA SOPORTAR FILTRO EN MEMORIA
    private void cargarDatosEntrenadores(String filtro) {
        modeloTablaEntrenadores.setRowCount(0);
        List<Entrenador> lista = entrenadorService.listarTodos();
        
        for(Entrenador e : lista) {
            if (filtro == null || filtro.isEmpty() || e.getNombre().toLowerCase().contains(filtro.toLowerCase())) {
                modeloTablaEntrenadores.addRow(new Object[]{
                    e.getIdEntrenador(), 
                    e.getNombre(), 
                    e.getTelefono(), 
                    e.getCorreo(), 
                    e.getLicenciaFederacion(), 
                    e.getCategoriaLicencia()
                });
            }
        }
    }

    private void cargarDatosTorneos() {
        modeloTablaTorneos.setRowCount(0);
        List<Torneo> lista = torneoService.listarTodos();
        for(Torneo t : lista) modeloTablaTorneos.addRow(new Object[]{t.getIdTorneo(), t.getNombreTorneo(), t.getAnio(), t.getEsNacional()});
    }

    // --- LOGICA DE BOTONES ---

    private void editarAtletaSeleccionado() {
        int fila = tablaAtletas.getSelectedRow();
        if(fila==-1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un atleta para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Atleta a = atletaController.buscarPorId(Integer.parseInt(tablaAtletas.getValueAt(fila, 0).toString()));
        if(a!=null) {
            AtletaFormDialog d = new AtletaFormDialog(this, atletaController, a);
            d.setVisible(true);
            if(d.isGuardadoExitoso()) cargarDatosAtletas("");
        }
    }

    private void eliminarAtletaSeleccionado() {
        int fila = tablaAtletas.getSelectedRow();
        if(fila==-1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un atleta para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nombre = tablaAtletas.getValueAt(fila, 2).toString();
        int id = Integer.parseInt(tablaAtletas.getValueAt(fila, 0).toString());

        int confirm1 = JOptionPane.showConfirmDialog(this,
            "¿Estás seguro de eliminar al atleta: " + nombre + "?",
            "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);

        if(confirm1 == JOptionPane.YES_OPTION) {
            int confirm2 = JOptionPane.showConfirmDialog(this,
                "¡ADVERTENCIA!\nEsta acción borrará todo el historial, medidas y pagos de " + nombre + ".\n¿Realmente deseas continuar?",
                "Acción Irreversible", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);

            if(confirm2 == JOptionPane.YES_OPTION) {
                if(atletaController.eliminarAtleta(id)) {
                    JOptionPane.showMessageDialog(this, "Atleta eliminado correctamente.");
                    cargarDatosAtletas(""); actualizarEstadisticasInicio();
                } else {
                    JOptionPane.showMessageDialog(this, "Error al eliminar.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void editarEntrenadorSeleccionado() {
        int fila = tablaEntrenadores.getSelectedRow();
        if(fila==-1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un entrenador para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Entrenador e = entrenadorService.buscarPorId(Integer.parseInt(tablaEntrenadores.getValueAt(fila, 0).toString()));
        if(e!=null) {
            EntrenadorFormDialog d = new EntrenadorFormDialog(this, entrenadorService, e);
            d.setVisible(true);
            if(d.isGuardadoExitoso()) cargarDatosEntrenadores("");
        }
    }

    private void eliminarEntrenadorSeleccionado() {
        int fila = tablaEntrenadores.getSelectedRow();
        if(fila==-1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un entrenador para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nombre = tablaEntrenadores.getValueAt(fila, 1).toString();
        int id = Integer.parseInt(tablaEntrenadores.getValueAt(fila, 0).toString());

        int confirm1 = JOptionPane.showConfirmDialog(this,
            "¿Eliminar al entrenador: " + nombre + "?",
            "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);

        if(confirm1 == JOptionPane.YES_OPTION) {
            int confirm2 = JOptionPane.showConfirmDialog(this,
                "¡ADVERTENCIA!\nSe borrarán todos los datos del entrenador.\n¿Continuar?",
                "Acción Irreversible", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);

            if(confirm2 == JOptionPane.YES_OPTION) {
                if(entrenadorService.eliminar(id)) {
                    JOptionPane.showMessageDialog(this, "Entrenador eliminado.");
                    cargarDatosEntrenadores(""); actualizarEstadisticasInicio();
                } else {
                    JOptionPane.showMessageDialog(this, "Error al eliminar.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void editarTorneoSeleccionado() {
        int fila = tablaTorneos.getSelectedRow();
        if(fila==-1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un torneo para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Torneo t = torneoService.buscarPorId(Integer.parseInt(tablaTorneos.getValueAt(fila, 0).toString()));
        if(t!=null) {
            TorneoFormDialog d = new TorneoFormDialog(this, torneoService, t);
            d.setVisible(true);
            if(d.isGuardadoExitoso()) cargarDatosTorneos();
        }
    }

    private void eliminarTorneoSeleccionado() {
        int fila = tablaTorneos.getSelectedRow();
        if(fila==-1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un torneo para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar este torneo? Esta acción es irreversible.",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if(confirm == JOptionPane.YES_OPTION) {
            if(torneoService.eliminar(Integer.parseInt(tablaTorneos.getValueAt(fila, 0).toString()))) {
                 cargarDatosTorneos();
            }
        }
    }

    // --- HELPERS UI ---
    private JPanel crearHeader(String titulo) {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(COLOR_FONDO_MAIN);
        h.setBorder(new EmptyBorder(20, 30, 20, 30));
        JLabel l = new JLabel(titulo);
        l.setFont(FUENTE_TITULO);
        l.setForeground(COLOR_TEXTO);
        h.add(l, BorderLayout.WEST);
        return h;
    }

    private JTextField crearBuscador() {
        JTextField t = new JTextField(15);
        estilizarInput(t); t.setText("Buscar...");
        return t;
    }

    private JButton crearBotonAccion(String texto, Color bg, Icon icono) {
        JButton btn = new JButton(texto) {
            protected void paintComponent(Graphics g) {
                if (getModel().isArmed()) g.setColor(bg.darker()); else g.setColor(bg);
                g.fillRect(0, 0, getWidth(), getHeight()); super.paintComponent(g);
            }
        };
        btn.setIcon(icono);
        btn.setBackground(bg); btn.setForeground(Color.WHITE); btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false); btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15)); btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel crearPanelMembresias() {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(COLOR_FONDO_MAIN);
        return p;
    }

    private JPanel crearPanelGenerico(String titulo) {
        JPanel p = new JPanel(new GridBagLayout()); p.setBackground(COLOR_FONDO_MAIN);
        JLabel l = new JLabel(titulo); l.setForeground(COLOR_TEXTO_SEC); l.setFont(FUENTE_TITULO);
        p.add(l); return p;
    }

    private void agregarBotonMenu(String texto, String cardName) {
        JPanel btn = new JPanel(new BorderLayout());
        btn.setBackground(COLOR_MENU_LATERAL);
        btn.setMaximumSize(new Dimension(260, 50));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lbl.setForeground(COLOR_TEXTO_SEC);
        lbl.setBorder(new EmptyBorder(0, 30, 0, 0));
        btn.add(lbl, BorderLayout.CENTER);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(COLOR_ACCENT); lbl.setForeground(Color.WHITE); lbl.setFont(new Font("Segoe UI", Font.BOLD, 15)); }
            public void mouseExited(MouseEvent e) { btn.setBackground(COLOR_MENU_LATERAL); lbl.setForeground(COLOR_TEXTO_SEC); lbl.setFont(new Font("Segoe UI", Font.PLAIN, 15)); }
            public void mousePressed(MouseEvent e) {
                if(cardName.equals("EXIT")) System.exit(0);
                else {
                    cardLayout.show(panelContenido, cardName);
                    if(cardName.equals("ATLETAS")) cargarDatosAtletas("");
                    if(cardName.equals("ENTRENADORES")) cargarDatosEntrenadores("");
                    if(cardName.equals("TORNEOS")) cargarDatosTorneos();
                    if(cardName.equals("INICIO")) actualizarEstadisticasInicio();
                }
            }
        });
        panelMenu.add(btn); panelMenu.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    private void estilizarInput(JTextField txt) {
        txt.setBackground(COLOR_TABLA_ROW); txt.setForeground(COLOR_TEXTO); txt.setCaretColor(COLOR_ACCENT);
        txt.setBorder(BorderFactory.createCompoundBorder(new LineBorder(COLOR_TABLA_HEAD), new EmptyBorder(5, 5, 5, 5)));
        txt.setFont(FUENTE_STD);
    }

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

    private static class VectorIcon implements Icon {
        public enum Type { ADD, EDIT, DELETE, SEARCH, USER, SETTINGS }

        private final Type type;
        private final int size;
        private final Color color;

        public VectorIcon(Type type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f));

            int center = size / 2;
            x += 2; y += 2;

            switch (type) {
                case ADD:
                    g2.drawLine(x + center, y, x + center, y + size);
                    g2.drawLine(x, y + center, x + size, y + center);
                    break;
                case DELETE:
                    g2.drawLine(x, y, x + size, y + size);
                    g2.drawLine(x + size, y, x, y + size);
                    break;
                case EDIT:
                    Path2D path = new Path2D.Double();
                    path.moveTo(x + size, y);
                    path.lineTo(x + size, y + size * 0.3);
                    path.lineTo(x + size * 0.3, y + size);
                    path.lineTo(x, y + size);
                    path.lineTo(x, y + size * 0.7);
                    path.lineTo(x + size * 0.7, y);
                    path.closePath();
                    g2.fill(path);
                    break;
                case USER:
                    g2.fillOval(x + size/4, y, size/2, size/2);
                    g2.fillArc(x, y + size/2, size, size, 0, 180);
                    break;
                case SEARCH:
                    g2.drawOval(x, y, size - 4, size - 4);
                    g2.drawLine(x + size - 4, y + size - 4, x + size, y + size);
                    break;
                case SETTINGS:
                    g2.drawOval(x + 2, y + 2, size - 4, size - 4);
                    g2.fillOval(x + center - 2, y + center - 2, 4, 4);
                    break;
            }
            g2.dispose();
        }

        @Override public int getIconWidth() { return size + 4; }
        @Override public int getIconHeight() { return size + 4; }
    }
}