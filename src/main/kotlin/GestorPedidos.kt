import kotlinx.coroutines.delay
import kotlin.math.roundToInt

// -------------------- ENUMS --------------------
// Enum que define los tipos de clientes y su porcentaje de descuento.
// - REGULAR: 5%
// - VIP: 10%
// - PREMIUM: 15%
enum class TipoCliente(val descuento: Double) {
    REGULAR(0.05), VIP(0.10), PREMIUM(0.15)
}

// -------------------- DATA CLASSES --------------------
// Clase que representa el resumen del pago de un pedido.
// Incluye todos los cálculos: subtotal, descuentos, IVA y total.
data class ResumenPago(
    val items: List<Producto>,       // Lista de productos comprados
    val subtotal: Int,               // Suma de todos los precios de productos (sin descuentos ni IVA)
    val descuentoAplicado: Int,      // Descuento por tipo de cliente
    val descuentoPromocion: Int,     // Descuento por promoción "lleve 3 y pague 2"
    val iva: Int,                    // IVA calculado sobre la base imponible
    val total: Int,                  // Monto final a pagar
    val tipoCliente: TipoCliente     // Tipo de cliente que generó el descuento
)

// -------------------- FUNCIONES AUXILIARES --------------------

// Crea un catálogo inicial de productos disponibles en la tienda.
// Contiene ejemplos de comidas y bebidas.
fun catalogoInicial(): List<Producto> = listOf(
    Comida("Hamburguesa Clásica", 8990, 10, esPremium = false),
    Comida("Salmón Grillado", 15990, 15, esPremium = true),
    Bebida("Coca Cola", 1990, 1, TamanoBebida.MEDIANO),
    Bebida("Jugo Natural", 2990, 2, TamanoBebida.GRANDE)
)

// Permite seleccionar productos del catálogo a partir de un string con índices separados por comas.
// Ejemplo: "1,2" devolvería los productos en la posición 1 y 2 del catálogo.
fun seleccionarProductos(entrada: String, catalogo: List<Producto>): Result<List<Producto>> = runCatching {
    entrada.split(",")                  // Divide la entrada en una lista (ej: "1,2" → ["1","2"])
        .map { it.trim() }              // Elimina espacios en blanco
        .filter { it.isNotEmpty() }     // Filtra valores vacíos
        .map { it.toInt() }             // Convierte cada valor a Int
        .onEach { idx ->                // Verifica que cada índice esté dentro del rango válido
            require(idx in 1..catalogo.size) { "Índice fuera de rango: $idx" }
        }
        .map { idx -> catalogo[idx - 1] } // Obtiene el producto real desde el catálogo (ajuste -1 por índice base 1)
}

// Calcula el subtotal sumando el precio final de todos los productos.
fun calcularSubtotal(items: List<Producto>): Int =
    items.sumOf { it.precioFinal() }

// Aplica el descuento del cliente (REGULAR, VIP o PREMIUM) sobre el subtotal.
fun aplicarDescuento(subtotal: Int, tipo: TipoCliente): Int =
    (subtotal * tipo.descuento).roundToInt()

// Calcula el IVA (19% por defecto en Chile) sobre un monto base.
fun calcularIVA(monto: Int, tasa: Double = 0.19): Int =
    (monto * tasa).roundToInt()

// -------------------- FUNCIONES PRINCIPALES --------------------

// Genera el resumen final de pago aplicando:
// 1. Subtotal
// 2. Descuento por cliente
// 3. Promoción "lleve 3 y pague 2" en comidas
// 4. IVA
// 5. Total a pagar
fun generarResumenConPromocion(items: List<Producto>, tipo: TipoCliente): ResumenPago {
    val subtotal = calcularSubtotal(items)              // 1. Subtotal
    val descuentoCliente = aplicarDescuento(subtotal, tipo) // 2. Descuento por tipo de cliente

    // 3. Aplica promoción "lleve 3 y pague 2" solo a productos de la categoría "Comida"
    val descuentoPromocion = items
        .filter { it.categoria == "Comida"|| it.categoria == "Bebida"}          // Se queda solo con comidas
        .groupBy { it.nombre }                        // Agrupa por nombre de producto
        .map { (_, productos) ->
            val cantidadPromo = productos.size / 3    // Cada 3 iguales → 1 gratis
            cantidadPromo * productos.first().precioFinal()
        }.sum()

    val base = subtotal - descuentoCliente - descuentoPromocion // Base imponible antes del IVA
    val iva = calcularIVA(base)                                // 4. Calcula IVA sobre base
    val total = base + iva                                     // 5. Total a pagar

    // Devuelve el resumen con todos los valores calculados
    return ResumenPago(
        items = items,
        subtotal = subtotal,
        descuentoCliente,
        descuentoPromocion,
        iva =iva,
        total = total,
        tipo)
}

// Simula el procesamiento de un pedido en 3 etapas usando corrutinas.
// Cada etapa tarda aprox. 1 segundo y va notificando el estado.
suspend fun procesarPedido(onEstado: (EstadoPedido) -> Unit) {
    onEstado(EstadoPedido.Pendiente)        // Estado inicial
    delay(1000L)                             // Espera 1s
    onEstado(EstadoPedido.EnPreparacion)    // Estado: en preparación
    delay(2000L)                             // Espera casi 1s
    onEstado(EstadoPedido.ListoParaEntrega) // Estado final: listo
}

// Genera un reporte agrupando productos por categoría (ej: "Comida", "Bebida").
// Muestra el total en pesos CLP de cada categoría.
fun reportePorCategoria(items: List<Producto>): String =
    items.groupBy { it.categoria }                           // Agrupa por categoría
        .mapValues { (_, ps) -> ps.sumOf { it.precioFinal() } } // Suma precios de cada grupo
        .entries
        .joinToString(separator = "\n") { (cat, total) -> "- $cat: ${total.clp()}" }
