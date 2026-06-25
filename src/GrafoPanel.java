import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

public class GrafoPanel extends JPanel {
    private static final int RADIO_VERTICE = 22;

    private Grafo grafo;

    public GrafoPanel(Grafo grafo) {
        this.grafo = grafo;
        setBackground(Color.WHITE);
    }

    public void setGrafo(Grafo grafo) {
        this.grafo = grafo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (grafo == null) {
            return;
        }

        Graphics2D g2d = (Graphics2D) g.create();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            List<Vertice> vertices = grafo.getVertices();
            boolean[][] matriz = grafo.getMatrizAdyacencia();

            g2d.setStroke(new BasicStroke(2f));
            g2d.setColor(new Color(90, 90, 90));

            for (int i = 0; i < vertices.size(); i++) {
                for (int j = i + 1; j < vertices.size(); j++) {
                    if (matriz[i][j]) {
                        Vertice origen = vertices.get(i);
                        Vertice destino = vertices.get(j);
                        g2d.drawLine(origen.getX(), origen.getY(), destino.getX(), destino.getY());
                    }
                }
            }

            for (Vertice vertice : vertices) {
                int x = vertice.getX() - RADIO_VERTICE;
                int y = vertice.getY() - RADIO_VERTICE;

                g2d.setColor(new Color(72, 123, 196));
                g2d.fillOval(x, y, RADIO_VERTICE * 2, RADIO_VERTICE * 2);

                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawOval(x, y, RADIO_VERTICE * 2, RADIO_VERTICE * 2);

                String etiqueta = vertice.getEtiqueta();
                FontMetrics fm = g2d.getFontMetrics();
                int labelWidth = fm.stringWidth(etiqueta);
                int labelX = vertice.getX() - labelWidth / 2;
                int labelY = vertice.getY() + (fm.getAscent() / 2) - 2;

                g2d.setColor(Color.BLACK);
                g2d.drawString(etiqueta, labelX, labelY);
            }
        } finally {
            g2d.dispose();
        }
    }
}
