import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

// Grafo ponderado y no dirigido que representa el mapa de entregas.
// Los vértices son ubicaciones (la Tienda y las de los clientes) y los pesos de las aristas son
// las distancias en km entre ellas. Se implementa con listas de adyacencia (cada Vertice guarda sus aristas).
// Al ser no dirigido, cada arista se registra en ambas direcciones con el mismo peso.
public class Grafo {

    // Constantes
    public static final String UBICACION_TIENDA = "Tienda"; // vértice de la Tienda en el mapa precargado

    // Atributos
    private final ArrayList<Vertice> vertices; // todas las ubicaciones del mapa

    // Constructor
    public Grafo() {
        this.vertices = new ArrayList<>(); // el grafo nace vacío
    }

    // Getters
    public ArrayList<Vertice> getVertices() {
        return vertices;
    }

    public int getCantidadVertices() {
        return vertices.size();
    }

    // Cada conexión está guardada dos veces (una por dirección), por eso se divide entre 2
    public int getCantidadAristas() {
        int total = 0;
        for (Vertice vertice : vertices) {
            total += vertice.getCantidadVecinos();
        }
        return total / 2;
    }

    // Devuelve el vértice en una posición (de 0 a getCantidadVertices() - 1). Útil para Dijkstra con arreglos.
    public Vertice getVertice(int indice) {
        return vertices.get(indice);
    }

    // Operaciones

    // 1. Insertar una ubicación nueva.
    // Devuelve false si ya existe (no se duplican vértices); lanza excepción si el nombre viene vacío.
    public boolean insertarVertice(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la ubicación no puede quedar vacío.");
        }
        if (existeVertice(nombre)) {
            return false;
        }
        vertices.add(new Vertice(nombre.trim()));
        return true;
    }

    // 2. Insertar una arista entre dos ubicaciones existentes, en ambas direcciones y con el mismo peso.
    // Lanza IllegalArgumentException con un mensaje claro si algo no es válido, para que el menú lo muestre.
    public void insertarArista(String origen, String destino, double distancia) {
        Vertice verticeOrigen = buscarVertice(origen);
        Vertice verticeDestino = buscarVertice(destino);

        if (verticeOrigen == null) {
            throw new IllegalArgumentException("La ubicación \"" + origen + "\" no existe en el mapa.");
        }
        if (verticeDestino == null) {
            throw new IllegalArgumentException("La ubicación \"" + destino + "\" no existe en el mapa.");
        }
        if (verticeOrigen == verticeDestino) {
            throw new IllegalArgumentException("No se puede conectar una ubicación consigo misma.");
        }
        if (!Double.isFinite(distancia) || distancia <= 0) {
            throw new IllegalArgumentException("La distancia debe ser finita y mayor que cero.");
        }
        if (verticeOrigen.esAdyacenteA(verticeDestino)) {
            throw new IllegalArgumentException("Ya existe una conexión entre \"" + verticeOrigen.getNombre()
                    + "\" y \"" + verticeDestino.getNombre() + "\".");
        }

        verticeOrigen.agregarArista(new Arista(verticeDestino, distancia)); // ida
        verticeDestino.agregarArista(new Arista(verticeOrigen, distancia)); // vuelta, mismo peso
    }

    // 3. Buscar un vértice por nombre, sin distinguir mayúsculas ni espacios al inicio o al final.
    // Devuelve null si no existe.
    public Vertice buscarVertice(String nombre) {
        if (nombre == null) {
            return null;
        }
        String nombreBuscado = nombre.trim();
        for (Vertice vertice : vertices) {
            if (vertice.getNombre().equalsIgnoreCase(nombreBuscado)) {
                return vertice;
            }
        }
        return null;
    }

    // 4. Indicar si una ubicación ya está en el mapa (lo usa ColaClientes antes de agregar la del cliente)
    public boolean existeVertice(String nombre) {
        return buscarVertice(nombre) != null;
    }

    // 5. Posición de un vértice en la lista, o -1 si no existe. Útil para los arreglos de Dijkstra.
    public int indiceDe(String nombre) {
        Vertice vertice = buscarVertice(nombre);
        return (vertice == null) ? -1 : vertices.indexOf(vertice);
    }

    // 6. Verificar si hay algún camino entre dos ubicaciones, con un recorrido en anchura (BFS).
    // Se usa antes de atender a un cliente: su ubicación debe estar conectada con la de la Tienda.
    // Si ambas son la misma ubicación se considera conectada; si alguna no existe, devuelve false.
    public boolean estaConectado(String origen, String destino) {
        Vertice inicio = buscarVertice(origen);
        Vertice fin = buscarVertice(destino);

        if (inicio == null || fin == null) {
            return false;
        }
        if (inicio == fin) {
            return true;
        }

        boolean[] visitados = new boolean[vertices.size()]; // visitados[i]: ya se metió el vértice i a la cola
        Queue<Vertice> cola = new LinkedList<>();           // vértices pendientes de revisar

        cola.add(inicio);
        visitados[vertices.indexOf(inicio)] = true;

        while (!cola.isEmpty()) {
            Vertice actual = cola.poll();
            for (Arista arista : actual.getAristas()) {
                Vertice vecino = arista.getDestino();
                int indiceVecino = vertices.indexOf(vecino);
                if (!visitados[indiceVecino]) {
                    if (vecino == fin) {
                        return true; // se llegó al destino: hay camino
                    }
                    visitados[indiceVecino] = true;
                    cola.add(vecino);
                }
            }
        }
        return false; // se recorrió todo lo alcanzable y no apareció el destino
    }

    // 7. Mostrar el mapa en consola: conexiones (cada una una sola vez) y lista de adyacencia
    public void mostrarMapa() {
        System.out.println("\n================== MAPA DE ENTREGAS ==================");

        if (vertices.isEmpty()) {
            System.out.println("El mapa no tiene ubicaciones registradas.");
            System.out.println("======================================================");
            return;
        }

        System.out.printf("Ubicaciones: %d | Conexiones: %d%n", getCantidadVertices(), getCantidadAristas());

        System.out.println("\n--- Conexiones ---");
        if (getCantidadAristas() == 0) {
            System.out.println("  (no hay conexiones registradas)");
        }
        // Para no repetir cada conexión, solo se imprime cuando el destino está después del origen en la lista
        for (int i = 0; i < vertices.size(); i++) {
            Vertice origen = vertices.get(i);
            for (Arista arista : origen.getAristas()) {
                if (vertices.indexOf(arista.getDestino()) > i) {
                    System.out.printf("  %-12s <-> %-12s : %6.1f km%n",
                            origen.getNombre(), arista.getDestino().getNombre(), arista.getDistancia());
                }
            }
        }

        System.out.println("\n--- Lista de adyacencia ---");
        for (Vertice vertice : vertices) {
            System.out.printf("  %-12s -> %s%n", vertice.getNombre(), describirVecinos(vertice));
        }
        System.out.println("======================================================");
    }

    // Arma el texto con los vecinos de un vértice separados por comas, o "(sin conexiones)"
    private String describirVecinos(Vertice vertice) {
        if (vertice.getAristas().isEmpty()) {
            return "(sin conexiones)";
        }
        StringBuilder texto = new StringBuilder();
        for (Arista arista : vertice.getAristas()) {
            if (texto.length() > 0) {
                texto.append(", ");
            }
            texto.append(arista);
        }
        return texto.toString();
    }

    // 8. Crear el mapa básico con el que arranca el programa: la Tienda y 7 ubicaciones conectadas.
    // Hay varios caminos entre algunas ubicaciones para probar que Dijkstra elige el más corto
    // (por ejemplo, de Tienda a Curridabat: por Zapote 6.0 km o por San Pedro 6.5 km).
    public static Grafo crearMapaPrecargado() {
        Grafo mapa = new Grafo();

        String[] ubicaciones = {
                UBICACION_TIENDA, "San Pedro", "Zapote", "Sabanilla",
                "Curridabat", "Guadalupe", "Moravia", "Tres Rios"
        };
        for (String ubicacion : ubicaciones) {
            mapa.insertarVertice(ubicacion);
        }

        // Distancias aproximadas en km
        mapa.insertarArista(UBICACION_TIENDA, "San Pedro", 3.0);
        mapa.insertarArista(UBICACION_TIENDA, "Zapote", 4.0);
        mapa.insertarArista("San Pedro", "Sabanilla", 2.5);
        mapa.insertarArista("San Pedro", "Curridabat", 3.5);
        mapa.insertarArista("San Pedro", "Guadalupe", 3.0);
        mapa.insertarArista("Zapote", "Curridabat", 2.0);
        mapa.insertarArista("Sabanilla", "Guadalupe", 4.0);
        mapa.insertarArista("Sabanilla", "Moravia", 5.0);
        mapa.insertarArista("Guadalupe", "Moravia", 3.5);
        mapa.insertarArista("Curridabat", "Tres Rios", 6.0);
        mapa.insertarArista("Sabanilla", "Tres Rios", 7.5);

        return mapa;
    }

    // 9. Camino más corto entre dos ubicaciones (algoritmo de Dijkstra).
    // Devuelve una Ruta con el camino y la distancia total, o null si alguna no existe o no hay camino.
    public Ruta caminoMasCorto(String origen, String destino) {
        int inicio = indiceDe(origen);
        int fin = indiceDe(destino);
        if (inicio == -1 || fin == -1) {
            return null; // eso quiero decir que alguna de las ubicaciones no se encuentran en el mapa.
        }

        int n = getCantidadVertices();
        double[] distancias = new double[n];   // mejor distancia conocida desde el origen
        int[] anteriores = new int[n];         // de qué vértice se llegó a cada uno (-1 = ninguno)
        boolean[] visitados = new boolean[n];  // vértices con distancia ya definitiva

        // Al inicio ningún vértice es alcanzable, excepto el origen (distancia 0)
        for (int i = 0; i < n; i++) {
            distancias[i] = Double.POSITIVE_INFINITY; // permite también distancias finitas máximas
            anteriores[i] = -1;
        }
        distancias[inicio] = 0;

        for (int paso = 0; paso < n; paso++) {
            // Elegir el vértice no visitado con la menor distancia
            int actual = -1;
            for (int i = 0; i < n; i++) {
                if (!visitados[i] && (actual == -1 || distancias[i] < distancias[actual])) {
                    actual = i;
                }
            }
            if (distancias[actual] == Double.POSITIVE_INFINITY) {
                break; // los que quedan no son alcanzables desde el origen
            }
            visitados[actual] = true;

            // Relajar las aristas: ver si pasar por "actual" acorta el camino hacia cada vecino
            for (Arista arista : getVertice(actual).getAristas()) {
                int vecino = indiceDe(arista.getDestino().getNombre());
                double nuevaDistancia = distancias[actual] + arista.getDistancia();
                if (!visitados[vecino] && nuevaDistancia < distancias[vecino]) {
                    distancias[vecino] = nuevaDistancia;
                    anteriores[vecino] = actual; // se llega al vecino desde "actual"
                }
            }
        }
        if (distancias[fin] == Double.POSITIVE_INFINITY){
            return null; // No existe camino entre las 2 ubicaciones
        }

        // Reconstruir el camino desde el destino hacia atrás, siguiendo los anteriores
        ArrayList<String> camino = new ArrayList<>();
        for (int i = fin; i != -1; i = anteriores[i]) {
            camino.add(0, getVertice(i).getNombre()); // se agrega al inicio para que quede en orden
        }
        return new Ruta(camino, distancias[fin]);
    }
}
