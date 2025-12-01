package com.mycompany.View;

import com.mycompany.atletas.model.Torneo;
import com.mycompany.atletas.model.TorneoService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.Year;

public class TorneoFormDialog extends JDialog {

    private final Color COLOR_FONDO = new Color(30, 30, 30);
    private final Color COLOR_ACCENT = new Color(0, 120, 215);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);
    private final Color COLOR_INPUT = new Color(50, 50, 55);
    
    private final TorneoService service;
    private final Torneo torneoEditar;
    private boolean guardadoExitoso = false;

    private JTextField txtNombre, txtAnio;
    private JCheckBox chkNacional;

    public TorneoFormDialog(Frame parent, TorneoService service, Torneo torneoEditar) {
        super(parent, torneoEditar == null ? "Nuevo Torneo" : "Editar Torneo", true);
        this.service = service;
        this.torneoEditar = torneoEditar;
        
        setSize(400, 350);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(COLOR_FONDO);
        setLayout(new BorderLayout());
        
        iniciarComponentes();
        
        if (torneoEditar != null) {
            txtNombre.setText(torneoEditar.getNombreTorneo());
            txtAnio.setText(String.valueOf(torneoEditar.getAnio()));
            chkNacional.setSelected("Si".equals(torneoEditar.getEsNacional()));
        }
    }

    private void iniciarComponentes() {
        // Título
        JLabel lblTitulo = new JLabel("Datos del Torneo", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(COLOR_ACCENT);
        lblTitulo.setBorder(new EmptyBorder(20, 0, 20, 0));
        add(lblTitulo, BorderLayout.NORTH);
        
        // Formulario
        JPanel pForm = new JPanel(new GridLayout(0, 1, 10, 5));
        pForm.setBackground(COLOR_FONDO);
        pForm.setBorder(new EmptyBorder(10, 40, 10, 40));
        
        pForm.add(crearLabel("Nombre del Torneo:"));
        txtNombre = crearInput();
        pForm.add(txtNombre);
        
        pForm.add(crearLabel("Año:"));
        txtAnio = crearInput();
        txtAnio.setText(String.valueOf(Year.now().getValue()));
        pForm.add(txtAnio);
        
        pForm.add(new JLabel("")); // Espacio
        chkNacional = new JCheckBox("¿Es Torneo Nacional?");
        chkNacional.setBackground(COLOR_FONDO);
        chkNacional.setForeground(COLOR_TEXTO);
        chkNacional.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pForm.add(chkNacional);
        
        add(pForm, BorderLayout.CENTER);
        
        // Botones
        JPanel pBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pBtn.setBackground(COLOR_FONDO);
        pBtn.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setBackground(new Color(70, 160, 70));
        btnGuardar.setForeground(Color.BLACK);
        btnGuardar.addActionListener(e -> guardar());
        
        pBtn.add(btnGuardar);
        add(pBtn, BorderLayout.SOUTH);
    }
    
    private void guardar() {
        String error;
        if (torneoEditar == null) {
            error = service.crearTorneo(txtNombre.getText(), txtAnio.getText(), chkNacional.isSelected());
        } else {
            error = service.actualizarTorneo(torneoEditar, txtNombre.getText(), txtAnio.getText(), chkNacional.isSelected());
        }
        
        if (error == null) {
            guardadoExitoso = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, error);
        }
    }
    
    public boolean isGuardadoExitoso() { return guardadoExitoso; }

    private JLabel crearLabel(String t) {
        JLabel l = new JLabel(t); l.setForeground(COLOR_TEXTO); return l;
    }
    private JTextField crearInput() {
        JTextField t = new JTextField(); 
        t.setBackground(COLOR_INPUT); t.setForeground(COLOR_TEXTO); t.setCaretColor(COLOR_ACCENT);
        t.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        return t;
    }
}