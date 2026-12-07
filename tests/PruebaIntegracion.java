import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;

/** Pruebas de integración de las estructuras y de los flujos reales del menú. */
public class PruebaIntegracion {
    private static int comprobaciones;

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.US); // salidas decimales reproducibles en las pruebas
        probarMapa();
        probarColaYAtencion();
        probarMenu();
        System.out.println("OK: " + comprobaciones + " comprobaciones de integración.");
    }

    private static void probarMapa() {
        Grafo mapa = Grafo.crearMapaPrecargado();
        verificar(mapa.getCantidadVertices() == 8, "Ocho ubicaciones precargadas");
        verificar(mapa.getCantidadAristas() == 11, "Once conexiones precargadas");
        Ruta ruta = mapa.caminoMasCorto("Tienda", "Curridabat");
        verificar(ruta.getCamino().equals(Arrays.asList("Tienda", "Zapote", "Curridabat")),
                "Dijkstra elige el camino menor entre varias alternativas");
        verificar(ruta.getDistanciaTotal() == 6.0, "Distancia mínima de 6 km");
        verificar(mapa.caminoMasCorto("Curridabat", "Tienda").getDistanciaTotal() == 6.0,
                "Misma distancia en ambas direcciones");
        verificar(mapa.caminoMasCorto(" tienda ", "TIENDA").getDistanciaTotal() == 0,
                "Misma ubicación, espacios y mayúsculas");
        mapa.insertarVertice("Aislada");
        verificar(mapa.caminoMasCorto("Tienda", "Aislada") == null, "Destino desconectado");
        verificar(mapa.caminoMasCorto("No existe", "Tienda") == null, "Origen inexistente");
        verificar(!mapa.insertarVertice(" aislada "), "No duplica ubicaciones");
        rechazar(() -> mapa.insertarVertice(" "), "Nombre vacío");
        rechazar(() -> mapa.insertarArista("Tienda", "No existe", 1), "Destino inexistente");
        rechazar(() -> mapa.insertarArista("Tienda", "Tienda", 1), "Autoconexión");
        rechazar(() -> mapa.insertarArista("San Pedro", "Tienda", 1), "Conexión inversa duplicada");
        for (double distancia : new double[] {0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            rechazar(() -> mapa.insertarArista("Tienda", "Aislada", distancia), "Distancia inválida");
        }
        mapa.insertarArista("Tienda", "Aislada", 2.5);
        verificar(mapa.estaConectado("Aislada", "Tienda"), "Conexión nueva bidireccional");
        rechazar(() -> new Cliente("Ana", 1, " "), "Ubicación obligatoria");
        Grafo extremo = new Grafo();
        extremo.insertarVertice("A");
        extremo.insertarVertice("B");
        extremo.insertarArista("A", "B", Double.MAX_VALUE);
        verificar(extremo.caminoMasCorto("A", "B").getDistanciaTotal() == Double.MAX_VALUE,
                "Acepta la mayor distancia finita representable");
    }

    private static void probarColaYAtencion() {
        Tienda tienda = new Tienda("Prueba");
        verificar(tienda.getUbicacion().equals(Grafo.UBICACION_TIENDA), "Ubicación de la tienda");
        Cliente aislado = new Cliente("Aislado", 3, "Zona nueva");
        Cliente segundo = new Cliente("Segundo", 3, "Tienda");
        Cliente basico = new Cliente("Básico", 1, "San Pedro");
        tienda.agregarProducto(new Producto("Arroz", 1000, "Granos", 10));
        verificar(tienda.agregarAlCarrito(aislado, "Arroz", 2) == Tienda.COMPRA_OK, "Compra válida");
        tienda.encolarCliente(basico);
        tienda.encolarCliente(aislado);
        tienda.encolarCliente(segundo);
        verificar(tienda.getMapa().existeVertice("Zona nueva"), "Registro automático al encolar");
        verificar(tienda.atenderSiguiente() == null, "Bloquea cliente desconectado");
        verificar(tienda.atenderSiguiente() == null && tienda.hayClientesEnCola(), "Conserva el frente bloqueado");
        verificar(aislado.getCarrito().buscar("Arroz").getCantidad() == 2, "Conserva el carrito");
        tienda.getMapa().insertarArista("Tienda", "Zona nueva", 1);
        verificar(tienda.atenderSiguiente() == aislado, "Atiende tras conectar, sin volver a encolar");
        verificar(tienda.atenderSiguiente() == segundo, "Mantiene FIFO en empate y retiro en tienda");
        verificar(tienda.atenderSiguiente() == basico, "Respeta prioridad de atención");
        verificar(!tienda.hayClientesEnCola() && tienda.atenderSiguiente() == null, "Cola vacía");

        Grafo mapa = new Grafo();
        ColaClientes cola = new ColaClientes(mapa);
        cola.insertar(new Cliente("Directo", 1, "Casa"));
        verificar(mapa.existeVertice("Casa"), "Registro automático al insertar directamente en ColaClientes");
        cola.insertar(new Cliente("Otro", 1, " casa "));
        verificar(mapa.getCantidadVertices() == 1, "Clientes en la misma ubicación comparten vértice");

        Tienda extrema = new Tienda("Distancias extremas");
        extrema.getMapa().insertarVertice("Intermedia");
        extrema.getMapa().insertarArista("Tienda", "Intermedia", 1e308);
        extrema.encolarCliente(new Cliente("Lejano", 1, "Lejana"));
        extrema.getMapa().insertarArista("Intermedia", "Lejana", 1e308);
        verificar(extrema.atenderSiguiente() == null && extrema.hayClientesEnCola(),
                "Suma fuera de rango conserva al cliente sin fallar");
    }

    private static void probarMenu() throws Exception {
        String producto = "1\nArroz\n1000\nGranos\n\n10\n";
        String misma = ejecutarMenu(producto + "2\nAna\n1\nTienda\nArroz\n1\n\n3\n0\n");
        verificar(misma.contains("FACTURA") && misma.contains("Distancia: 0.0 km"),
                "Menú: factura y ruta en la misma ubicación");
        String varios = ejecutarMenu(producto + "2\nLuis\n2\nCurridabat\nArroz\n1\n\n3\n0\n");
        verificar(varios.contains("Camino: Tienda -> Zapote -> Curridabat")
                && varios.contains("Distancia total: 6.0 km"), "Menú: varios caminos");
        String desconectado = ejecutarMenu(producto
                + "2\nEva\n3\nCasa nueva\nArroz\n2\n\n3\n5\n8\n"
                + "7\nTienda\nCasa nueva\n2,5\n3\n5\n0\n");
        verificar(desconectado.contains("no está conectada") && desconectado.contains("1. Eva"),
                "Menú: cliente bloqueado permanece en la cola");
        verificar(desconectado.contains("Casa nueva") && desconectado.contains("Conexión agregada en ambas direcciones."),
                "Menú: muestra ubicación automática y permite conectarla");
        verificar(desconectado.indexOf("FACTURA") == desconectado.lastIndexOf("FACTURA")
                && desconectado.contains("Distancia total: 2.5 km")
                && desconectado.contains("No hay clientes en espera."), "Menú: atiende una vez tras conectar");
        String invalidos = ejecutarMenu("texto\n99\n6\n\nNueva\n6\n nueva \n"
                + "7\nTienda\nNueva\nNaN\nInfinity\n0\n-3\nabc\n1,5\n"
                + "7\nNueva\nTienda\n1\n7\nTienda\nTienda\n1\n"
                + "7\nTienda\nNo existe\n1\n8\n0\n");
        verificar(invalidos.contains("Ingrese un número entero") && invalidos.contains("entre 0 y 8"),
                "Menú: opciones inválidas");
        verificar(invalidos.contains("Este campo no puede quedar vacío") && invalidos.contains("La ubicación ya existe"),
                "Menú: nombres vacíos y duplicados");
        verificar(invalidos.contains("Ingrese una distancia finita") && invalidos.contains("1.5 km"),
                "Menú: distancias inválidas y coma decimal");
        verificar(invalidos.contains("Ya existe una conexión") && invalidos.contains("consigo misma")
                && invalidos.contains("no existe en el mapa"), "Menú: errores del grafo sin cerrar el programa");
        verificar(ejecutarMenu("3\n0\n").contains("No hay clientes en espera."), "Menú: atención sin clientes");
        verificar(ejecutarMenu("6\n").contains("Fin de la entrada"), "Menú: fin de entrada sin excepción");
    }

    private static String ejecutarMenu(String datos) throws Exception {
        PrintStream salidaOriginal = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream captura = new PrintStream(buffer, true, "UTF-8");
                Scanner entrada = new Scanner(datos)) {
            System.setOut(captura);
            new Main(entrada).menu();
        } finally {
            System.setOut(salidaOriginal);
        }
        return buffer.toString("UTF-8");
    }

    private static void rechazar(Runnable operacion, String descripcion) {
        boolean rechazada = false;
        try {
            operacion.run();
        } catch (IllegalArgumentException e) {
            rechazada = true;
        }
        verificar(rechazada, descripcion);
    }

    private static void verificar(boolean condicion, String descripcion) {
        if (!condicion) {
            throw new AssertionError(descripcion);
        }
        comprobaciones++;
    }
}
