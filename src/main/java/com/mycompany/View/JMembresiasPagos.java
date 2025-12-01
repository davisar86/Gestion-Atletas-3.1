package com.mycompany.View;

import com.mycompany.atletas.model.*;
import com.toedter.calendar.JDateChooser;

import java.awt.Color;
import java.awt.Font;
import java.text.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.table.*;

public class JMembresiasPagos extends javax.swing.JPanel {

    private Atleta atleta;
    private MembresiaService membresiaService;
    private PagoMensualService pagoService;
    private Membresia membresiaActual;
    private DefaultTableModel tablaModel;

    private final SimpleDateFormat SDF_DMY = new SimpleDateFormat("dd/MM/yyyy");
    private final SimpleDateFormat SDF_ISO = new SimpleDateFormat("yyyy-MM-dd");

    public JMembresiasPagos(Atleta atleta, MembresiaService membresiaService, PagoMensualService pagoService) {
        initComponents();
        this.atleta = atleta;
        this.membresiaService = membresiaService;
        this.pagoService = pagoService;
        tablaModel = new DefaultTableModel(
                new Object[][]{},
                new String[]{"Mes", "Estado", "Monto", "Fecha pago"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla.setModel(tablaModel);

        aplicarEstiloBotones();
        estiloTabla(tabla);

        cargarInfoAtleta();
        refrescarMembresia();
        cargarAnnos();
        try {
            if (cbAnnos.getSelectedItem() != null) {
                cargarPagosParaAnio(Integer.parseInt(cbAnnos.getSelectedItem().toString()));
            }
        } catch (Exception ex) {
            cargarPagosParaAnio(java.time.LocalDate.now().getYear());
        }
    }

    // auxiliar
    public void setAtleta(Atleta atleta) {
        this.atleta = atleta;
        cargarInfoAtleta();
        refrescarMembresia();
        cargarAnnos();
        try {
            if (cbAnnos.getSelectedItem() != null) {
                cargarPagosParaAnio(Integer.parseInt(cbAnnos.getSelectedItem().toString()));
            }
        } catch (Exception ex) {
            cargarPagosParaAnio(java.time.LocalDate.now().getYear());
        }
    }

    private String formatoFecha(Date d) {
        if (d == null) {
            return null;
        }
        return SDF_DMY.format(d);
    }

    private void cargarInfoAtleta() {
        if (atleta != null) {
            lblInfoAtleta.setText(String.format("ATLETA: %s  |  Cédula: %s", atleta.getNombre(), atleta.getCedula()));
        } else {
            lblInfoAtleta.setText("ATLETA: -");
        }
    }

    private Date parseFechaFlexible(String fecha) {
        if (fecha == null || fecha.isBlank()) {
            return null;
        }
        try {
            return SDF_DMY.parse(fecha);
        } catch (Exception ignored) {
        }
        try {
            return SDF_ISO.parse(fecha);
        } catch (Exception ignored) {
        }

        return null;
    }

    private int getYearFromDate(Date d) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.setTime(d);
        return c.get(java.util.Calendar.YEAR);
    }

    private java.time.LocalDate toLocalDate(Date d) {
        if (d == null) {
            return null;
        }
        return d.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
    }

    private void refrescarMembresia() {
        if (atleta == null || membresiaService == null) {
            membresiaActual = null;
            lblEstado.setText("Estado: -");
            lblInicio.setText("Inicio: -");
            lblFin.setText("Fin: -");
            btnCrearMembresia.setEnabled(false);
            btnCerrarMembresia.setEnabled(false);
            return;
        }
        membresiaActual = membresiaService.obtenerActiva(atleta.getId());
        if (membresiaActual == null) {
            lblEstado.setText("Estado: Ninguna");
            lblInicio.setText("Inicio: -------");
            lblFin.setText("Fin: ------");
            btnCrearMembresia.setEnabled(true);
            btnCerrarMembresia.setEnabled(false);
        } else {
            String estado = membresiaActual.getEstado() == null ? "-" : membresiaActual.getEstado();
            lblEstado.setText("Estado: " + estado);
            lblInicio.setText("Inicio: " + (membresiaActual.getFechaInicio() == null ? "-------" : membresiaActual.getFechaInicio()));
            lblFin.setText("Fin: " + (membresiaActual.getFechaFin() == null || membresiaActual.getFechaFin().isBlank() ? "------" : membresiaActual.getFechaFin()));
            btnCrearMembresia.setEnabled(false);
            btnCerrarMembresia.setEnabled(true);
        }
    }

    // ---------------------------
    // Cargar años en combobox (aun defectuoso)
    // ---------------------------
    private void cargarAnnos() {
        cbAnnos.removeAllItems();
        int current = java.time.LocalDate.now().getYear();

        if (membresiaActual != null && membresiaActual.getFechaInicio() != null) {
            Date dIni = parseFechaFlexible(membresiaActual.getFechaInicio());
            Date dFin = parseFechaFlexible(membresiaActual.getFechaFin());
            int yearIni = (dIni == null) ? current : getYearFromDate(dIni);
            int yearFin = (dFin == null) ? current : getYearFromDate(dFin);
            if (yearFin < yearIni) {
                yearFin = current;
            }
            for (int y = yearFin; y >= yearIni; y--) {
                cbAnnos.addItem(String.valueOf(y));
            }
            if (current <= yearFin && current >= yearIni) {
                cbAnnos.setSelectedItem(String.valueOf(current));
            } else {
                cbAnnos.setSelectedItem(String.valueOf(yearFin));
            }
            return;
        }

        for (int a = current; a >= current - 5; a--) {
            cbAnnos.addItem(String.valueOf(a));
        }
        cbAnnos.setSelectedItem(String.valueOf(current));
    }

    // ---------------------------
    // Cargar pagos y estados
    // ---------------------------
    private void cargarPagosParaAnio(int anio) {
        tablaModel.setRowCount(0);
        if (membresiaActual == null) {
            for (int m = 1; m <= 12; m++) {
                tablaModel.addRow(new Object[]{mesNombre(m), "Sin membresía", "", ""});
            }
            return;
        }

        Date inicio = parseFechaFlexible(membresiaActual.getFechaInicio());
        Date fin = parseFechaFlexible(membresiaActual.getFechaFin());

        List<PagoMensual> pagos = pagoService.listarPagosPorMembresiaYAnio(membresiaActual.getIdMembresia(), anio);
        PagoMensual[] pagosPorMes = new PagoMensual[13];
        if (pagos != null) {
            for (PagoMensual p : pagos) {
                int mes = p.getMes();
                if (mes >= 1 && mes <= 12) {
                    pagosPorMes[mes] = p;
                }
            }
        }

        for (int m = 1; m <= 12; m++) {
            boolean dentro = mesDentroPeriodo(m, anio, inicio, fin);
            if (!dentro) {
                tablaModel.addRow(new Object[]{mesNombre(m), "Sin membresía", "", ""});
                continue;
            }

            PagoMensual p = pagosPorMes[m];
            if (p != null) {
                String estadoBackend = p.getEstadoPago();
                String estadoFinal;
                if ((p.getFechaPago() == null || p.getFechaPago().isBlank()) && inferirEstadoPorFecha(m, anio).equals("Atrasado")) {
                    estadoFinal = "Atrasado";
                } else if (estadoBackend != null && !estadoBackend.isBlank()) {
                    estadoFinal = estadoBackend;
                } else {
                    estadoFinal = inferirEstadoPorFecha(m, anio);
                }
                tablaModel.addRow(new Object[]{mesNombre(m), estadoFinal, p.getMonto(), p.getFechaPago() == null ? "" : p.getFechaPago()});
            } else {
                String estado = inferirEstadoPorFecha(m, anio);
                tablaModel.addRow(new Object[]{mesNombre(m), estado, "", ""});
            }
        }
    }

    // para que no edite fuera del periodo agregado
    private boolean mesDentroPeriodo(int mes, int anio, Date inicio, Date fin) {
        java.time.LocalDate mesInicio = java.time.LocalDate.of(anio, mes, 1);
        if (inicio == null) {
            return !mesInicio.isAfter(java.time.LocalDate.now());
        }
        java.time.LocalDate ini = toLocalDate(inicio);
        if (fin == null) {
            return !mesInicio.isBefore(ini);
        } else {
            java.time.LocalDate finLD = toLocalDate(fin);
            java.time.LocalDate finMesPrimerDia = java.time.LocalDate.of(finLD.getYear(), finLD.getMonthValue(), 1);
            return (!mesInicio.isBefore(ini)) && (!mesInicio.isAfter(finMesPrimerDia));
        }
    }

    // calculos de atraso
    private String inferirEstadoPorFecha(int mes, int anio) {
        java.time.LocalDate hoy = java.time.LocalDate.now();
        if (anio < hoy.getYear()) {
            return "Atrasado";
        }
        if (anio > hoy.getYear()) {
            return "Pendiente";
        }
        if (mes < hoy.getMonthValue()) {
            return "Atrasado";
        }
        return "Pendiente";
    }

    // ---------------------------
    // Crear / cerrar membresía 
    // ---------------------------
    private void crearMembresia() {
    if (membresiaService == null || atleta == null) {
        return;
    }

    JPanel panel = new JPanel(new java.awt.GridLayout(2, 2, 6, 6));
    panel.add(new JLabel("Fecha inicio:"));
    JDateChooser dcIni = new JDateChooser();
    dcIni.setDateFormatString("dd/MM/yyyy");
    dcIni.setDate(new Date());
    panel.add(dcIni);

    panel.add(new JLabel("Fecha fin (opcional):"));
    JDateChooser dcFin = new JDateChooser();
    dcFin.setDateFormatString("dd/MM/yyyy");
    panel.add(dcFin);

    int opt = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Crear membresía",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
    );
    if (opt != JOptionPane.OK_OPTION) {
        return;
    }

    Date selIni = dcIni.getDate();
    Date selFin = dcFin.getDate();

    if (selIni == null) {
        JOptionPane.showMessageDialog(this, "Selecciona una fecha de inicio válida.");
        return;
    }

    if (selFin != null && selFin.before(selIni)) {
        JOptionPane.showMessageDialog(this, "La fecha fin no puede ser anterior a la fecha inicio.");
        return;
    }

    String fechaInicio = formatoFecha(selIni);
    String fechaFin;


    // si no da fecha fin se crea automatica (5 años posterior)

    if (selFin == null) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(selIni);
        cal.add(Calendar.YEAR, 5); // +5 años
        fechaFin = formatoFecha(cal.getTime());
    } else {
        fechaFin = formatoFecha(selFin);
    }

    String res = membresiaService.crearMembresia(atleta.getId(), fechaInicio, fechaFin);

    if (res == null) {
        JOptionPane.showMessageDialog(this, "Membresía creada.");
        refrescarMembresia();
        cargarAnnos();
        try {
            cargarPagosParaAnio(Integer.parseInt(cbAnnos.getSelectedItem().toString()));
        } catch (Exception ex) {
            cargarPagosParaAnio(java.time.LocalDate.now().getYear());
        }
    } else {
        JOptionPane.showMessageDialog(this, "Error: " + res);
    }
}



    private void cerrarMembresia() {
        if (membresiaActual == null) {
            return;
        }

        JPanel panel = new JPanel(new java.awt.GridLayout(1, 2, 6, 6));
        panel.add(new JLabel("Fecha fin:"));
        JDateChooser dc = new JDateChooser();
        dc.setDateFormatString("dd/MM/yyyy");
        dc.setDate(new Date());
        panel.add(dc);

        int opt = JOptionPane.showConfirmDialog(this, panel, "Cerrar membresía", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opt != JOptionPane.OK_OPTION) {
            return;
        }

        Date sel = dc.getDate();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selecciona una fecha válida.");
            return;
        }
        String fechaFin = formatoFecha(sel);

        String res = membresiaService.cerrarMembresia(membresiaActual.getIdMembresia(), fechaFin);
        if (res == null) {
            JOptionPane.showMessageDialog(this, "Membresía cerrada.");
            refrescarMembresia();
            cargarAnnos();
            try {
                cargarPagosParaAnio(Integer.parseInt(cbAnnos.getSelectedItem().toString()));
            } catch (Exception ex) {
                cargarPagosParaAnio(java.time.LocalDate.now().getYear());
            }
        } else {
            JOptionPane.showMessageDialog(this, "Error: " + res);
        }
    }

    private void editarPagoSeleccionado() {
        int row = tabla.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un mes en la tabla.");
            return;
        }
        String mesNombre = tablaModel.getValueAt(row, 0).toString();
        int mes = numeroMesDesdeNombre(mesNombre);
        int anio;
        try {
            anio = Integer.parseInt(cbAnnos.getSelectedItem().toString());
        } catch (Exception ex) {
            anio = java.time.LocalDate.now().getYear();
        }

        if (membresiaActual == null) {
            JOptionPane.showMessageDialog(this, "El atleta no tiene membresía activa.");
            return;
        }

        PagoMensual pago = pagoService.obtenerPago(membresiaActual.getIdMembresia(), mes, anio);

        String montoStr = pago == null ? "" : String.valueOf(pago.getMonto());
        String fechaStr = pago == null ? "" : (pago.getFechaPago() == null ? "" : pago.getFechaPago());

        JPanel p = new JPanel(new java.awt.GridLayout(3, 2, 6, 6));
        p.add(new JLabel("Monto:"));
        JTextField tfMonto = new JTextField(montoStr);
        p.add(tfMonto);

        p.add(new JLabel("Fecha pago (dejar vacía para pendiente/atrasado):"));
        JDateChooser dc = new JDateChooser();
        dc.setDateFormatString("dd/MM/yyyy");
        if (fechaStr != null && !fechaStr.isBlank()) {
            try {
                Date d = SDF_DMY.parse(fechaStr);
                dc.setDate(d);
            } catch (Exception ignored) {
            }
        }
        p.add(dc);

        int opt = JOptionPane.showConfirmDialog(this, p, "Editar pago - " + mesNombre, JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) {
            return;
        }

        double monto = 0.0;
        String montoIn = tfMonto.getText().trim();
        if (!montoIn.isEmpty()) {
            try {
                monto = Double.parseDouble(montoIn);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Monto inválido.");
                return;
            }
        }

        Date sel = dc.getDate();
        String fechaPago = sel == null ? null : formatoFecha(sel);

        String res = pagoService.registrarPago(membresiaActual.getIdMembresia(), mes, anio, monto, fechaPago);
        if (res == null) {
            JOptionPane.showMessageDialog(this, "Pago registrado/actualizado.");
            cargarPagosParaAnio(anio);
        } else {
            JOptionPane.showMessageDialog(this, "Error: " + res);
        }
    }

    private void recalcularEstado() {
        int anio;
        try {
            anio = Integer.parseInt(cbAnnos.getSelectedItem().toString());
        } catch (Exception ex) {
            anio = java.time.LocalDate.now().getYear();
        }
        String res = pagoService.recalcularEstadoAtleta(atleta.getId(), anio);
        if (res == null) {
            JOptionPane.showMessageDialog(this, "Estado recalculado.");
        } else {
            JOptionPane.showMessageDialog(this, "Error: " + res);
        }
    }

    private String mesNombre(int m) {
        switch (m) {
            case 1:
                return "Enero";
            case 2:
                return "Febrero";
            case 3:
                return "Marzo";
            case 4:
                return "Abril";
            case 5:
                return "Mayo";
            case 6:
                return "Junio";
            case 7:
                return "Julio";
            case 8:
                return "Agosto";
            case 9:
                return "Setiembre";
            case 10:
                return "Octubre";
            case 11:
                return "Noviembre";
            case 12:
                return "Diciembre";
            default:
                return "Mes " + m;
        }
    }

    private int numeroMesDesdeNombre(String nombre) {
        switch (nombre) {
            case "Enero":
                return 1;
            case "Febrero":
                return 2;
            case "Marzo":
                return 3;
            case "Abril":
                return 4;
            case "Mayo":
                return 5;
            case "Junio":
                return 6;
            case "Julio":
                return 7;
            case "Agosto":
                return 8;
            case "Setiembre":
                return 9;
            case "Octubre":
                return 10;
            case "Noviembre":
                return 11;
            case "Diciembre":
                return 12;
            default:
                return -1;
        }
    }

    // ---------------------------
    // Estilos
    // ---------------------------
    public static void estiloTabla(JTable tabla) {
        Color COLOR_TABLA_ROW = new Color(60, 63, 65);
        Color COLOR_ACCENT = new Color(0, 120, 215);
        Color COLOR_TEXTO = new Color(230, 230, 230);
        Font FUENTE_STD = new Font("Segoe UI", Font.PLAIN, 14);
        Font FUENTE_HEADER = new Font("Segoe UI", Font.BOLD, 14);

        tabla.setBackground(COLOR_TABLA_ROW);
        tabla.setForeground(COLOR_TEXTO);
        tabla.setFont(FUENTE_STD);
        tabla.setRowHeight(35);
        tabla.setGridColor(new Color(80, 80, 80));
        tabla.setShowVerticalLines(false);
        tabla.setSelectionBackground(COLOR_ACCENT);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setFillsViewportHeight(true);
        tabla.setAutoCreateRowSorter(true);
        tabla.getTableHeader().setReorderingAllowed(false);

        JTableHeader th = tabla.getTableHeader();
        th.setBackground(Color.LIGHT_GRAY);
        th.setForeground(Color.BLACK);
        th.setFont(FUENTE_HEADER);
        th.setBorder(null);
        ((DefaultTableCellRenderer) th.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        center.setBackground(COLOR_TABLA_ROW);
        center.setForeground(COLOR_TEXTO);
        center.setFont(FUENTE_STD);

        DefaultTableCellRenderer left = new DefaultTableCellRenderer();
        left.setHorizontalAlignment(SwingConstants.LEFT);
        left.setBackground(COLOR_TABLA_ROW);
        left.setForeground(COLOR_TEXTO);
        left.setFont(FUENTE_STD);

        DefaultTableCellRenderer money = new DefaultTableCellRenderer() {
            private final NumberFormat fmt = new DecimalFormat("#,##0.00");

            @Override
            public void setValue(Object value) {
                if (value instanceof Number) {
                    setText(fmt.format(((Number) value).doubleValue()));
                } else if (value == null || "".equals(value)) {
                    setText("");
                } else {
                    try {
                        double d = Double.parseDouble(value.toString());
                        setText(fmt.format(d));
                    } catch (Exception e) {
                        setText(value.toString());
                    }
                }
            }
        };
        money.setHorizontalAlignment(SwingConstants.RIGHT);
        money.setBackground(COLOR_TABLA_ROW);
        money.setForeground(COLOR_TEXTO);
        money.setFont(FUENTE_STD);

        TableColumnModel cm = tabla.getColumnModel();
        int cols = cm.getColumnCount();
        if (cols >= 1) {
            cm.getColumn(0).setCellRenderer(center);
            cm.getColumn(0).setPreferredWidth(140);
        }
        if (cols >= 2) {
            cm.getColumn(1).setCellRenderer(left);
            cm.getColumn(1).setPreferredWidth(260);
        }
        if (cols >= 3) {
            cm.getColumn(2).setCellRenderer(money);
            cm.getColumn(2).setPreferredWidth(100);
        }
        if (cols >= 4) {
            cm.getColumn(3).setCellRenderer(center);
            cm.getColumn(3).setPreferredWidth(140);
        }

        tabla.setSurrendersFocusOnKeystroke(true);
    }

    private void aplicarEstiloBotones() {
        Color verde = new Color(81, 188, 74);
        Color rojo = new Color(153, 0, 0);
        Color azul = new Color(2, 0, 249);
        Color gris = new Color(80, 80, 80);
        Color blanco = Color.WHITE;

        estilizarBotonForzado(btnCrearMembresia, verde, blanco);
        estilizarBotonForzado(btnCerrarMembresia, rojo, blanco);
        estilizarBotonForzado(btnCargarPagos, azul, blanco);
        estilizarBotonForzado(btnEditarMes, azul, blanco);
        estilizarBotonForzado(btnRecalcularEstado, azul, blanco);
        estilizarBotonForzado(btnVolver, gris, blanco);
    }

    private void estilizarBotonForzado(JButton b, Color bg, Color fg) {
        if (b == null) {
            return;
        }
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setBackground(bg);
        b.setForeground(fg);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        b.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        b.setBorder(new javax.swing.border.LineBorder(bg.darker(), 1));
        b.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        lblInfoAtleta = new javax.swing.JLabel();
        btnVolver = new javax.swing.JButton();
        lblTitulo = new javax.swing.JLabel();
        lblTituloMembresia = new javax.swing.JLabel();
        lblEstado = new javax.swing.JLabel();
        lblInicio = new javax.swing.JLabel();
        lblFin = new javax.swing.JLabel();
        btnCrearMembresia = new javax.swing.JButton();
        cbAnnos = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabla = new javax.swing.JTable();
        btnCerrarMembresia = new javax.swing.JButton();
        btnCargarPagos = new javax.swing.JButton();
        btnEditarMes = new javax.swing.JButton();
        btnRecalcularEstado = new javax.swing.JButton();

        setBackground(new java.awt.Color(30, 30, 30));

        jPanel1.setBackground(new java.awt.Color(30, 30, 30));

        lblInfoAtleta.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblInfoAtleta.setForeground(new java.awt.Color(255, 255, 255));
        lblInfoAtleta.setText("ATLETA: Juan Pérez  |  Cédula: 123456789");

        btnVolver.setText("Volver");

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("MEMBRESIAS Y PAGOS");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 48, Short.MAX_VALUE)
                .addComponent(lblInfoAtleta)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnVolver)
                .addGap(12, 12, 12))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                    .addComponent(lblInfoAtleta, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnVolver))
                .addContainerGap())
        );

        lblTituloMembresia.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTituloMembresia.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloMembresia.setText("MEMBRESIA ACTUAL");

        lblEstado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblEstado.setForeground(new java.awt.Color(255, 255, 255));
        lblEstado.setText("Estado: Activa");

        lblInicio.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblInicio.setForeground(new java.awt.Color(255, 255, 255));
        lblInicio.setText("Inicio:  ------- ");

        lblFin.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblFin.setForeground(new java.awt.Color(255, 255, 255));
        lblFin.setText("Fin: ------");

        btnCrearMembresia.setBackground(new java.awt.Color(81, 188, 74));
        btnCrearMembresia.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCrearMembresia.setForeground(new java.awt.Color(255, 255, 255));
        btnCrearMembresia.setText("Crear membresia");
        btnCrearMembresia.setFocusPainted(false);
        btnCrearMembresia.addActionListener(this::btnCrearMembresiaActionPerformed);

        cbAnnos.setBackground(new java.awt.Color(51, 51, 51));
        cbAnnos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cbAnnos.setForeground(new java.awt.Color(255, 255, 255));
        cbAnnos.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        tabla.setAutoCreateRowSorter(true);
        tabla.setBackground(new java.awt.Color(60, 63, 65));
        tabla.setForeground(new java.awt.Color(255, 255, 255));
        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tabla.setRowHeight(36);
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(new java.awt.Color(90, 90, 90));

        tabla.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        tabla.setIntercellSpacing(new java.awt.Dimension(0, 1));  // separa un poquito sin poner borde grueso
        jScrollPane1.setViewportView(tabla);

        btnCerrarMembresia.setBackground(new java.awt.Color(153, 0, 0));
        btnCerrarMembresia.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCerrarMembresia.setForeground(new java.awt.Color(255, 255, 255));
        btnCerrarMembresia.setText("Cerrar membresia");
        btnCerrarMembresia.addActionListener(this::btnCerrarMembresiaActionPerformed);

        btnCargarPagos.setBackground(new java.awt.Color(2, 0, 249));
        btnCargarPagos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCargarPagos.setForeground(new java.awt.Color(255, 255, 255));
        btnCargarPagos.setText("Cargar pagos");
        btnCargarPagos.addActionListener(this::btnCargarPagosActionPerformed);

        btnEditarMes.setBackground(new java.awt.Color(2, 0, 249));
        btnEditarMes.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnEditarMes.setForeground(new java.awt.Color(255, 255, 255));
        btnEditarMes.setText("Editar mes");
        btnEditarMes.addActionListener(this::btnEditarMesActionPerformed);

        btnRecalcularEstado.setBackground(new java.awt.Color(2, 0, 249));
        btnRecalcularEstado.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRecalcularEstado.setForeground(new java.awt.Color(255, 255, 255));
        btnRecalcularEstado.setText("Recalcular estado");
        btnRecalcularEstado.addActionListener(this::btnRecalcularEstadoActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1)
                        .addContainerGap())
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(cbAnnos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(27, 27, 27)
                                .addComponent(btnCargarPagos))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(lblFin)
                                    .addComponent(lblInicio)
                                    .addComponent(lblEstado)
                                    .addComponent(lblTituloMembresia, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btnCrearMembresia, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnCerrarMembresia))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(btnEditarMes, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnRecalcularEstado, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addGap(0, 354, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblTituloMembresia)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblEstado)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblInicio)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblFin)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCrearMembresia)
                    .addComponent(btnCerrarMembresia))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbAnnos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCargarPagos))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnEditarMes)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnRecalcularEstado))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnCrearMembresiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCrearMembresiaActionPerformed
        crearMembresia();
    }//GEN-LAST:event_btnCrearMembresiaActionPerformed

    private void btnCerrarMembresiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarMembresiaActionPerformed
        cerrarMembresia();

    }//GEN-LAST:event_btnCerrarMembresiaActionPerformed

    private void btnEditarMesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarMesActionPerformed
        editarPagoSeleccionado();

    }//GEN-LAST:event_btnEditarMesActionPerformed

    private void btnRecalcularEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRecalcularEstadoActionPerformed
        recalcularEstado();

    }//GEN-LAST:event_btnRecalcularEstadoActionPerformed

    private void btnCargarPagosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarPagosActionPerformed
        try {
            cargarPagosParaAnio(Integer.parseInt(cbAnnos.getSelectedItem().toString()));
        } catch (Exception ex) {
            cargarPagosParaAnio(java.time.LocalDate.now().getYear());
        }


    }//GEN-LAST:event_btnCargarPagosActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCargarPagos;
    private javax.swing.JButton btnCerrarMembresia;
    private javax.swing.JButton btnCrearMembresia;
    private javax.swing.JButton btnEditarMes;
    private javax.swing.JButton btnRecalcularEstado;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cbAnnos;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblFin;
    private javax.swing.JLabel lblInfoAtleta;
    private javax.swing.JLabel lblInicio;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTituloMembresia;
    private javax.swing.JTable tabla;
    // End of variables declaration//GEN-END:variables
}
