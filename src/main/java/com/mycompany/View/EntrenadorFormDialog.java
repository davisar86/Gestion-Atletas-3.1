package com.mycompany.View;

import com.mycompany.atletas.model.Entrenador;
import com.mycompany.atletas.model.EntrenadorService;
import com.mycompany.atletas.util.Validador; // Importamos el Validador

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*; // Necesario para los eventos de teclado

public class EntrenadorFormDialog extends JDialog {

    // --- Colores (Tema Dark) ---
    private final Color COLOR_FONDO = new Color(30, 30, 30);
    private final Color COLOR_ACCENT = new Color(0, 120, 215);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);
    private final Color COLOR_INPUT = new Color(50, 50, 55);
    private final Color COLOR_INPUT_BORDER = new Color(100, 100, 100);

    private final EntrenadorService service;
    private final Entrenador entrenadorEditar; // null si es nuevo
    private boolean guardadoExitoso = false;

    // --- Componentes ---
    private JTextField txtNombre, txtTelefono, txtCorreo, txtLicencia;
    private JComboBox<String> cmbCategoria;

    public EntrenadorFormDialog(Frame parent, EntrenadorService service, Entrenador entrenadorEditar) {
        super(parent, entrenadorEditar == null ? "Registrar Nuevo Entrenador" : "Editar Entrenador", true);
        this.service = service;
        this.entrenadorEditar = entrenadorEditar;

        configurarVentana();
        iniciarComponentes();

        if (entrenadorEditar != null) {
            cargarDatosEnFormulario();
        }
    }

    private void configurarVentana() {
        setSize(600, 550); 
        setResizable(false); 
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO);
    }

    private void iniciarComponentes() {
        // --- Header ---
        String titulo = (entrenadorEditar == null) ? "Nuevo Entrenador" : "Editar Datos Entrenador";
        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_ACCENT);
        lblTitulo.setBorder(new EmptyBorder(20, 0, 20, 0));
        add(lblTitulo, BorderLayout.NORTH);

        // --- Formulario ---
        JPanel panelForm = new JPanel(new GridLayout(0, 2, 20, 20));
        panelForm.setBackground(COLOR_FONDO);
        panelForm.setBorder(new EmptyBorder(30, 40, 30, 40));

        // 1. NOMBRE (Validación: No admite números)
        panelForm.add(crearLabel("Nombre Completo:"));
        txtNombre = crearInput();
        txtNombre.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (Character.isDigit(c)) {
                    e.consume(); // Bloquear número
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });
        panelForm.add(txtNombre);

        // 2. TELÉFONO
        panelForm.add(crearLabel("Teléfono (8 dígitos):"));
        txtTelefono = crearInput();
        panelForm.add(txtTelefono);

        // 3. CORREO
        panelForm.add(crearLabel("Correo Electrónico:"));
        txtCorreo = crearInput();
        panelForm.add(txtCorreo);

        // 4. LICENCIA
        panelForm.add(crearLabel("Licencia Federación:"));
        txtLicencia = crearInput();
        panelForm.add(txtLicencia);

        // 5. CATEGORÍA
        panelForm.add(crearLabel("Categoría Licencia:"));
        String[] cats = {"Nivel 1", "Nivel 2", "Nivel 3", "Nacional", "Internacional"};
        cmbCategoria = crearCombo(cats);
        panelForm.add(cmbCategoria);

        JScrollPane scroll = new JScrollPane(panelForm);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(COLOR_FONDO);
        add(scroll, BorderLayout.CENTER);

        // --- Botones ---
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        panelBotones.setBackground(COLOR_FONDO);
        panelBotones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(60, 60, 60)));

        JButton btnCancelar = crearBotonEstilizado("Cancelar", Color.LIGHT_GRAY);
        btnCancelar.addActionListener(e -> dispose());

        JButton btnGuardar = crearBotonEstilizado("Guardar Entrenador", new Color(70, 160, 70));
        btnGuardar.addActionListener(e -> procesarGuardado());

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);
        
        add(panelBotones, BorderLayout.SOUTH);
    }
    
    // --- VALIDACIÓN PREVIA AL GUARDADO ---
    private boolean validarCampos() {
        // 1. Nombre obligatorio
        if (txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio.", "Campo Vacío", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        // 2. Teléfono CR (Usa tu clase Validador)
        String tel = txtTelefono.getText().trim();
        if (!tel.isEmpty() && !Validador.esTelefonoCRValido(tel)) {
            JOptionPane.showMessageDialog(this, "El teléfono debe ser un número válido de 8 dígitos.", "Formato Incorrecto", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        // 3. Correo (Usa tu clase Validador)
        String correo = txtCorreo.getText().trim();
        if (!correo.isEmpty() && !Validador.esCorreoValido(correo)) {
            JOptionPane.showMessageDialog(this, "El formato del correo no es válido.", "Formato Incorrecto", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        // 4. Licencia obligatoria
        if (txtLicencia.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "La licencia federativa es obligatoria.", "Campo Vacío", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        return true;
    }

    private void procesarGuardado() {
        // Paso 1: Validar antes de llamar al servicio
        if (!validarCampos()) {
            return; // Detener si hay errores
        }

        // Recolección de datos
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();
        String licencia = txtLicencia.getText().trim();
        String categoria = (String) cmbCategoria.getSelectedItem();

        String error;

        // Llamada al Service
        if (entrenadorEditar == null) {
            // CREAR
            error = service.crearEntrenador(nombre, telefono, correo, licencia, categoria);
        } else {
            // ACTUALIZAR
            error = service.actualizarEntrenador(entrenadorEditar, nombre, telefono, correo, licencia, categoria);
        }

        // Respuesta
        if (error == null) {
            JOptionPane.showMessageDialog(this, "¡Entrenador guardado correctamente!");
            guardadoExitoso = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, error, "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarDatosEnFormulario() {
        txtNombre.setText(entrenadorEditar.getNombre());
        txtTelefono.setText(entrenadorEditar.getTelefono());
        txtCorreo.setText(entrenadorEditar.getCorreo());
        txtLicencia.setText(entrenadorEditar.getLicenciaFederacion());
        cmbCategoria.setSelectedItem(entrenadorEditar.getCategoriaLicencia());
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    // --- Helpers UI ---

    private JLabel crearLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(COLOR_TEXTO);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return lbl;
    }

    private JTextField crearInput() {
        JTextField txt = new JTextField();
        txt.setBackground(COLOR_INPUT);
        txt.setForeground(COLOR_TEXTO);
        txt.setCaretColor(COLOR_ACCENT);
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txt.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_INPUT_BORDER), new EmptyBorder(8, 8, 8, 8)));
        return txt;
    }

    private JComboBox<String> crearCombo(String[] items) {
        JComboBox<String> cmb = new JComboBox<>(items);
        cmb.setBackground(Color.WHITE);
        cmb.setForeground(Color.BLACK);
        cmb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return cmb;
    }

    private JButton crearBotonEstilizado(String texto, Color bg) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                if (getModel().isArmed()) {
                    g.setColor(bg.darker());
                } else {
                    g.setColor(bg);
                }
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        btn.setBackground(bg);
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 25, 10, 25));
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}