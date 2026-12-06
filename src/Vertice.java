import java.util.ArrayList;

// Ubicación del mapa de entregas (vértice del grafo).
// Guarda su nombre y su lista de adyacencia: las aristas que la conectan directamente con otras ubicaciones.
public class Vertice {

    // Atributos
    private final String nombre;              // nombre único de la ubicación, por ejemplo "Tienda"
    private final ArrayList<Arista> aristas;  // lista de adyacencia

    // Constructor
    public Vertice(String nombre) {
        this.nombre = nombre;
        this.aristas = new ArrayList<>(); // el vértice nace sin conexiones
    }

    // Getters
    // No hay setNombre a propósito: cambiar el nombre desde afuera podría dejar dos vértices iguales en el grafo.
    public String getNombre() {
        return nombre;
    }

    public ArrayList<Arista> getAristas() {
        return aristas;
    }

    public int getCantidadVecinos() {
        return aristas.size();
    }

    // Operaciones

    // 1. Agregar una arista a la lista de adyacencia.
    // Es de acceso de paquete para que solo el Grafo la use y así siempre se registre en ambas direcciones.
    void agregarArista(Arista arista) {
        aristas.add(arista);
    }

    // 2. Buscar la arista que llega a otro vértice; devuelve null si no son vecinos
    public Arista buscarAristaHacia(Vertice otro) {
        for (Arista arista : aristas) {
            if (arista.getDestino() == otro) {
                return arista;
            }
        }
        return null;
    }

    // 3. Indicar si hay una arista directa hacia otro vértice
    public boolean esAdyacenteA(Vertice otro) {
        return buscarAristaHacia(otro) != null;
    }

    // toString(): por ejemplo "Zapote (2 conexiones)"
    @Override
    public String toString() {
        return nombre + " (" + aristas.size() + " conexiones)";
    }
}
