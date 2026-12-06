import java.util.ArrayList;

// Resultado del algoritmo de Dijkstra: el camino más corto entre dos ubicaciones y su distancia total.
public class Ruta {

    // Atributos
    private final ArrayList<String> camino; // ubicaciones en orden, desde el origen hasta el destino
    private final double distanciaTotal;    // suma de los pesos de las aristas del camino, en km

    // Constructor
    public Ruta(ArrayList<String> camino, double distanciaTotal) {
        this.camino = camino;
        this.distanciaTotal = distanciaTotal;
    }

    // Getters
    public ArrayList<String> getCamino() {
        return camino;
    }

    public double getDistanciaTotal() {
        return distanciaTotal;
    }

    // toString(): por ejemplo "Tienda -> Zapote -> Curridabat (6.0 km)"
    @Override
    public String toString() {
        return String.join(" -> ", camino) + String.format(" (%.1f km)", distanciaTotal);
    }
}