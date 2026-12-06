# GestionInventarios - Grupo 4

Proyecto final de SOFT-10 Estructuras de Datos, C3-2026, Universidad CENFOTEC.
Aplicación de consola en Java para gestionar inventario, pedidos en una cola de prioridad
y rutas óptimas de entrega mediante un grafo ponderado no dirigido y Dijkstra.

## Compilar y ejecutar

Se requiere un **JDK 8 o superior** (incluye `javac` y `java`). Desde la carpeta del proyecto:

```powershell
New-Item -ItemType Directory -Force build | Out-Null
javac -encoding UTF-8 -d build src/*.java
java -cp build Main
```

En IntelliJ IDEA también se puede abrir el proyecto, seleccionar un JDK y ejecutar
`src/Main.java`. Si la consola muestra caracteres incorrectos, configurar su codificación
en UTF-8. No se necesitan bibliotecas externas ni una base de datos.

## Menú

| Opción | Operación |
| --- | --- |
| 1 | Agregar producto al inventario o sumar stock si ya existe |
| 2 | Ingresar cliente: nombre, prioridad, ubicación y productos del carrito |
| 3 | Atender al siguiente cliente conectado: factura, camino mínimo y distancia total |
| 4 | Ver inventario disponible, ordenado por nombre |
| 5 | Ver cola de clientes, con sus ubicaciones y orden de atención |
| 6 | Insertar una ubicación nueva (vértice) en el mapa |
| 7 | Insertar una conexión (arista) con distancia en km, en ambas direcciones |
| 8 | Ver mapa precargado, conexiones y lista de adyacencia |
| 0 | Salir |

La prioridad es 1 = básico, 2 = afiliado y 3 = premium. Los clientes con mayor prioridad
se atienden primero; a igual prioridad se conserva el orden de llegada.
Al agregar productos al carrito se descuenta el stock. El cliente necesita un carrito
con productos para ingresar desde el menú.

La ubicación del cliente se agrega automáticamente al mapa **al insertarlo en la cola**.
Puede usar una ubicación existente o una nueva. Los nombres de ubicaciones se comparan
sin distinguir mayúsculas y se eliminan los espacios al inicio y al final. Una ubicación
nueva queda sin conexiones hasta que se agregue una arista desde la opción 7.

Si el cliente del frente no tiene camino hasta la tienda, no se factura ni se retira
de la cola: conserva su carrito y su posición. Después de conectarlo desde el menú,
se puede volver a elegir la opción 3. Si está en `Tienda`, se atiende con distancia 0 km.

Las distancias son estáticas, finitas y mayores que cero. Se rechazan conexiones
duplicadas, ubicaciones inexistentes y conexiones de una ubicación consigo misma.
Se admiten punto o coma decimal. Los nombres de productos distinguen mayúsculas.
Las fechas usan `AAAA-MM-DD`; Enter indica que el producto no vence.
Los datos permanecen en memoria y se pierden al salir.

## Mapa inicial

La tienda está en el vértice `Tienda`. Al arrancar hay 8 ubicaciones y 11 conexiones.

| Origen | Destino | Distancia (km) |
| --- | --- | ---: |
| Tienda | San Pedro | 3.0 |
| Tienda | Zapote | 4.0 |
| San Pedro | Sabanilla | 2.5 |
| San Pedro | Curridabat | 3.5 |
| San Pedro | Guadalupe | 3.0 |
| Zapote | Curridabat | 2.0 |
| Sabanilla | Guadalupe | 4.0 |
| Sabanilla | Moravia | 5.0 |
| Guadalupe | Moravia | 3.5 |
| Curridabat | Tres Rios | 6.0 |
| Sabanilla | Tres Rios | 7.5 |

Cada conexión es bidireccional con el mismo peso. Las distancias son datos de ejemplo.
De `Tienda` a `Curridabat`, Dijkstra selecciona `Tienda -> Zapote -> Curridabat`,
con 6.0 km, frente a los 6.5 km del camino por San Pedro.

## Estructuras e integración

| Clase | Responsabilidad |
| --- | --- |
| `Producto` | Datos del producto, imágenes y cálculo de costo |
| `ListaProductos` | Lista enlazada que almacena el carrito |
| `ArbolProductos` | Inventario en un árbol binario de búsqueda por nombre |
| `Cliente` | Nombre, prioridad, ubicación y carrito |
| `ColaClientes` | Cola enlazada de prioridad; comparte el mapa y registra ubicaciones al insertar |
| `Vertice`, `Arista` | Ubicación y conexiones ponderadas en listas de adyacencia |
| `Grafo` | Inserción, validación, mapa inicial, conectividad BFS y Dijkstra |
| `Ruta` | Secuencia de ubicaciones y distancia total del camino mínimo |
| `Tienda` | Integra inventario, cola y mapa; verifica conectividad antes de facturar |
| `Main` | Entrada del programa, menú y validación de datos |

`caminoMasCorto(origen, destino)` devuelve una `Ruta`, o `null` si no existe alguna
ubicación o no se encuentra un camino representable. Dijkstra utiliza arreglos de
distancias, predecesores y visitados; elige el vértice pendiente con menor distancia,
relaja sus aristas y reconstruye el camino siguiendo los predecesores.

## Pruebas

```powershell
javac -encoding UTF-8 -d build src/*.java tests/*.java
java -cp build PruebaIntegracion
java -cp build PruebaClientes
```

La suite de integración realiza 43 comprobaciones de mapa inicial, rutas, cola,
registro automático de ubicaciones, validaciones y flujos del menú. Termina con
`OK: 43 comprobaciones de integración.`; un incumplimiento genera `AssertionError`.
`PruebaClientes` conserva la prueba independiente del segundo avance.

Para reproducir los tres casos principales manualmente, agregar primero un producto
desde la opción 1 (por ejemplo Arroz, precio 1000, categoría Granos, sin vencimiento,
cantidad 10). En cada caso ingresar un cliente desde la opción 2, elegir su prioridad,
agregar Arroz al carrito y presionar Enter al terminar:

1. **Misma ubicación:** usar `Tienda`; la opción 3 imprime factura y distancia 0.0 km.
2. **Cliente desconectado:** usar `Casa nueva`; la opción 3 bloquea la atención y
   la opción 5 sigue mostrando al cliente. Con la opción 7 conectar `Tienda` con
   `Casa nueva`, distancia 2.5. Al repetir la opción 3 se factura una sola vez y
   se imprime la ruta de 2.5 km.
3. **Varios caminos:** usar `Curridabat`; la opción 3 imprime el camino por Zapote
   y distancia 6.0 km.

## Entrega

El archivo `Entrega_Final_Inventarios.txt` contiene el enlace a la versión final
del proyecto. Es el archivo de texto que el representante del grupo debe subir al
buzón correspondiente de Moodle.
