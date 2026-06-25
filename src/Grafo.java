import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Grafo {
    private static final int CAPACIDAD_INICIAL = 20;
    private static final int MARGEN_LAYOUT = 70;

    private final List<Vertice> vertices;
    private boolean[][] matrizAdyacencia;
    private int numeroAristas;
    private int contadorEtiquetasAutomaticas;

    public Grafo() {
        this(CAPACIDAD_INICIAL);
    }

    public Grafo(int capacidadInicial) {
        if (capacidadInicial <= 0) {
            throw new IllegalArgumentException("La capacidad inicial debe ser mayor que cero.");
        }
        this.vertices = new ArrayList<>();
        this.matrizAdyacencia = new boolean[capacidadInicial][capacidadInicial];
        this.numeroAristas = 0;
        this.contadorEtiquetasAutomaticas = 1;
    }

    public void limpiar() {
        vertices.clear();
        numeroAristas = 0;
        contadorEtiquetasAutomaticas = 1;
        for (int i = 0; i < matrizAdyacencia.length; i++) {
            for (int j = 0; j < matrizAdyacencia[i].length; j++) {
                matrizAdyacencia[i][j] = false;
            }
        }
    }

    public Vertice agregarVertice(int x, int y) {
        String etiqueta = generarEtiquetaAutomatica();
        Vertice vertice = new Vertice(x, y, etiqueta);
        agregarVertice(vertice);
        return vertice;
    }

    public void agregarVertice(Vertice vertice) {
        if (vertice == null) {
            throw new IllegalArgumentException("El vértice no puede ser nulo.");
        }
        asegurarCapacidad(vertices.size() + 1);
        vertices.add(vertice);
    }

    public boolean agregarArista(int indiceOrigen, int indiceDestino) {
        if (!indiceValido(indiceOrigen) || !indiceValido(indiceDestino)) {
            return false;
        }
        if (indiceOrigen == indiceDestino) {
            return false;
        }
        if (matrizAdyacencia[indiceOrigen][indiceDestino]) {
            return false;
        }
        matrizAdyacencia[indiceOrigen][indiceDestino] = true;
        matrizAdyacencia[indiceDestino][indiceOrigen] = true;
        numeroAristas++;
        return true;
    }
// clase para eliminar las aristas que queramos
    public boolean eliminarArista(int indiceOrigen, int indiceDestino) {
        if (!indiceValido(indiceOrigen) || !indiceValido(indiceDestino)) {
            return false;
        }
        if (!matrizAdyacencia[indiceOrigen][indiceDestino]) {
            return false;
        }
        matrizAdyacencia[indiceOrigen][indiceDestino] = false;
        matrizAdyacencia[indiceDestino][indiceOrigen] = false;
        numeroAristas--;
        return true;
    }

    public List<Vertice> getVertices() {
        return Collections.unmodifiableList(vertices);
    }

    public boolean[][] getMatrizAdyacencia() {
        boolean[][] copia = new boolean[vertices.size()][vertices.size()];
        for (int i = 0; i < vertices.size(); i++) {
            for (int j = 0; j < vertices.size(); j++) {
                copia[i][j] = matrizAdyacencia[i][j];
            }
        }
        return copia;
    }

    public int getNumeroVertices() {
        return vertices.size();
    }

    public int getNumeroAristas() {
        return numeroAristas;
    }

    public String generarEtiquetaAutomatica() {
        return "V" + contadorEtiquetasAutomaticas++;
    }

    public Vertice obtenerVertice(int indice) {
        if (!indiceValido(indice)) {
            throw new IndexOutOfBoundsException("Índice de vértice fuera de rango.");
        }
        return vertices.get(indice);
    }

    public List<Arista> obtenerAristas() {
        List<Arista> aristas = new ArrayList<>();
        for (int i = 0; i < vertices.size(); i++) {
            for (int j = i + 1; j < vertices.size(); j++) {
                if (matrizAdyacencia[i][j]) {
                    aristas.add(new Arista(i, j));
                }
            }
        }
        return aristas;
    }

    public String obtenerListaVertices() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vertices.size(); i++) {
            sb.append(i).append(": ").append(vertices.get(i)).append(System.lineSeparator());
        }
        return sb.toString();
    }

    public String obtenerListaAristas() {
        StringBuilder sb = new StringBuilder();
        for (Arista arista : obtenerAristas()) {
            Vertice origen = vertices.get(arista.getOrigen());
            Vertice destino = vertices.get(arista.getDestino());
            sb.append(origen.getEtiqueta()).append(" - ").append(destino.getEtiqueta()).append(System.lineSeparator());
        }
        return sb.toString();
    }

    public String[][] obtenerMatrizComoTexto() {
        int n = vertices.size();
        String[][] texto = new String[n + 1][n + 1];
        texto[0][0] = "Vértice";
        for (int i = 0; i < n; i++) {
            texto[0][i + 1] = vertices.get(i).getEtiqueta();
            texto[i + 1][0] = vertices.get(i).getEtiqueta();
            for (int j = 0; j < n; j++) {
                texto[i + 1][j + 1] = matrizAdyacencia[i][j] ? "1" : "0";
            }
        }
        return texto;
    }

    public void distribuirCircular(int ancho, int alto) {
        int n = vertices.size();
        if (n == 0) {
            return;
        }

        if (ancho <= 0) {
            ancho = 800;
        }
        if (alto <= 0) {
            alto = 600;
        }

        int centroX = ancho / 2;
        int centroY = alto / 2;
        int radio = Math.max(70, Math.min(ancho, alto) / 2 - MARGEN_LAYOUT);
        if (n == 1) {
            vertices.get(0).setPosicion(centroX, centroY);
            return;
        }

        for (int i = 0; i < n; i++) {
            double angulo = -Math.PI / 2 + (2 * Math.PI * i / n);
            int x = (int) Math.round(centroX + radio * Math.cos(angulo));
            int y = (int) Math.round(centroY + radio * Math.sin(angulo));
            vertices.get(i).setPosicion(x, y);
        }
    }

    private void asegurarCapacidad(int tamanoMinimo) {
        if (tamanoMinimo <= matrizAdyacencia.length) {
            return;
        }
        int nuevoTamano = Math.max(tamanoMinimo, matrizAdyacencia.length * 2);
        boolean[][] nuevaMatriz = new boolean[nuevoTamano][nuevoTamano];
        for (int i = 0; i < matrizAdyacencia.length; i++) {
            System.arraycopy(matrizAdyacencia[i], 0, nuevaMatriz[i], 0, matrizAdyacencia[i].length);
        }
        matrizAdyacencia = nuevaMatriz;
    }

    private boolean indiceValido(int indice) {
        return indice >= 0 && indice < vertices.size();
    }
}
