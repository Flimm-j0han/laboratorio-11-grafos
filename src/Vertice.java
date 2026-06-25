public class Vertice {
    private int x;
    private int y;
    private final String etiqueta;
// clase paara nuestros vertices
    public Vertice(int x, int y, String etiqueta) {
        if (etiqueta == null || etiqueta.trim().isEmpty()) {
            throw new IllegalArgumentException("La etiqueta del vértice no puede estar vacía.");
        }
        this.x = x;
        this.y = y;
        this.etiqueta = etiqueta.trim();
    }
// salidas de nuestros nodos
    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public void setPosicion(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public String toString() {
        return etiqueta + " (" + x + ", " + y + ")";
    }
}
