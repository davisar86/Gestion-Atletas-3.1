package com.mycompany.View;

import com.mycompany.atletas.controller.AtletaController;
import com.mycompany.atletas.controller.DetallesAtletaController;
import com.mycompany.atletas.model.Atleta;
import com.mycompany.atletas.model.MedidaFisica;
import com.mycompany.atletas.model.Posicion;
import com.mycompany.atletas.model.Torneo;
import com.mycompany.atletas.util.Validador; 

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*; 
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects; 

public class AtletaFormDialog extends JDialog {

    // --- Colores ---
    private final Color COLOR_FONDO = new Color(30, 30, 30);
    private final Color COLOR_PANEL_INTERNO = new Color(40, 40, 45);
    private final Color COLOR_ACCENT = new Color(0, 120, 215);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);
    private final Color COLOR_INPUT = new Color(50, 50, 55);
    private final Color COLOR_INPUT_BORDER = new Color(100, 100, 100);

    // --- Controladores ---
    private final AtletaController controller;
    private final DetallesAtletaController detallesController;
    
    private final Atleta atletaEditar; 
    private boolean guardadoExitoso = false;

    // --- Componentes ---
    private JTextField txtNombre, txtCedula, txtDireccion, txtTelefono, txtCorreo;
    private JTextField txtNacimiento, txtIngreso;
    private JTextField txtIdEntrenador; 
    private JComboBox<String> cmbSexo, cmbLateralidad, cmbEstado, cmbFederado;
    private JComboBox<String> cmbCategoria;
    
    // Medidas
    private JTextField txtEstatura, txtPeso, txtEnvergadura, txtSaltoP, txtSaltoA;
    private DefaultTableModel modeloTablaMedidas;
    
    // Deportivo
    private JComboBox<String> cmbPosiciones;
    private DefaultListModel<String> modeloListaPosiciones;
    private JComboBox<String> cmbTorneos; 
    private DefaultTableModel modeloTablaTorneos;
    private JTable tablaTorneos; 

    private final Map<String, Integer> mapaCategorias = new HashMap<>();
    private final Map<String, Integer> mapaPosiciones = new HashMap<>(); 
    private final Map<String, Integer> mapaTorneos = new HashMap<>(); 

    public AtletaFormDialog(Frame parent, AtletaController controller, Atleta atletaEditar) {
        super(parent, atletaEditar == null ? "Registrar Nuevo Atleta" : "Ficha Técnica del Atleta", true);
        this.controller = controller;
        this.detallesController = new DetallesAtletaController(); 
        this.atletaEditar = atletaEditar;
        
        mapaCategorias.put("Mini (8-11 años)", 1);
        mapaCategorias.put("Infantil (12-13 años)", 2);
        mapaCategorias.put("Juvenil (14-17 años)", 3);

        configurarVentana();
        iniciarComponentes();
        
        if (atletaEditar != null) {
            cargarDatosGenerales();
            cargarDatosMedidas();
            cargarDatosDeportivos();
        }
    }

    private void configurarVentana() {
        setSize(750, 620);
        setResizable(false); // TAMAÑO BLOQUEADO
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO);
    }

    private void iniciarComponentes() {
        // Header
        String titulo = (atletaEditar == null) ? "Registro de Nuevo Atleta" : ("Editando a: " + atletaEditar.getNombre());
        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_ACCENT);
        lblTitulo.setBorder(new EmptyBorder(15, 0, 15, 0));
        add(lblTitulo, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(Color.WHITE); 
        tabbedPane.setForeground(Color.BLACK); 
        
        tabbedPane.addTab("Datos Personales", crearPanelDatosGenerales());
        tabbedPane.addTab("Medidas Físicas", crearPanelMedidas());
        tabbedPane.addTab("Perfil Deportivo", crearPanelDeportivo());

        if (atletaEditar == null) {
            tabbedPane.setEnabledAt(1, false);
            tabbedPane.setEnabledAt(2, false);
            tabbedPane.setToolTipTextAt(1, "Guarde el atleta primero");
            tabbedPane.setToolTipTextAt(2, "Guarde el atleta primero");
        }

        add(tabbedPane, BorderLayout.CENTER);

        // Footer
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        panelBotones.setBackground(COLOR_FONDO);
        panelBotones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(60,60,60)));

        JButton btnCancelar = crearBotonEstilizado("Cerrar", Color.LIGHT_GRAY);
        btnCancelar.addActionListener(e -> dispose());

        JButton btnGuardar = crearBotonEstilizado("Guardar Datos Generales", new Color(70, 160, 70));
        btnGuardar.addActionListener(e -> procesarGuardadoGeneral());

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);

        add(panelBotones, BorderLayout.SOUTH);
    }

    // ========================================================================
    // TAB 1: DATOS GENERALES
    // ========================================================================
    private JPanel crearPanelDatosGenerales() {
        JPanel panelWrapper = new JPanel(new BorderLayout());
        panelWrapper.setBackground(COLOR_FONDO);
        
        JPanel panelForm = new JPanel(new GridLayout(0, 2, 20, 20)); 
        panelForm.setBackground(COLOR_FONDO);
        panelForm.setBorder(new EmptyBorder(20, 40, 20, 40));

        // 1. NOMBRE (CON RESTRICCIÓN DE NÚMEROS)
        panelForm.add(crearLabel("Nombre Completo:"));
        txtNombre = crearInput();
        txtNombre.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                // Si es dígito, lo consumimos (no se escribe) y suena bip
                if (Character.isDigit(c)) {
                    e.consume();
                    Toolkit.getDefaultToolkit().beep(); 
                }
            }
        });
        panelForm.add(txtNombre);

        panelForm.add(crearLabel("Cédula / ID:"));
        txtCedula = crearInput(); panelForm.add(txtCedula);

        panelForm.add(crearLabel("Teléfono (8 dígitos):"));
        txtTelefono = crearInput(); panelForm.add(txtTelefono);
        
        panelForm.add(crearLabel("Correo Electrónico:"));
        txtCorreo = crearInput(); panelForm.add(txtCorreo);

        panelForm.add(crearLabel("Dirección:"));
        txtDireccion = crearInput(); panelForm.add(txtDireccion);

        // 2. FECHA NACIMIENTO (SIN CALENDARIO, SOLO TEXTO)
        panelForm.add(crearLabel("Fecha Nacimiento (dd/mm/yyyy):"));
        txtNacimiento = crearInput();
        txtNacimiento.setToolTipText("Ejemplo: 25/12/2000");
        panelForm.add(txtNacimiento);

        panelForm.add(crearLabel("Sexo:"));
        cmbSexo = crearCombo(new String[]{"M", "F"}); panelForm.add(cmbSexo);

        panelForm.add(crearLabel("Lateralidad:"));
        cmbLateralidad = crearCombo(new String[]{"Derecho", "Zurdo", "Ambi."}); panelForm.add(cmbLateralidad);

        panelForm.add(crearLabel("Categoría:"));
        String[] opcionesCat = {"Mini (8-11 años)", "Infantil (12-13 años)", "Juvenil (14-17 años)"};
        cmbCategoria = crearCombo(opcionesCat); panelForm.add(cmbCategoria);

        panelForm.add(crearLabel("ID Entrenador:"));
        txtIdEntrenador = crearInput(); panelForm.add(txtIdEntrenador);

        panelForm.add(crearLabel("Estado:"));
        cmbEstado = crearCombo(new String[]{"Activo", "Inactivo"}); panelForm.add(cmbEstado);

        panelForm.add(crearLabel("¿Es Federado?:"));
        cmbFederado = crearCombo(new String[]{"Si", "No"}); panelForm.add(cmbFederado);
        
        // 3. FECHA INGRESO (SIN CALENDARIO, SOLO TEXTO)
        panelForm.add(crearLabel("Fecha Ingreso (dd/mm/yyyy):"));
        txtIngreso = crearInput();
        if(atletaEditar == null) {
            txtIngreso.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
        panelForm.add(txtIngreso);

        JScrollPane scroll = new JScrollPane(panelForm);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(COLOR_FONDO);
        panelWrapper.add(scroll, BorderLayout.CENTER);
        return panelWrapper;
    }

    // ========================================================================
    // TAB 2: MEDIDAS FÍSICAS
    // ========================================================================
    private JPanel crearPanelMedidas() {
        JPanel panelMain = new JPanel(new BorderLayout(10, 10));
        panelMain.setBackground(COLOR_FONDO);
        panelMain.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel panelInput = new JPanel(new GridLayout(2, 6, 5, 5));
        panelInput.setBackground(COLOR_PANEL_INTERNO);
        panelInput.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_ACCENT), "Registrar Nueva Medida", 0, 0, 
                new Font("Segoe UI", Font.BOLD, 12), COLOR_TEXTO));

        panelInput.add(crearLabelSmall("Estatura (cm)"));
        panelInput.add(crearLabelSmall("Peso (kg)"));
        panelInput.add(crearLabelSmall("Envergadura"));
        panelInput.add(crearLabelSmall("Salto Pasivo"));
        panelInput.add(crearLabelSmall("Salto Activo"));
        panelInput.add(new JLabel("")); 

        txtEstatura = crearInputSmall(); panelInput.add(txtEstatura);
        txtPeso = crearInputSmall(); panelInput.add(txtPeso);
        txtEnvergadura = crearInputSmall(); panelInput.add(txtEnvergadura);
        txtSaltoP = crearInputSmall(); panelInput.add(txtSaltoP);
        txtSaltoA = crearInputSmall(); panelInput.add(txtSaltoA);
        
        JButton btnAddMedida = crearBotonEstilizado("+", COLOR_ACCENT);
        btnAddMedida.setToolTipText("Guardar Medida");
        btnAddMedida.addActionListener(e -> agregarNuevaMedida());
        panelInput.add(btnAddMedida);

        panelMain.add(panelInput, BorderLayout.NORTH);

        String[] cols = {"Fecha", "Estatura", "Peso", "Envergadura", "S. Pasivo", "S. Activo"};
        modeloTablaMedidas = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tabla = new JTable(modeloTablaMedidas);
        estilizarTablaInterna(tabla); 
        
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(COLOR_FONDO);
        panelMain.add(scroll, BorderLayout.CENTER);
        
        return panelMain;
    }

    // ========================================================================
    // TAB 3: PERFIL DEPORTIVO
    // ========================================================================
    private JPanel crearPanelDeportivo() {
        JPanel panelMain = new JPanel(new GridLayout(1, 2, 20, 0)); 
        panelMain.setBackground(COLOR_FONDO);
        panelMain.setBorder(new EmptyBorder(15, 15, 15, 15));

        // IZQ: POSICIONES
        JPanel pPos = new JPanel(new BorderLayout(5, 5));
        pPos.setBackground(COLOR_PANEL_INTERNO);
        pPos.setBorder(BorderFactory.createTitledBorder(null, "Posiciones de Juego", 0, 0, new Font("Segoe UI", Font.BOLD, 14), COLOR_TEXTO));

        JPanel pAddPos = new JPanel(new BorderLayout(5, 0));
        pAddPos.setBackground(COLOR_PANEL_INTERNO);
        cmbPosiciones = crearCombo(new String[]{}); 
        JButton btnAddPos = crearBotonEstilizado("+", COLOR_ACCENT);
        btnAddPos.setPreferredSize(new Dimension(45, 30));
        btnAddPos.addActionListener(e -> agregarPosicionAtleta());
        pAddPos.add(cmbPosiciones, BorderLayout.CENTER);
        pAddPos.add(btnAddPos, BorderLayout.EAST);
        pPos.add(pAddPos, BorderLayout.NORTH);

        modeloListaPosiciones = new DefaultListModel<>();
        JList<String> listPos = new JList<>(modeloListaPosiciones);
        listPos.setBackground(COLOR_INPUT);
        listPos.setForeground(COLOR_TEXTO);
        pPos.add(new JScrollPane(listPos), BorderLayout.CENTER);
        JButton btnDelPos = crearBotonEstilizado("Quitar Seleccionada", new Color(150, 40, 40));
        btnDelPos.addActionListener(e -> quitarPosicionSeleccionada(listPos.getSelectedValue()));
        pPos.add(btnDelPos, BorderLayout.SOUTH);

        // DER: TORNEOS
        JPanel pTor = new JPanel(new BorderLayout(5, 5));
        pTor.setBackground(COLOR_PANEL_INTERNO);
        pTor.setBorder(BorderFactory.createTitledBorder(null, "Historial Torneos", 0, 0, new Font("Segoe UI", Font.BOLD, 14), COLOR_TEXTO));

        JPanel pAddTor = new JPanel(new BorderLayout(5, 0));
        pAddTor.setBackground(COLOR_PANEL_INTERNO);
        cmbTorneos = crearCombo(new String[]{}); 
        JButton btnAddTor = crearBotonEstilizado("+", COLOR_ACCENT);
        btnAddTor.setPreferredSize(new Dimension(45, 30));
        btnAddTor.setToolTipText("Inscribir en Torneo");
        btnAddTor.addActionListener(e -> agregarTorneoAtleta());
        pAddTor.add(cmbTorneos, BorderLayout.CENTER);
        pAddTor.add(btnAddTor, BorderLayout.EAST);
        pTor.add(pAddTor, BorderLayout.NORTH);

        String[] cols = {"ID", "Torneo", "Año", "Nacional"};
        modeloTablaTorneos = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tablaTorneos = new JTable(modeloTablaTorneos);
        estilizarTablaInterna(tablaTorneos);
        tablaTorneos.getColumnModel().getColumn(0).setMaxWidth(30); 
        pTor.add(new JScrollPane(tablaTorneos), BorderLayout.CENTER);
        
        JButton btnDelTor = crearBotonEstilizado("Retirar de Torneo", new Color(150, 40, 40));
        btnDelTor.addActionListener(e -> quitarTorneoSeleccionado());
        pTor.add(btnDelTor, BorderLayout.SOUTH);
        
        panelMain.add(pPos);
        panelMain.add(pTor);
        return panelMain;
    }

    // ========================================================================
    // LÓGICA DE NEGOCIO
    // ========================================================================

    private boolean validarFormularioCompleto() {
        if (txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!Validador.esCedulaCRValida(txtCedula.getText())) {
            JOptionPane.showMessageDialog(this, "La cédula debe tener 9 dígitos numéricos.", "Error Cédula", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        String telefono = txtTelefono.getText();
        if (!telefono.isEmpty() && !Validador.esTelefonoCRValido(telefono)) {
            JOptionPane.showMessageDialog(this, "El teléfono debe ser válido (8 dígitos).", "Error Teléfono", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!txtCorreo.getText().isEmpty() && !Validador.esCorreoValido(txtCorreo.getText())) {
            JOptionPane.showMessageDialog(this, "Correo inválido.", "Error Correo", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!Validador.esFechaValida(txtNacimiento.getText())) {
            JOptionPane.showMessageDialog(this, "Fecha nacimiento inválida (dd/MM/yyyy).", "Error Fecha", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!Validador.esFechaValida(txtIngreso.getText())) {
            JOptionPane.showMessageDialog(this, "Fecha ingreso inválida (dd/MM/yyyy).", "Error Fecha", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void procesarGuardadoGeneral() {
        if (!validarFormularioCompleto()) return;

        try {
            Atleta a = (atletaEditar == null) ? new Atleta() : atletaEditar;
            a.setNombre(txtNombre.getText().trim());
            a.setCedula(txtCedula.getText().trim());
            a.setTelefono(txtTelefono.getText().trim());
            a.setCorreo(txtCorreo.getText().trim());
            a.setDireccion(txtDireccion.getText().trim());
            a.setFechaNacimiento(txtNacimiento.getText().trim());
            a.setSexo((String) cmbSexo.getSelectedItem());
            a.setLateralidad((String) cmbLateralidad.getSelectedItem());
            a.setEstado((String) cmbEstado.getSelectedItem());
            a.setEsFederado((String) cmbFederado.getSelectedItem());
            a.setFechaIngresoAsociacion(txtIngreso.getText().trim());

            String catTexto = (String) cmbCategoria.getSelectedItem();
            a.setIdCategoria(mapaCategorias.get(catTexto));
            
            String entrenadorTxt = txtIdEntrenador.getText().trim();
            a.setIdEntrenador(entrenadorTxt.isEmpty() ? 0 : Integer.parseInt(entrenadorTxt));

            boolean exito;
            if (atletaEditar == null) exito = controller.crearAtleta(a);
            else exito = controller.actualizarAtleta(a); 

            if (exito) {
                JOptionPane.showMessageDialog(this, "Datos guardados correctamente.");
                guardadoExitoso = true;
                if(atletaEditar == null) dispose(); 
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar en BD.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error crítico: " + ex.getMessage());
        }
    }

    private void agregarNuevaMedida() {
        if (atletaEditar == null) return;
        try {
            MedidaFisica m = new MedidaFisica();
            m.setIdAtleta(atletaEditar.getId());
            m.setFechaMedicion(LocalDate.now().toString());
            m.setEstaturaCm(Double.parseDouble(txtEstatura.getText()));
            m.setPesoKg(Double.parseDouble(txtPeso.getText()));
            m.setEnvergaduraCm(Double.parseDouble(txtEnvergadura.getText()));
            m.setSaltoPasivoCm(Double.parseDouble(txtSaltoP.getText()));
            m.setSaltoActivoCm(Double.parseDouble(txtSaltoA.getText()));
            m.setDistanciaBloqueoCm(0); 
            if (detallesController.guardarNuevaMedida(m)) {
                cargarDatosMedidas();
                txtEstatura.setText(""); txtPeso.setText(""); 
                JOptionPane.showMessageDialog(this, "Medida registrada.");
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar medida.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Datos numéricos inválidos.");
        }
    }
    
    private void agregarPosicionAtleta() {
        if (atletaEditar == null) return;
        String nombrePos = (String) cmbPosiciones.getSelectedItem();
        if (nombrePos == null) return;
        int idPos = mapaPosiciones.get(nombrePos);
        if (detallesController.agregarPosicion(atletaEditar.getId(), idPos)) cargarDatosDeportivos();
    }
    
    private void quitarPosicionSeleccionada(String nombrePos) {
        if (atletaEditar == null || nombrePos == null) return;
        int idPos = mapaPosiciones.get(nombrePos);
        if (detallesController.quitarPosicion(atletaEditar.getId(), idPos)) cargarDatosDeportivos();
    }
    
    private void agregarTorneoAtleta() {
        if (atletaEditar == null) return;
        String nombreTorneo = (String) cmbTorneos.getSelectedItem();
        if (nombreTorneo == null) return;
        int idTorneo = mapaTorneos.get(nombreTorneo);
        if (detallesController.inscribirEnTorneo(atletaEditar.getId(), idTorneo)) {
            cargarDatosDeportivos(); 
            JOptionPane.showMessageDialog(this, "Atleta inscrito en el torneo.");
        } else {
            JOptionPane.showMessageDialog(this, "El atleta ya está inscrito o hubo un error.");
        }
    }
    
    private void quitarTorneoSeleccionado() {
        int fila = tablaTorneos.getSelectedRow();
        if (fila == -1) { JOptionPane.showMessageDialog(this, "Selecciona un torneo."); return; }
        int idTorneo = Integer.parseInt(tablaTorneos.getValueAt(fila, 0).toString());
        if (detallesController.retirarDeTorneo(atletaEditar.getId(), idTorneo)) cargarDatosDeportivos();
    }

    // --- Carga de Datos ---
    private void cargarDatosGenerales() {
        txtNombre.setText(atletaEditar.getNombre());
        txtCedula.setText(atletaEditar.getCedula());
        txtTelefono.setText(atletaEditar.getTelefono());
        txtCorreo.setText(atletaEditar.getCorreo());
        txtDireccion.setText(atletaEditar.getDireccion());
        txtNacimiento.setText(atletaEditar.getFechaNacimiento());
        txtIngreso.setText(atletaEditar.getFechaIngresoAsociacion());
        txtIdEntrenador.setText(String.valueOf(atletaEditar.getIdEntrenador()));
        cmbSexo.setSelectedItem(atletaEditar.getSexo());
        cmbLateralidad.setSelectedItem(atletaEditar.getLateralidad());
        cmbEstado.setSelectedItem(atletaEditar.getEstado());
        cmbFederado.setSelectedItem(atletaEditar.getEsFederado());
        for (Map.Entry<String, Integer> entry : mapaCategorias.entrySet()) {
            if (Objects.equals(entry.getValue(), atletaEditar.getIdCategoria())) {
                cmbCategoria.setSelectedItem(entry.getKey()); break;
            }
        }
    }
    
    private void cargarDatosMedidas() {
        modeloTablaMedidas.setRowCount(0);
        java.util.List<MedidaFisica> lista = detallesController.obtenerHistorialMedidas(atletaEditar.getId());
        for (MedidaFisica m : lista) modeloTablaMedidas.addRow(new Object[]{m.getFechaMedicion(), m.getEstaturaCm(), m.getPesoKg(), m.getEnvergaduraCm(), m.getSaltoPasivoCm(), m.getSaltoActivoCm()});
    }
    
    private void cargarDatosDeportivos() {
        cmbPosiciones.removeAllItems(); mapaPosiciones.clear();
        for (Posicion p : detallesController.obtenerCatalogoPosiciones()) {
            cmbPosiciones.addItem(p.getNombrePosicion()); mapaPosiciones.put(p.getNombrePosicion(), p.getIdPosicion());
        }
        cmbTorneos.removeAllItems(); mapaTorneos.clear();
        for (Torneo t : detallesController.obtenerCatalogoTorneos()) {
            String label = t.getNombreTorneo() + " (" + t.getAnio() + ")";
            cmbTorneos.addItem(label); mapaTorneos.put(label, t.getIdTorneo());
        }
        modeloListaPosiciones.clear();
        for (Posicion p : detallesController.obtenerPosicionesDeAtleta(atletaEditar.getId())) modeloListaPosiciones.addElement(p.getNombrePosicion());
        modeloTablaTorneos.setRowCount(0);
        for (Torneo t : detallesController.obtenerTorneosDeAtleta(atletaEditar.getId())) modeloTablaTorneos.addRow(new Object[]{t.getIdTorneo(), t.getNombreTorneo(), t.getAnio(), t.getEsNacional()});
    }
    
    public boolean isGuardadoExitoso() { return guardadoExitoso; }

    // --- Helpers UI ---
    private JLabel crearLabel(String texto) {
        JLabel lbl = new JLabel(texto); lbl.setForeground(COLOR_TEXTO); lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14)); return lbl;
    }
    private JLabel crearLabelSmall(String texto) {
        JLabel lbl = new JLabel(texto); lbl.setForeground(COLOR_TEXTO); lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11)); return lbl;
    }
    private JTextField crearInput() {
        JTextField txt = new JTextField();
        txt.setBackground(COLOR_INPUT); txt.setForeground(COLOR_TEXTO); txt.setCaretColor(COLOR_ACCENT);
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txt.setBorder(BorderFactory.createCompoundBorder(new LineBorder(COLOR_INPUT_BORDER), new EmptyBorder(8, 8, 8, 8)));
        return txt;
    }
    private JTextField crearInputSmall() {
        JTextField txt = new JTextField();
        txt.setBackground(COLOR_INPUT); txt.setForeground(COLOR_TEXTO); txt.setCaretColor(COLOR_ACCENT);
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txt.setBorder(BorderFactory.createCompoundBorder(new LineBorder(COLOR_INPUT_BORDER), new EmptyBorder(4, 4, 4, 4)));
        return txt;
    }
    private JComboBox<String> crearCombo(String[] items) {
        JComboBox<String> cmb = new JComboBox<>(items);
        cmb.setBackground(Color.WHITE); cmb.setForeground(Color.BLACK); cmb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return cmb;
    }
    private JButton crearBotonEstilizado(String texto, Color bg) {
        JButton btn = new JButton(texto) {
            protected void paintComponent(Graphics g) {
                if (getModel().isArmed()) g.setColor(bg.darker()); else g.setColor(bg);
                g.fillRect(0, 0, getWidth(), getHeight()); super.paintComponent(g);
            }
        };
        btn.setBackground(bg); btn.setForeground(Color.BLACK); btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false); btn.setBorder(new EmptyBorder(10, 25, 10, 25)); btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
    
    private void estilizarTablaInterna(JTable tabla) {
        tabla.setBackground(COLOR_INPUT); tabla.setForeground(COLOR_TEXTO); tabla.setGridColor(Color.GRAY);
        tabla.setRowHeight(25);
        tabla.getTableHeader().setBackground(Color.LIGHT_GRAY);
        tabla.getTableHeader().setForeground(Color.BLACK);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        ((DefaultTableCellRenderer)tabla.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);
    }
}