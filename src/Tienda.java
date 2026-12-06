import java.util.List;

public class Tienda {

    // Resultados posibles al intentar poner un producto en el carrito
    public static final int COMPRA_OK = 0;
    public static final int PRODUCTO_NO_EXISTE = 1;
    public static final int STOCK_INSUFICIENTE = 2;
    public static final int CANTIDAD_INVALIDA = 3;

    // Atributos
    private final String nombre;
    private final String ubicacion;
    private final Grafo mapa; // mapa compartido con la cola para registrar ubicaciones
    private final ArbolProductos inventario; // inventario de productos (árbol binario de búsqueda)
    private final ColaClientes colaClientes; // clientes en espera (cola de prioridad)

    // Constructor
    public Tienda(String nombre) {
        this.nombre = nombre;
        this.inventario = new ArbolProductos();
        this.ubicacion = Grafo.UBICACION_TIENDA;
        this.mapa = Grafo.crearMapaPrecargado();
        this.colaClientes = new ColaClientes(mapa);
    }

    // Getters
    public String getNombre() {
        return nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public Grafo getMapa() {
        return mapa;
    }

    // Operaciones del inventario

    // Inserta un producto nuevo en el inventario; devuelve false si el nombre ya existe o es inválido
    public boolean agregarProducto(Producto producto) {
        return inventario.insertar(producto);
    }

    public boolean existeProducto(String nombreProducto) {
        return inventario.buscar(nombreProducto) != null;
    }

    // Suma unidades al stock de un producto que ya existe
    public boolean reabastecer(String nombreProducto, int cantidad) {
        if (cantidad <= 0) {
            return false;
        }
        return inventario.ajustarCantidad(nombreProducto, cantidad);
    }

    public List<Producto> obtenerDisponibles() {
        return inventario.listarDisponibles();
    }

    public boolean hayProductosDisponibles() {
        return !inventario.listarDisponibles().isEmpty();
    }

    // Muestra los productos con stock, ordenados por nombre (recorrido inorden del árbol)
    public void mostrarInventario() {
        List<Producto> disponibles = inventario.listarDisponibles();
        if (disponibles.isEmpty()) {
            System.out.println("\nNo hay productos disponibles en el inventario.");
            return;
        }
        System.out.println();
        System.out.printf("%-22s %-15s %12s %8s %-12s%n", "Producto", "Categoría", "Precio", "Stock", "Vence");
        System.out.println("-------------------------------------------------------------------------");
        for (Producto producto : disponibles) {
            String vencimiento = producto.getFechaVencimiento() == null
                    ? "No aplica" : producto.getFechaVencimiento().toString();
            System.out.printf("%-22s %-15s %12.2f %8d %-12s%n", producto.getNombre(),
                    producto.getCategoria(), producto.getPrecio(), producto.getCantidad(), vencimiento);
        }
    }

    // Operaciones de compra

    // Pasa un producto del inventario al carrito del cliente y descuenta el stock
    public int agregarAlCarrito(Cliente cliente, String nombreProducto, int cantidad) {
        if (cantidad <= 0) {
            return CANTIDAD_INVALIDA;
        }
        Producto enInventario = inventario.buscar(nombreProducto);
        if (enInventario == null) {
            return PRODUCTO_NO_EXISTE;
        }
        if (cantidad > enInventario.getCantidad()) {
            return STOCK_INSUFICIENTE;
        }
        if (!cliente.agregarAlCarrito(enInventario, cantidad)) {
            return CANTIDAD_INVALIDA;
        }
        inventario.ajustarCantidad(nombreProducto, -cantidad);
        return COMPRA_OK;
    }

    // Operaciones de la cola

    public void encolarCliente(Cliente cliente) {
        colaClientes.insertar(cliente);
    }

    public boolean hayClientesEnCola() {
        return !colaClientes.estaVacia();
    }

    public void mostrarCola() {
        colaClientes.mostrarCola();
    }

    // Atiende al cliente de mayor prioridad (el frente de la cola), siempre que su ubicación
    // esté conectada con la de la Tienda. Si lo está, imprime su factura y la ruta de entrega
    // más corta (Dijkstra). Si no, el cliente se queda en la cola y se explica cómo resolverlo.
    // Devuelve el cliente atendido, o null si no se pudo atender a nadie.
    public Cliente atenderSiguiente() {
        Cliente cliente = colaClientes.verFrente(); // se consulta SIN sacarlo de la cola
        if (cliente == null) {
            return null; // la cola está vacía; verFrente() ya mostró el aviso
        }

        // Verificación: debe existir algún camino entre la Tienda y la ubicación del cliente
        if (!mapa.estaConectado(ubicacion, cliente.getUbicacion())) {
            System.out.println("\nNo se puede atender a " + cliente.getNombre() + ": su ubicación ("
                    + cliente.getUbicacion() + ") no está conectada con la Tienda (" + ubicacion + ").");
            System.out.println("Agregue una conexión (arista) hacia esa ubicación desde el menú e intente de nuevo.");
            return null; // el cliente sigue en la cola, en la misma posición
        }

        Ruta ruta = mapa.caminoMasCorto(ubicacion, cliente.getUbicacion());
        if (ruta == null) {
            System.out.println("No se pudo calcular la ruta: la distancia total supera el rango permitido.");
            return null; // conserva al cliente si la suma de distancias no se puede representar
        }
        colaClientes.remover(); // ahora sí se saca de la cola
        imprimirFactura(cliente);
        imprimirRuta(ruta);
        return cliente;
    }

    // Imprime el camino más corto desde la Tienda hasta el cliente y su distancia total
    private void imprimirRuta(Ruta ruta) {
        System.out.println("RUTA DE ENTREGA (camino más corto - Dijkstra)");
        if (ruta.getCamino().size() == 1) {
            // Caso límite: el cliente está en la misma ubicación que la Tienda
            System.out.println("El cliente se encuentra en la misma ubicación que la Tienda. Distancia: 0.0 km");
        } else {
            System.out.println("Camino: " + String.join(" -> ", ruta.getCamino()));
            System.out.printf("Distancia total: %.1f km%n", ruta.getDistanciaTotal());
        }
        System.out.println("=====================================================================");
    }

    // Imprime la factura del carrito del cliente, con subtotal por producto y total acumulado
    private void imprimirFactura(Cliente cliente) {
        System.out.println();
        System.out.println("=====================================================================");
        System.out.printf("FACTURA - %s%n", nombre);
        System.out.printf("Cliente: %s (%s)%n", cliente.getNombre(), cliente.getTipo());
        System.out.println("=====================================================================");
        System.out.printf("%-22s %8s %16s %16s%n", "Producto", "Cantidad", "Precio unitario", "Subtotal");
        System.out.println("---------------------------------------------------------------------");

        double total = 0; // total acumulado de la compra
        for (Producto producto : cliente.getCarrito().obtenerProductos()) {
            double subtotal = producto.calcularCostoTotal();
            System.out.printf("%-22s %8d %16.2f %16.2f%n", producto.getNombre(), producto.getCantidad(),
                    producto.getPrecio(), subtotal);
            total += subtotal;
        }

        System.out.println("---------------------------------------------------------------------");
        System.out.printf("%-48s %16.2f%n", "TOTAL A PAGAR (colones):", total);
        System.out.println("=====================================================================");
    }
}
