import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.ZoneId;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import datechooser.beans.DateChooserCombo;
import entidades.Temperatura;
import servicios.CambioTemperaturaServicio;

public class FrmTemperaturas extends JFrame {

    // Variables de la interfaz
    private JComboBox<String> cmbCiudad;
    private DateChooserCombo dccDesde, dccHasta;
    private JTabbedPane tpTemperaturas;
    private JPanel pnlGrafica;
    private JPanel pnlEstadisticas;
    private JButton btnBuscar; // Botón unificado de acción

    // Variables de datos
    private List<Temperatura> temperaturas;
    private List<String> ciudades;

    public FrmTemperaturas() {

        setTitle("📊 Registro de Temperaturas");
        setSize(850, 600); // Aumento el tamaño para más espacio de la gráfica
        setMinimumSize(new Dimension(800, 500));
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        
        // El contenedor principal usará BorderLayout
        setLayout(new BorderLayout());

        // --- 1. Panel de Controles (Top) ---
        JPanel pnlControles = crearPanelControles();
        add(pnlControles, BorderLayout.NORTH);

        // --- 2. Panel de Contenido (Center) ---
        tpTemperaturas = new JTabbedPane();
        
        pnlGrafica = new JPanel(new BorderLayout()); // Usamos BorderLayout para centrar la gráfica
        pnlGrafica.setBackground(Color.WHITE); // Fondo blanco para la gráfica
        JScrollPane spGrafica = new JScrollPane(pnlGrafica);

        pnlEstadisticas = new JPanel(new GridBagLayout()); // Usamos GridBagLayout para centrar las estadísticas
        pnlEstadisticas.setBackground(new Color(245, 245, 245)); // Fondo gris claro sutil
        
        tpTemperaturas.addTab("📈 Gráfica de Temperaturas", spGrafica);
        tpTemperaturas.addTab("📋 Estadísticas Clave", pnlEstadisticas);
        
        add(tpTemperaturas, BorderLayout.CENTER);

        cargarDatos();
        
        setLocationRelativeTo(null); // Centrar la ventana
    }

    // Método que crea el panel de controles superior, reemplazando la barra de herramientas y pnlDatos
    private JPanel crearPanelControles() {
        
        // Frame exterior para el padding (margen)
        JPanel pnlExterior = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10)); // Centra los controles
        pnlExterior.setBackground(new Color(230, 230, 250)); // Color de fondo sutil (Lavanda pálido)
        
        // Frame interior que usa GridBagLayout para organizar los elementos de búsqueda
        JPanel pnlDatos = new JPanel(new GridBagLayout());
        pnlDatos.setOpaque(false); // Transparente para usar el color de pnlExterior

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10); // Margen interno para separación

        int fila = 0;
        int columna = 0;
        
        // --- Ciudad ---
        JLabel lblCiudad = new JLabel("Ciudad:");
        lblCiudad.setFont(lblCiudad.getFont().deriveFont(java.awt.Font.BOLD));
        gbc.gridx = columna++;
        gbc.gridy = fila;
        pnlDatos.add(lblCiudad, gbc);

        cmbCiudad = new JComboBox<>();
        cmbCiudad.setPreferredSize(new Dimension(120, 30));
        gbc.gridx = columna++;
        pnlDatos.add(cmbCiudad, gbc);

        // --- Fecha Desde ---
        JLabel lblDesde = new JLabel("📅 Desde:");
        lblDesde.setFont(lblDesde.getFont().deriveFont(java.awt.Font.BOLD));
        gbc.gridx = columna++;
        pnlDatos.add(lblDesde, gbc);

        dccDesde = new DateChooserCombo();
        dccDesde.setPreferredSize(new Dimension(120, 30));
        gbc.gridx = columna++;
        pnlDatos.add(dccDesde, gbc);

        // --- Fecha Hasta ---
        JLabel lblHasta = new JLabel("📅 Hasta:");
        lblHasta.setFont(lblHasta.getFont().deriveFont(java.awt.Font.BOLD));
        gbc.gridx = columna++;
        pnlDatos.add(lblHasta, gbc);

        dccHasta = new DateChooserCombo();
        dccHasta.setPreferredSize(new Dimension(120, 30));
        gbc.gridx = columna++;
        pnlDatos.add(dccHasta, gbc);
        
        // --- Botón de Búsqueda UNIFICADO ---
        btnBuscar = new JButton("🔍 Buscar Datos");
        btnBuscar.setFont(btnBuscar.getFont().deriveFont(java.awt.Font.BOLD));
        btnBuscar.setPreferredSize(new Dimension(150, 30));
        btnBuscar.setBackground(new Color(0, 123, 255)); // Azul llamativo (Bootstrap Primary)
        btnBuscar.setForeground(Color.WHITE);
        btnBuscar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnBuscarClick(); // Unifica la acción en un solo método
            }
        });
        gbc.gridx = columna++;
        gbc.insets = new Insets(5, 30, 5, 10); // Más margen para separarlo
        pnlDatos.add(btnBuscar, gbc);
        
        pnlExterior.add(pnlDatos);
        return pnlExterior;
    }

// 2nd exercise on this line
    // Método unificado para la acción de búsqueda/gráfica/estadísticas
    private void btnBuscarClick() {
        if (cmbCiudad.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar una ciudad.");
            return;
        }
        
        // Lógica de validación
        var ciudad = (String) cmbCiudad.getSelectedItem();
        var desde = dccDesde.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        var hasta = dccHasta.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        if (desde.isAfter(hasta)) {
            JOptionPane.showMessageDialog(this, "La fecha 'Desde' no puede ser posterior a la fecha 'Hasta'.");
            return;
        }

        // Ejecuta ambas acciones
        graficarTemperatura(ciudad, desde, hasta);
        calcularEstadisticas(ciudad, desde, hasta);
    }
    
    // Antiguo btnGraficarClick renombrado y mejorado
    private void graficarTemperatura(String ciudad, java.time.LocalDate desde, java.time.LocalDate hasta) {
        
        var datosGrafica = CambioTemperaturaServicio.getGrficaTempertura(
                CambioTemperaturaServicio.getTemperatura(temperaturas, ciudad, desde, hasta));

        TimeSeries serie = new TimeSeries("Temperatura (°C)");
        for (var item : datosGrafica.entrySet()) {
            var fecha = item.getKey();
            serie.addOrUpdate(
                    new Day(fecha.getDayOfMonth(), fecha.getMonthValue(), fecha.getYear()),
                    item.getValue());
        }

        TimeSeriesCollection series = new TimeSeriesCollection();
        series.addSeries(serie);

        JFreeChart graficador = ChartFactory.createTimeSeriesChart(
                "Gráfica de Temperaturas Históricas en " + ciudad,
                "Fecha",
                "Temperatura (°C)",
                series);
        
        // Mejorar la apariencia del gráfico
        graficador.getTitle().setFont(graficador.getTitle().getFont().deriveFont(java.awt.Font.BOLD, 14f));
        graficador.getPlot().setBackgroundPaint(Color.LIGHT_GRAY.brighter());

        ChartPanel pnlGraficador = new ChartPanel(graficador);
        pnlGraficador.setPreferredSize(new Dimension(750, 450));

        pnlGrafica.removeAll();
        pnlGrafica.add(pnlGraficador, BorderLayout.CENTER);
        pnlGrafica.revalidate();
        pnlGrafica.repaint();

        tpTemperaturas.setSelectedIndex(0);
    }

// 3rd and so on
    // Antiguo btnCalcularEstadisticasClick renombrado y mejorado
    private void calcularEstadisticas(String ciudad, java.time.LocalDate desde, java.time.LocalDate hasta) {

        var datosFiltrados = CambioTemperaturaServicio.getTemperatura(temperaturas, ciudad, desde, hasta);
        var valores = datosFiltrados.stream().map(t -> t.getTemperatura()).toList();

        pnlEstadisticas.removeAll();
        pnlEstadisticas.setLayout(new GridBagLayout()); // Asegura el layout

        // Título de las estadísticas
        JLabel lblTitulo = new JLabel("Estadísticas de Temperatura para " + ciudad);
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        
        GridBagConstraints gbcTitulo = new GridBagConstraints();
        gbcTitulo.gridx = 0;
        gbcTitulo.gridy = 0;
        gbcTitulo.gridwidth = 2; // Ocupa ambas columnas
        gbcTitulo.insets = new Insets(20, 10, 20, 10);
        pnlEstadisticas.add(lblTitulo, gbcTitulo);

        int fila = 1; // Empezamos a agregar métricas en la fila 1
        
        // Datos de ejemplo
        agregarMetrica(pnlEstadisticas, "🌡️ Temperatura Máxima:",
                String.format("%.2f °C", CambioTemperaturaServicio.getMaximo(valores)), fila++);
        agregarMetrica(pnlEstadisticas, "🌡️ Temperatura Mínima:",
                String.format("%.2f °C", CambioTemperaturaServicio.getMinimo(valores)), fila++);
        agregarMetrica(pnlEstadisticas, "📈 Temperatura Promedio:",
                String.format("%.2f °C",
                        valores.stream().mapToDouble(Double::doubleValue).average().orElse(0)),
                fila++);
        agregarMetrica(pnlEstadisticas, "💎 Temperatura Mediana:",
                String.format("%.2f °C", CambioTemperaturaServicio.getMediana(valores)), fila++);
        agregarMetrica(pnlEstadisticas, "📊 Temperatura Moda:",
                String.format("%.2f °C", CambioTemperaturaServicio.getTemperaturaModa(datosFiltrados)), fila++);
        agregarMetrica(pnlEstadisticas, "📏 Desviación Estándar:",
                String.format("%.2f °C", getDesviacionEstandar(valores)), fila++);
        
        pnlEstadisticas.revalidate();
        pnlEstadisticas.repaint();
        tpTemperaturas.setSelectedIndex(1);
    }
    
    // Implementación simple de Desviación Estándar (función auxiliar)
    private double getDesviacionEstandar(List<Double> valores) {
        if (valores == null || valores.isEmpty()) return 0;
        double promedio = valores.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double sumaDiferenciasCuadradas = valores.stream()
            .mapToDouble(v -> Math.pow(v - promedio, 2))
            .sum();
        return Math.sqrt(sumaDiferenciasCuadradas / valores.size());
    }


    // Método auxiliar para mostrar métricas ordenadas y con estilo
    private void agregarMetrica(JPanel panel, String titulo, String valor, int fila) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 20, 8, 20); // Espacio entre las filas
        
        // Etiqueta Título (Columna 0) - Alineada a la derecha
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(java.awt.Font.BOLD, 12f));
        lblTitulo.setHorizontalAlignment(SwingConstants.RIGHT);
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.anchor = GridBagConstraints.EAST; // Alinea a la derecha
        panel.add(lblTitulo, gbc);

        // Etiqueta Valor (Columna 1) - Alineada a la izquierda
        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(lblValor.getFont().deriveFont(java.awt.Font.PLAIN, 12f));
        lblValor.setForeground(new Color(46, 204, 113)); // Color verde para valores
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST; // Alinea a la izquierda
        panel.add(lblValor, gbc);
    }

    // Código original para cargar datos
    private void cargarDatos() {
        String nombreArchivo = System.getProperty("user.dir") + "/src/datos/Temperaturas.csv";
        // Asegúrate de que los archivos 'entidades.Temperatura' y 'servicios.CambioTemperaturaServicio' existan y sean correctos
        temperaturas = CambioTemperaturaServicio.getDatos(nombreArchivo);
        ciudades = CambioTemperaturaServicio.getCiudades(temperaturas);

        DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>(ciudades.toArray(new String[0]));
        cmbCiudad.setModel(modelo);
    }

    // ESTE ES EL MÉTODO PRINCIPAL QUE FALTABA Y HACE QUE LA APLICACIÓN INICIE
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                FrmTemperaturas frame = new FrmTemperaturas();
                frame.setVisible(true);
            }
        });
    }
}