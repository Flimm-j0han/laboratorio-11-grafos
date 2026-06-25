import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class GrafoEjemplos {

    public static final class Ejemplo {
        private final String nombre;
        private final String descripcion;
        private final Supplier<Grafo> constructor;

        public Ejemplo(String nombre, String descripcion, Supplier<Grafo> constructor) {
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.constructor = constructor;
        }

        public String getNombre() {
            return nombre;
        }

        public String getDescripcion() {
            return descripcion;
        }

        public Grafo crearGrafo() {
            return constructor.get();
        }

        @Override
        public String toString() {
            return nombre;
        }
    }

    private GrafoEjemplos() {
    }
 // creo mis dos ejemplos para que el cliente vea como funciona y como se ve
    public static List<Ejemplo> obtenerEjemplos() {
        List<Ejemplo> ejemplos = new ArrayList<>();


        ejemplos.add(new Ejemplo(
                "Mapa de buses",
                "Conexiones entre ciudades principales.",
                GrafoEjemplos::crearMapaCiudades));

        ejemplos.add(new Ejemplo(
                "Red informática",
                "Topología básica de una red con router, switches, PCs y servidor.",
                GrafoEjemplos::crearRedInformatica));




        return ejemplos;
    }



    private static Grafo crearMapaCiudades() {
        Grafo grafo = new Grafo();
        grafo.agregarVertice(new Vertice(0, 0, "Quito"));
        grafo.agregarVertice(new Vertice(0, 0, "Guayaquil"));
        grafo.agregarVertice(new Vertice(0, 0, "Cuenca"));
        grafo.agregarVertice(new Vertice(0, 0, "Manta"));
        grafo.agregarVertice(new Vertice(0, 0, "Loja"));

        grafo.agregarArista(0, 1);
        grafo.agregarArista(0, 2);
        grafo.agregarArista(0, 3);
        grafo.agregarArista(1, 3);
        grafo.agregarArista(2, 4);
        grafo.agregarArista(3, 4);

        grafo.distribuirCircular(900, 600);
        return grafo;
    }

    private static Grafo crearRedInformatica() {
        Grafo grafo = new Grafo();
        grafo.agregarVertice(new Vertice(0, 0, "Router"));
        grafo.agregarVertice(new Vertice(0, 0, "impresora1"));
        grafo.agregarVertice(new Vertice(0, 0, "impresora2"));
        grafo.agregarVertice(new Vertice(0, 0, "PC1"));
        grafo.agregarVertice(new Vertice(0, 0, "PC2"));
        grafo.agregarVertice(new Vertice(0, 0, "puntonet_clientes"));

        grafo.agregarArista(0, 1);
        grafo.agregarArista(0, 2);
        grafo.agregarArista(1, 3);
        grafo.agregarArista(1, 4);
        grafo.agregarArista(2, 4);
        grafo.agregarArista(2, 5);

        grafo.distribuirCircular(900, 600);
        return grafo;
    }
}
