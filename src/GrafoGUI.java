import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;

public class GrafoGUI extends JFrame {

    private Grafo grafo;
    private final GrafoPanel grafoPanel;

    private final JTable tbMatrizAdyacencia;
    private final JTextArea txtResultado;
    private final JTextField txtX;
    private final JTextField txtY;
    private final JTextField txtV1;
    private final JTextField txtV2;
    private final JComboBox<GrafoEjemplos.Ejemplo> cmbEjemplos;

    private boolean autoLayoutActivo;

    public GrafoGUI() {
        super("Representación de grafos en Java");

        grafo = new Grafo();
        grafoPanel = new GrafoPanel(grafo);
        tbMatrizAdyacencia = new JTable();
        txtResultado = new JTextArea(14, 28);
        txtX = new JTextField(6);
        txtY = new JTextField(6);
        txtV1 = new JTextField(6);
        txtV2 = new JTextField(6);
        cmbEjemplos = new JComboBox<>();

        autoLayoutActivo = false;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(crearPanelSuperior(), BorderLayout.NORTH);
        add(crearPanelCentral(), BorderLayout.CENTER);
        add(crearPanelLateral(), BorderLayout.WEST);

        configurarTabla();
        configurarResultado();

        cargarEjemplos();

        grafoPanel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (autoLayoutActivo && grafo.getNumeroVertices() > 0) {
                    grafo.distribuirCircular(grafoPanel.getWidth(), grafoPanel.getHeight());
                    grafoPanel.repaint();
                }
            }
        });

        pack();
        setMinimumSize(new Dimension(1200, 780));
        setLocationRelativeTo(null);

        SwingUtilities.invokeLater(this::cargarEjemploInicial);
    }

    // clase para el panel superior
    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Gestión de ejemplos y visualización",
                TitledBorder.LEFT,
                TitledBorder.TOP));

        JButton btnCargarEjemplo = new JButton("Cargar ejemplo");
        JButton btnNuevoGrafo = new JButton("Nuevo grafo vacío");
        JButton btnDistribuirCircular = new JButton("Distribución circular");

        btnCargarEjemplo.addActionListener(e -> cargarEjemploSeleccionado());
        btnNuevoGrafo.addActionListener(e -> crearGrafoVacio());
        btnDistribuirCircular.addActionListener(e -> aplicarDistribucionCircular());

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.gridy = 0;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Ejemplo:"), c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(cmbEjemplos, c);

        c.gridx = 2;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        panel.add(btnCargarEjemplo, c);

        c.gridx = 3;
        panel.add(btnNuevoGrafo, c);

        c.gridx = 4;
        panel.add(btnDistribuirCircular, c);

        return panel;
    }

    private JSplitPane crearPanelCentral() {
        JPanel panelGraphContainer = new JPanel(new BorderLayout());
        panelGraphContainer.setBorder(BorderFactory.createTitledBorder("Panel de grafo"));
        grafoPanel.setPreferredSize(new Dimension(700, 520));
        panelGraphContainer.add(grafoPanel, BorderLayout.CENTER);

        JPanel panelMatriz = new JPanel(new BorderLayout());
        panelMatriz.setBorder(BorderFactory.createTitledBorder("Matriz de adyacencia"));
        tbMatrizAdyacencia.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tbMatrizAdyacencia.setFillsViewportHeight(true);
        tbMatrizAdyacencia.setRowHeight(24);
        panelMatriz.add(new JScrollPane(tbMatrizAdyacencia), BorderLayout.CENTER);

        JSplitPane vertical = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelGraphContainer, panelMatriz);
        vertical.setResizeWeight(0.72);
        vertical.setContinuousLayout(true);
        return vertical;
    }

    private JPanel crearPanelLateral() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setPreferredSize(new Dimension(320, 0));

        JPanel panelControles = new JPanel(new GridBagLayout());
        panelControles.setBorder(BorderFactory.createTitledBorder("Construcción manual"));

        JButton btnAgregarVertice = new JButton("Agregar vértice");
        JButton btnAgregarArista = new JButton("Agregar arista");

        btnAgregarVertice.addActionListener(e -> agregarVerticeManual());
        btnAgregarArista.addActionListener(e -> agregarAristaManual());

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        c.gridx = 0;
        c.gridy = 0;
        panelControles.add(new JLabel("Coordenada X:"), c);
        c.gridy = 1;
        panelControles.add(txtX, c);

        c.gridy = 2;
        panelControles.add(new JLabel("Coordenada Y:"), c);
        c.gridy = 3;
        panelControles.add(txtY, c);

        c.gridy = 4;
        panelControles.add(btnAgregarVertice, c);

        c.gridy = 5;
        panelControles.add(new JLabel("Índice v1:"), c);
        c.gridy = 6;
        panelControles.add(txtV1, c);

        c.gridy = 7;
        panelControles.add(new JLabel("Índice v2:"), c);
        c.gridy = 8;
        panelControles.add(txtV2, c);

        c.gridy = 9;
        panelControles.add(btnAgregarArista, c);

        txtResultado.setEditable(false);
        txtResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollResultado = new JScrollPane(txtResultado);
        scrollResultado.setBorder(BorderFactory.createTitledBorder("Resumen del grafo"));

        panel.add(panelControles, BorderLayout.NORTH);
        panel.add(scrollResultado, BorderLayout.CENTER);

        return panel;
    }

    private void configurarTabla() {
        tbMatrizAdyacencia.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        tbMatrizAdyacencia.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }

    private void configurarResultado() {
        txtResultado.setText("Seleccione un ejemplo o cree un grafo manualmente.\n");
    }

    private void cargarEjemplos() {
        DefaultComboBoxModel<GrafoEjemplos.Ejemplo> modelo = new DefaultComboBoxModel<>();
        List<GrafoEjemplos.Ejemplo> ejemplos = GrafoEjemplos.obtenerEjemplos();
        for (GrafoEjemplos.Ejemplo ejemplo : ejemplos) {
            modelo.addElement(ejemplo);
        }
        cmbEjemplos.setModel(modelo);
    }

    private void cargarEjemploInicial() {
        if (cmbEjemplos.getItemCount() > 0) {
            cmbEjemplos.setSelectedIndex(0);
            cargarEjemploSeleccionado();
        }
    }

    private void cargarEjemploSeleccionado() {
        GrafoEjemplos.Ejemplo ejemplo = (GrafoEjemplos.Ejemplo) cmbEjemplos.getSelectedItem();
        if (ejemplo == null) {
            return;
        }

        grafo = ejemplo.crearGrafo();
        grafoPanel.setGrafo(grafo);
        autoLayoutActivo = true;
        actualizarVista();
    }

    private void crearGrafoVacio() {
        grafo = new Grafo();
        grafoPanel.setGrafo(grafo);
        autoLayoutActivo = false;
        actualizarVista();
    }

    private void aplicarDistribucionCircular() {
        grafo.distribuirCircular(grafoPanel.getWidth(), grafoPanel.getHeight());
        autoLayoutActivo = true;
        grafoPanel.repaint();
        actualizarVista();
    }

    private void agregarVerticeManual() {
        try {
            int x = Integer.parseInt(txtX.getText().trim());
            int y = Integer.parseInt(txtY.getText().trim());
            grafo.agregarVertice(x, y);
            autoLayoutActivo = false;
            actualizarVista();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese coordenadas numéricas válidas para el vértice.",
                    "Error de entrada",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarAristaManual() {
        try {
            int v1 = Integer.parseInt(txtV1.getText().trim());
            int v2 = Integer.parseInt(txtV2.getText().trim());
            boolean agregada = grafo.agregarArista(v1, v2);
            if (!agregada) {
                JOptionPane.showMessageDialog(this,
                        "No fue posible agregar la arista. Verifique que los índices existan, que sean distintos y que la arista no esté repetida.",
                        "Validación",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            actualizarVista();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese índices numéricos válidos para los vértices.",
                    "Error de entrada",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarVista() {
        actualizarTablaMatriz();
        actualizarResumen();
        grafoPanel.repaint();
    }

    private void actualizarTablaMatriz() {
        int n = grafo.getNumeroVertices();
        String[] columnas = new String[n + 1];
        columnas[0] = "Vértice";
        for (int i = 0; i < n; i++) {
            columnas[i + 1] = grafo.getVertices().get(i).getEtiqueta();
        }

        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        boolean[][] matriz = grafo.getMatrizAdyacencia();
        for (int i = 0; i < n; i++) {
            Object[] fila = new Object[n + 1];
            fila[0] = grafo.getVertices().get(i).getEtiqueta();
            for (int j = 0; j < n; j++) {
                fila[j + 1] = matriz[i][j] ? 1 : 0;
            }
            modelo.addRow(fila);
        }

        tbMatrizAdyacencia.setModel(modelo);
        ajustarAnchoColumnas();
    }

    private void ajustarAnchoColumnas() {
        for (int i = 0; i < tbMatrizAdyacencia.getColumnCount(); i++) {
            int ancho = 80;
            if (i == 0) {
                ancho = 110;
            }
            tbMatrizAdyacencia.getColumnModel().getColumn(i).setPreferredWidth(ancho);
        }
    }
// indica lo nuevo que agregamos al programa
    private void actualizarResumen() {
        StringBuilder sb = new StringBuilder();
        sb.append("Número de vértices: ").append(grafo.getNumeroVertices()).append('\n');
        sb.append("Número de aristas: ").append(grafo.getNumeroAristas()).append('\n');
        sb.append('\n');
        sb.append("Lista de vértices:\n");
        sb.append(grafo.obtenerListaVertices());
        sb.append('\n');
        sb.append("Lista de aristas:\n");
        sb.append(grafo.obtenerListaAristas().isEmpty() ? "(sin aristas)\n" : grafo.obtenerListaAristas());

        txtResultado.setText(sb.toString());
        txtResultado.setCaretPosition(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GrafoGUI gui = new GrafoGUI();
            gui.setVisible(true);
        });
    }
}
