package com.mycompany.View;

import com.mycompany.atletas.controller.AtletaController;
import com.mycompany.atletas.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class JReportePagosAtleta extends JPanel {

    private final AtletaController atletaController;
    private final ReportePagosService reporteService;
    private JComboBox<Atleta> cbAtletas;
    private JComboBox<String> cbAnio;
    private JButton btnGenerar;
    private JButton btnExportar;
    private JTable tabla;
    private DefaultTableModel tablaModel;
    private JLabel lblAtletaInfo;
    private JLabel lblTotales;
    private JLabel lblMesesAtrasados;
    private JLabel lblTotalAdeudado;
    private JLabel lblEstadoBackend;
    private JLabel lblEtiqueta;

    public JReportePagosAtleta(AtletaController atletaController, ReportePagosService reporteService) {
        this.atletaController = atletaController;
        this.reporteService = reporteService;
        initComponents();
        cargarAtletas();
        cargarAnnos();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(30, 30, 30));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setBackground(getBackground());

        cbAtletas = new JComboBox<>();
        cbAtletas.setPreferredSize(new Dimension(320, 28));
        cbAnio = new JComboBox<>();
        cbAnio.setPreferredSize(new Dimension(100, 28));
        btnGenerar = new JButton("Generar");
        btnExportar = new JButton("Exportar CSV");

        top.add(new JLabel("Atleta:"));
        top.add(cbAtletas);
        top.add(new JLabel("Año:"));
        top.add(cbAnio);
        top.add(btnGenerar);
        top.add(btnExportar);

        add(top, BorderLayout.NORTH);

        tablaModel = new DefaultTableModel(new String[]{"Mes", "Estado", "Monto", "Fecha pago"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabla = new JTable(tablaModel);
        tabla.setRowHeight(34);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabla.setFillsViewportHeight(true);
        JScrollPane sp = new JScrollPane(tabla);
        add(sp, BorderLayout.CENTER);

        // abajo atrasos/adeudo/estado
        JPanel panelBajo = new JPanel(new BorderLayout());
        panelBajo.setBackground(getBackground());

        lblAtletaInfo = new JLabel("ATLETA: -");
        lblAtletaInfo.setForeground(Color.WHITE);
        lblTotales = new JLabel("Totales: Pagado: 0.00  |  Pendiente: 0.00  |  Atrasado: 0.00");
        lblTotales.setForeground(Color.WHITE);
        JPanel pInfo = new JPanel(new GridLayout(2, 1));
        pInfo.setBackground(getBackground());
        pInfo.add(lblAtletaInfo);
        pInfo.add(lblTotales);
        panelBajo.add(pInfo, BorderLayout.WEST);

        // estado / meses atrasados / total adeudado / etiqueta
        JPanel panelInferiorDer = new JPanel(new GridLayout(2, 2, 8, 6));
        panelInferiorDer.setBackground(getBackground());
        panelInferiorDer.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        lblMesesAtrasados = new JLabel("Meses atrasados: 0");
        lblMesesAtrasados.setForeground(Color.WHITE);
        lblTotalAdeudado = new JLabel("Total adeudado: 0.00");
        lblTotalAdeudado.setForeground(Color.WHITE);
        lblEstadoBackend = new JLabel("Estado: -");
        lblEstadoBackend.setForeground(Color.WHITE);

        lblEtiqueta = new JLabel("---", SwingConstants.CENTER);
        lblEtiqueta.setOpaque(true);
        lblEtiqueta.setForeground(Color.BLACK);
        lblEtiqueta.setBackground(new Color(200, 200, 200));
        lblEtiqueta.setFont(lblEtiqueta.getFont().deriveFont(Font.BOLD));

        panelInferiorDer.add(lblEstadoBackend);
        panelInferiorDer.add(lblMesesAtrasados);
        panelInferiorDer.add(lblTotalAdeudado);
        panelInferiorDer.add(lblEtiqueta);

        panelBajo.add(panelInferiorDer, BorderLayout.EAST);

        add(panelBajo, BorderLayout.SOUTH);

        // para los botones (aun sin terminar)
        btnGenerar.addActionListener(e -> generarReporte());
        btnExportar.addActionListener(e -> exportarCSV());

        cbAtletas.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Atleta) {
                    Atleta at = (Atleta) value;
                    setText(at.getNombre() + "  |  Cédula: " + at.getCedula());
                }
                return this;
            }
        });
    }

    private void cargarAtletas() {
        cbAtletas.removeAllItems();
        List<Atleta> lista = atletaController.listarAtletas();
        if (lista != null) {
            for (Atleta a : lista) {
                cbAtletas.addItem(a);
            }
        }
    }

    private void cargarAnnos() {
        cbAnio.removeAllItems();
        int current = java.time.LocalDate.now().getYear();
        for (int y = current; y >= current - 5; y--) {
            cbAnio.addItem(String.valueOf(y));
        }
        cbAnio.setSelectedItem(String.valueOf(current));
    }

    private void generarReporte() {
        Atleta sel = (Atleta) cbAtletas.getSelectedItem();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un atleta primero.");
            return;
        }
        int anio = Integer.parseInt(cbAnio.getSelectedItem().toString());

        ResumenPagosAnualesAtleta resumen = reporteService.generarResumenPagosAtleta(sel.getId(), anio);
        if (resumen == null) {
            JOptionPane.showMessageDialog(this, "No existe el reporte.");
            return;
        }

        lblAtletaInfo.setText(String.format("ATLETA: %s  |  Estado: %s  |  Año: %d",
                resumen.getNombreAtleta(), resumen.getEstadoAtleta(), resumen.getAnio()));

        // llenar tabla
        tablaModel.setRowCount(0);
        List<DetallePagoMensualReporte> detalles = resumen.getDetalles();
        if (detalles != null) {
            for (DetallePagoMensualReporte d : detalles) {
                tablaModel.addRow(new Object[]{
                    d.getNombreMes(),
                    d.getEstadoPago(),
                    d.getMonto(),
                    d.getFechaPago() == null ? "" : d.getFechaPago()
                });
            }
        }

        // Totales
        lblTotales.setText(String.format("Totales: Pagado: %.2f  |  Pendiente: %.2f  |  Atrasado: %.2f",
                resumen.getTotalPagado(), resumen.getTotalPendiente(), resumen.getTotalAtrasado()));

        double totalAdeudado;
        totalAdeudado = resumen.getTotalAtrasado();

        lblTotalAdeudado.setText(String.format("Total adeudado: %.2f", totalAdeudado));

        int mesesAtrasados = 0;

        if (detalles != null) {
            for (DetallePagoMensualReporte d : detalles) {
                if (d.getEstadoPago() != null && d.getEstadoPago().equalsIgnoreCase("Atrasado")) {
                    mesesAtrasados++;
                }
            }

            lblMesesAtrasados.setText("Meses atrasados: " + mesesAtrasados);

            String estadoBackend = resumen.getEstadoAtleta() == null ? "-" : resumen.getEstadoAtleta();
            lblEstadoBackend.setText("Estado: " + estadoBackend);

            if (mesesAtrasados == 0) {
                etiqueta("Al día", new Color(133, 199, 117), Color.BLACK);
            } else if (mesesAtrasados <= 2) {
                etiqueta("Con atrasos", new Color(255, 220, 105), Color.BLACK);
            } else {
                etiqueta("Moroso / Inactivo", new Color(232, 93, 93), Color.WHITE);
            }
        }
    }

    private void etiqueta(String texto, Color bg, Color fg) {
        lblEtiqueta.setText(texto);
        lblEtiqueta.setBackground(bg);
        lblEtiqueta.setForeground(fg);
    }

    private void exportarCSV() {
        if (tablaModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para exportar.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        String path = fc.getSelectedFile().getAbsolutePath();
        if (!path.toLowerCase().endsWith(".csv")) {
            path += ".csv";
        }

        try (java.io.PrintWriter pw = new java.io.PrintWriter(path)) {
           
            for (int c = 0; c < tablaModel.getColumnCount(); c++) {
                pw.print(tablaModel.getColumnName(c));
                if (c < tablaModel.getColumnCount() - 1) {
                    pw.print(",");
                }
            }
            pw.println();

            
            for (int r = 0; r < tablaModel.getRowCount(); r++) {
                for (int c = 0; c < tablaModel.getColumnCount(); c++) {
                    Object v = tablaModel.getValueAt(r, c);
                    pw.print(v == null ? "" : v.toString().replace(",", "."));
                    if (c < tablaModel.getColumnCount() - 1) {
                        pw.print(",");
                    }
                }
                pw.println();
            }

            pw.println();
            pw.println("Resumen");
            pw.println("Atleta," + (lblAtletaInfo.getText().replace(",", ".")));
            pw.println("Meses atrasados," + lblMesesAtrasados.getText().replaceAll("[^0-9]", ""));
            pw.println("Total adeudado," + lblTotalAdeudado.getText().replaceAll("[^0-9.,]", ""));

            JOptionPane.showMessageDialog(this, "CSV exportado: " + path);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error exportando CSV: " + ex.getMessage());
        }
    }
    
}
