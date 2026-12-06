// Conexión entre dos ubicaciones del mapa, con su distancia en kilómetros.
// Como el grafo es no dirigido, cada conexión real se guarda dos veces: una arista en la
// lista de adyacencia de cada extremo, ambas con la misma distancia. Por eso la arista solo
// necesita conocer el vértice al que llega; el de salida es el dueño de la lista.
public class Arista {

    // Atributos
    private final Vertice destino;   // ubicación a la que llega la arista
    private final double distancia;  // peso de la arista en km (el Grafo valida que sea mayor que cero)

    // Constructor
    public Arista(Vertice destino, double distancia) {
        this.destino = destino;
        this.distancia = distancia;
    }

    // Getters
    public Vertice getDestino() {
        return destino;
    }

    public double getDistancia() {
        return distancia;
    }

    // toString(): por ejemplo "San Pedro (3.0 km)"
    @Override
    public String toString() {
        return String.format("%s (%.1f km)", destino.getNombre(), distancia);
    }
}
