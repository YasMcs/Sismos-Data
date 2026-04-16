package src;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class VentanaPrincipal extends JFrame {
    private List<Sismo> listaSismos;
    private ProcesadorSismos procesador = new ProcesadorSismos();
    private ArbolGeografico arbol = new ArbolGeografico();
    private EstructurasAuxiliares auxiliares = new EstructurasAuxiliares();
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JLabel lblStatus;

    // Colores para el diseño 
    private final Color COLOR_PRIMARIO = new Color(41, 128, 185); // Azul
    private final Color COLOR_FONDO = new Color(236, 240, 241);   // Gris
    private final Color COLOR_TEXTO = new Color(44, 62, 80);      // Azul

    // configuracion visual de la interfaz del usuario

    public VentanaPrincipal() {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) { e.printStackTrace(); }

        setTitle("SISMO-DATA MX: Monitor Nacional de Actividad Sísmica");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        // Contenedor principal con márgenes elegantes
        JPanel contentPane = new JPanel(new BorderLayout(10, 10));
        contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
        contentPane.setBackground(COLOR_FONDO);
        setContentPane(contentPane);

       //header de la interfaz
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(COLOR_FONDO);
        JLabel lblTitulo = new JLabel("SISMO-DATA MX");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(COLOR_TEXTO);
        JLabel lblSubtitulo = new JLabel("Análisis Geográfico y Algorítmico - UP Chiapas");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(COLOR_TEXTO);
        panelHeader.add(lblTitulo, BorderLayout.NORTH);
        panelHeader.add(lblSubtitulo, BorderLayout.CENTER);
        panelHeader.setBorder(new EmptyBorder(0, 0, 15, 0));
        add(panelHeader, BorderLayout.NORTH);

        //sidebar con los botones para el usuario
        JPanel panelLateral = new JPanel();
        panelLateral.setLayout(new BoxLayout(panelLateral, BoxLayout.Y_AXIS));
        panelLateral.setBackground(COLOR_FONDO);
        panelLateral.setPreferredSize(new Dimension(200, 0));
        panelLateral.setBorder(new EmptyBorder(0, 0, 0, 10));

        // botones
        JButton btnCargar = crearBotonEstilizado("Cargar CSV");
        JButton btnOrdenar = crearBotonEstilizado("Ordenar (Merge)");
        JButton btnEstado = crearBotonEstilizado("Buscar Estado");
        JButton btnAlertas = crearBotonEstilizado("Alertas (Pila)");
        JButton btnArbol = crearBotonEstilizado("Jerarquía (Árbol)");
        JButton btnReportes = crearBotonEstilizado("Reportes (Cola)"); // <--- AGREGAR ESTE
        

        panelLateral.add(btnCargar); panelLateral.add(Box.createVerticalStrut(10));
        panelLateral.add(btnOrdenar); panelLateral.add(Box.createVerticalStrut(10));
        panelLateral.add(btnEstado); panelLateral.add(Box.createVerticalStrut(10));
        panelLateral.add(btnAlertas); panelLateral.add(Box.createVerticalStrut(10));
        panelLateral.add(btnArbol); panelLateral.add(Box.createVerticalStrut(10));
        panelLateral.add(btnReportes);
        add(panelLateral, BorderLayout.WEST);

       //panel principal donde se muestran los resultados
        String[] columnas = {"Fecha", "Hora", "Mag ➖", "Región", "Municipio"};
        modeloTabla = new DefaultTableModel(columnas, 0);
        tabla = new JTable(modeloTabla);
        
    
        tabla.setRowHeight(30);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setGridColor(new Color(218, 223, 225));
        
        //encabezado de la tabla
        JTableHeader header = tabla.getTableHeader();
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(COLOR_PRIMARIO); 
                setForeground(Color.WHITE);   
                setFont(new Font("Segoe UI", Font.BOLD, 14));
                setBorder(BorderFactory.createLineBorder(Color.WHITE));
                setHorizontalAlignment(JLabel.CENTER);
                return this;
            }
        });
        
      
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tabla.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Visor de Eventos Sísmicos"));
        scrollTabla.getViewport().setBackground(Color.WHITE);
        add(scrollTabla, BorderLayout.CENTER);

        //indicador de procesos - footer
        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFooter.setBackground(COLOR_FONDO);
        panelFooter.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_TEXTO));
        lblStatus = new JLabel("Estatus: Esperando carga de datos...");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        panelFooter.add(lblStatus);
        add(panelFooter, BorderLayout.SOUTH);

        //funcionalidad de los botones
        btnCargar.addActionListener(e -> {
            listaSismos = LectorCSV.cargar("sismos.csv");
            if (!listaSismos.isEmpty()) {
                actualizarTabla(listaSismos);
                lblStatus.setText("Éxito: Se cargaron " + listaSismos.size() + " registros.");
               
                for (Sismo s : listaSismos) {
                    arbol.insertar(s);
                    auxiliares.agregarAlerta(s);
                }
            } else {
                lblStatus.setText("Error: Archivo 'sismos.csv' no encontrado o vacío.");
                JOptionPane.showMessageDialog(this, "Asegúrate de tener 'sismos.csv' en la carpeta raíz.", 
                                             "Error de Carga", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnOrdenar.addActionListener(e -> {
            if (listaSismos != null) {
                Sismo[] arreglo = listaSismos.toArray(new Sismo[0]);
                procesador.ordenarPorMagnitud(arreglo, 0, arreglo.length - 1);
                actualizarTabla(List.of(arreglo));
                lblStatus.setText("Ordenado por magnitud (MergeSort).");
            }
        });

        btnEstado.addActionListener(e -> {
            if (listaSismos != null) {
                var mapa = procesador.generarDiccionarioEstados(listaSismos);
                String edo = JOptionPane.showInputDialog(this, "Siglas Disponibles:\n" + mapa.keySet() + "\nIngrese estado:", 
                                                        "Búsqueda por HashMap", JOptionPane.QUESTION_MESSAGE);
                if (edo != null && mapa.containsKey(edo.toUpperCase().trim())) {
                    actualizarTabla(mapa.get(edo.toUpperCase().trim()));
                    lblStatus.setText("Filtrado por Estado: " + edo.toUpperCase());
                } else if (edo != null) {
                    JOptionPane.showMessageDialog(this, "Estado no encontrado.");
                }
            }
        });

                btnAlertas.addActionListener(e -> {
                String input = JOptionPane.showInputDialog(this, "¿Cuántas alertas recientes desea ver?");
                if (input != null && !input.isEmpty()) {
                    try {
                        int n = Integer.parseInt(input);
                        String resultado = auxiliares.obtenerAlertasReporte(n);
                        
                        JTextArea txt = new JTextArea(resultado);
                        txt.setEditable(false);
                        JOptionPane.showMessageDialog(this, new JScrollPane(txt), "Pila de Alertas", JOptionPane.WARNING_MESSAGE);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Ingrese un número válido.");
                    }
                }
            });

btnReportes.addActionListener(e -> {
    String[] opciones = {"Registrar Daño", "Atender Siguiente", "Ver Total"};
    int seleccion = JOptionPane.showOptionDialog(this, "Gestión de Reportes", "Sistema de Emergencias",
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);

    if (seleccion == 0) { // Registrar
        String detalle = JOptionPane.showInputDialog(this, "Describa el daño reportado:");
        if (detalle != null && !detalle.isEmpty()) {
            auxiliares.registrarReporte(detalle);
            lblStatus.setText("Reporte en cola. Pendientes: " + auxiliares.getPendientes());
        }
    } 
    else if (seleccion == 1) { // Atender
        String atendido = auxiliares.procesarSiguienteReporte();
        if (atendido != null) {
            JOptionPane.showMessageDialog(this, "Procesando ahora:\n" + atendido, "Atención Ciudadana", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "No hay reportes pendientes.");
        }
    }

    else if (seleccion == 2) { // Ver Total
        int total = auxiliares.getPendientes();
        JOptionPane.showMessageDialog(this, "Actualmente hay " + total + " reporte(s) en la cola de espera.", 
                                     "Estado de la Cola", JOptionPane.INFORMATION_MESSAGE);
    }
});

                btnArbol.addActionListener(e -> {
            if (listaSismos != null) {
                StringBuilder sb = new StringBuilder();
                sb.append("ANÁLISIS JERÁRQUICO POR ESTADO\n");
                sb.append("Cálculo mediante recorrido Post-Order\n");
                sb.append("==================================\n\n");

                var mapa = procesador.generarDiccionarioEstados(listaSismos);
                mapa.forEach((estado, sismos) -> {
                    double suma = 0;
                    for(Sismo s : sismos) suma += s.magnitud;
                    double promedio = suma / sismos.size();
                    sb.append("🔹 ").append(estado).append(": ").append(String.format("%.2f", promedio)).append(" mag promedio\n");
                });

                JTextArea textArea = new JTextArea(sb.toString());
                textArea.setFont(new Font("Consolas", Font.PLAIN, 12));
                textArea.setEditable(false);
                JScrollPane scroll = new JScrollPane(textArea);
                scroll.setPreferredSize(new Dimension(350, 400));

                JOptionPane.showMessageDialog(this, scroll, "Jerarquía de Datos", JOptionPane.PLAIN_MESSAGE);
            }
        });
    }

   
   private JButton crearBotonEstilizado(String texto) {
    JButton btn = new JButton(texto);
    btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
    btn.setForeground(Color.WHITE);
    btn.setBackground(COLOR_PRIMARIO);
    
    btn.setOpaque(true);
    btn.setBorderPainted(false);
    btn.setContentAreaFilled(true);
    
    btn.setFocusPainted(false);
    btn.setAlignmentX(Component.CENTER_ALIGNMENT);
    btn.setMaximumSize(new Dimension(200, 40));
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    return btn;
}

    private void actualizarTabla(List<Sismo> sismos) {
        modeloTabla.setRowCount(0); 
        for (Sismo s : sismos) {
            Object[] fila = {s.fecha, s.hora, s.magnitud, s.estado, s.municipio};
            modeloTabla.addRow(fila);
        }
    }
}