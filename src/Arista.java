public class Arista {
    private final int origen;
    private final int destino;
// clase destinada para indicarnos el inicio y fin de los grafos
    public Arista(int origen, int destino) {
        this.origen = origen;
        this.destino = destino;
    }

    public int getOrigen() {
        return origen;
    }

    public int getDestino() {
        return destino;
    }

    @Override
    public String toString() {
        return origen + " - " + destino;
    }
}
