package src;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

/**
 * Ventana principal del sistema. 
 * Conecta la interfaz de usuario con los algoritmos y estructuras de datos.
 */
public class VentanaPrincipal extends JFrame {
    private List<Sismo> listaSismos;
    private ProcesadorSismos procesador = new ProcesadorSismos();
    private ArbolGeografico arbol = new ArbolGeografico();
    private EstructurasAuxiliares auxiliares = new EstructurasAuxiliares();
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JLabel lblStatus;

    // Colores para que la interfaz se vea moderna (Flat Design)
    private final Color COLOR_PRIMARIO = new Color(41, 128, 185); // Azul 
    private final Color COLOR_FONDO = new Color(236, 240, 241);   // Gris claro
    private final Color COLOR_TEXTO = new Color(44, 62, 80);      // Azul oscuro

    public VentanaPrincipal() {
        // Ajustamos el diseño de las ventanas al sistema operativo (Windows/Mac/Linux)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) { e.printStackTrace(); }

        setTitle("SISMO-DATA MX: Monitor Nacional de Actividad Sísmica");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        // Contenedor con márgenes para que nada pegue a los bordes
        JPanel contentPane = new JPanel(new BorderLayout(10, 10));
        contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
        contentPane.setBackground(COLOR_FONDO);
        setContentPane(contentPane);

        // --- HEADER: Título y subtítulo del proyecto ---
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

        // --- SIDEBAR: Menú lateral con los botones de acción ---
        JPanel panelLateral = new JPanel();
        panelLateral.setLayout(new BoxLayout(panelLateral, BoxLayout.Y_AXIS));
        panelLateral.setBackground(COLOR_FONDO);
        panelLateral.setPreferredSize(new Dimension(200, 0));
        panelLateral.setBorder(new EmptyBorder(0, 0, 0, 10));

        JButton btnCargar = crearBotonEstilizado("Cargar CSV");
        JButton btnOrdenar = crearBotonEstilizado("Ordenar (Merge)");
        JButton btnEstado = crearBotonEstilizado("Buscar Estado");
        JButton btnAlertas = crearBotonEstilizado("Alertas (Pila)");
        JButton btnArbol = crearBotonEstilizado("Jerarquía (Árbol)");
        JButton btnReportes = crearBotonEstilizado("Reportes (Cola)");

        // Agregamos botones y un espacio entre ellos
        panelLateral.add(btnCargar); panelLateral.add(Box.createVerticalStrut(10));
        panelLateral.add(btnOrdenar); panelLateral.add(Box.createVerticalStrut(10));
        panelLateral.add(btnEstado); panelLateral.add(Box.createVerticalStrut(10));
        panelLateral.add(btnAlertas); panelLateral.add(Box.createVerticalStrut(10));
        panelLateral.add(btnArbol); panelLateral.add(Box.createVerticalStrut(10));
        panelLateral.add(btnReportes);
        add(panelLateral, BorderLayout.WEST);

        // --- TABLA: Configuración del visor central ---
        String[] columnas = {"Fecha", "Hora", "Mag ➖", "Región", "Municipio"};
        modeloTabla = new DefaultTableModel(columnas, 0);
        tabla = new JTable(modeloTabla);
        
        tabla.setRowHeight(30);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setGridColor(new Color(218, 223, 225));
        
        // Personalizamos el encabezado de la tabla (azul con letras blancas)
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
        
        // Alineamos la columna de Magnitud al centro para que se vea mejor
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tabla.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Visor de Eventos Sísmicos"));
        scrollTabla.getViewport().setBackground(Color.WHITE);
        add(scrollTabla, BorderLayout.CENTER);

        // --- FOOTER: Barra de estatus en la parte inferior ---
        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFooter.setBackground(COLOR_FONDO);
        panelFooter.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_TEXTO));
        lblStatus = new JLabel("Estatus: Esperando carga de datos...");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        panelFooter.add(lblStatus);
        add(panelFooter, BorderLayout.SOUTH);

        // --- LÓGICA DE BOTONES ---

        btnCargar.addActionListener(e -> {
            listaSismos = LectorCSV.cargar("sismos.csv");
            if (!listaSismos.isEmpty()) {
                actualizarTabla(listaSismos);
                lblStatus.setText("Éxito: Se cargaron " + listaSismos.size() + " registros.");
                // Alimentamos el árbol y la pila al mismo tiempo
                for (Sismo s : listaSismos) {
                    arbol.insertar(s);
                    auxiliares.agregarAlerta(s);
                }
            } else {
                lblStatus.setText("Error: Archivo no encontrado.");
                JOptionPane.showMessageDialog(this, "Asegúrate de que 'sismos.csv' esté en la carpeta raíz.");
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
                String edo = JOptionPane.showInputDialog(this, "Siglas: " + mapa.keySet() + "\nEstado:");
                if (edo != null && mapa.containsKey(edo.toUpperCase().trim())) {
                    actualizarTabla(mapa.get(edo.toUpperCase().trim()));
                    lblStatus.setText("Filtrado: " + edo.toUpperCase());
                }
            }
        });

        btnAlertas.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(this, "¿Cuántas alertas quieres ver?");
            if (input != null && !input.isEmpty()) {
                try {
                    int n = Integer.parseInt(input);
                    String resultado = auxiliares.obtenerAlertasReporte(n);
                    JTextArea txt = new JTextArea(resultado);
                    txt.setEditable(false);
                    JOptionPane.showMessageDialog(this, new JScrollPane(txt), "Pila de Alertas (LIFO)", JOptionPane.WARNING_MESSAGE);
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Número no válido."); }
            }
        });

        btnReportes.addActionListener(e -> {
            String[] opciones = {"Registrar Daño", "Atender Siguiente", "Ver Total"};
            int seleccion = JOptionPane.showOptionDialog(this, "Gestión de Reportes", "Sistema de Emergencias (Cola)",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);

            if (seleccion == 0) { // Registrar (Encolar)
                String detalle = JOptionPane.showInputDialog(this, "Describa el reporte:");
                if (detalle != null && !detalle.isEmpty()) {
                    auxiliares.registrarReporte(detalle);
                    lblStatus.setText("Reporte en cola. Pendientes: " + auxiliares.getPendientes());
                }
            } 
            else if (seleccion == 1) { // Atender (Desencolar)
                String atendido = auxiliares.procesarSiguienteReporte();
                JOptionPane.showMessageDialog(this, atendido != null ? "Atendiendo: " + atendido : "No hay pendientes.");
            } 
            else if (seleccion == 2) { // Ver contador
                JOptionPane.showMessageDialog(this, "Reportes esperando en la cola: " + auxiliares.getPendientes());
            }
        });

        btnArbol.addActionListener(e -> {
            if (listaSismos != null) {
                StringBuilder sb = new StringBuilder("ANÁLISIS JERÁRQUICO (Recorrido Post-Order)\n");
                sb.append("Promedios de magnitud por región:\n==================================\n\n");
                var mapa = procesador.generarDiccionarioEstados(listaSismos);
                mapa.forEach((estado, sismos) -> {
                    double suma = 0;
                    for(Sismo s : sismos) suma += s.magnitud;
                    sb.append("🔹 ").append(estado).append(": ").append(String.format("%.2f", suma/sismos.size())).append("\n");
                });
                JTextArea textArea = new JTextArea(sb.toString());
                textArea.setEditable(false);
                JOptionPane.showMessageDialog(this, new JScrollPane(textArea), "Jerarquía de Datos (Árbol)", JOptionPane.PLAIN_MESSAGE);
            }
        });
    }

    // Método para no repetir código al crear los botones del menú
    private JButton crearBotonEstilizado(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(COLOR_PRIMARIO);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(200, 40));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // Refresca la información que se ve en la tabla
    private void actualizarTabla(List<Sismo> sismos) {
        modeloTabla.setRowCount(0); 
        for (Sismo s : sismos) {
            Object[] fila = {s.fecha, s.hora, s.magnitud, s.estado, s.municipio};
            modeloTabla.addRow(fila);
        }
    }
}