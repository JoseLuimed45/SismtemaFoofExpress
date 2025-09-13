import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.math.roundToInt

fun main() = runBlocking {
    println("===  SISTEMA FOODEXPRESS  ===")

    // 1️⃣ Cargar catálogo inicial
    val catalogo = catalogoInicial()

    // 2️⃣ Mostrar catálogo con índice y precio final
    println("Catálogo disponible:")
    catalogo.forEachIndexed { i, p ->
        println("${i + 1}. ${p.nombre} - ${p.precioFinal().clp()}")
    }

    // 3️⃣ Selección de productos (múltiples entradas separadas por coma)
    print("\nSeleccione productos (números separados por coma): ")
    val entrada = readlnOrNull().orEmpty()
    val seleccion = seleccionarProductos(entrada, catalogo).getOrElse { e ->
        println("Error al seleccionar productos: ${e.message}")
        return@runBlocking
    }.toMutableList() // Mutable para agregar bebidas

    // 4️⃣ Selección de tipo de cliente
    print("Cliente tipo (1-Regular, 2-VIP, 3-Premium): ")
    val tipo = when (readlnOrNull().orEmpty().trim()) {
        "1" -> TipoCliente.REGULAR      // Regular = 5% de descuento
        "2" -> TipoCliente.VIP          // VIP = 10% de descuento
        "3" -> TipoCliente.PREMIUM      // Premium = 15% de descuento
        else -> {
            println("Opción inválida, será Regular por defecto.")
            TipoCliente.REGULAR
        }
    }

    // 5️⃣ Selección de tamaño de bebida
    println("Seleccione tamaño de bebida (1-Pequeño, 2-Mediano, 3-Grande): ")
    val tamano = when (readlnOrNull().orEmpty().trim()) {
        "1" -> TamanoBebida.PEQUENO    // Pequeño: factor 1.0
        "2" -> TamanoBebida.MEDIANO    // Mediano: factor 1.5
        "3" -> TamanoBebida.GRANDE     // Grande: factor 2.0
        else -> {
            println("Opción inválida, será Pequeño por defecto.")
            TamanoBebida.PEQUENO
        }
    }

    // 6️⃣ Crear la bebida seleccionada y agregarla a la lista de productos
    val bebida = Bebida("Coca Cola", 1990, 1, tamano)
    seleccion.add(bebida)

    // 7️⃣ Simulación de procesamiento del pedido (corrutina)
    println("\nProcesando pedido...")
    procesarPedido { estado ->
        // Cada estado se muestra usando el nombre de la clase
        when (estado) {
            is EstadoPedido.Pendiente -> println("Estado: Pendiente") // Pedido recibido
            is EstadoPedido.EnPreparacion -> println("Estado: En Preparación") // Pedido en cocina
            is EstadoPedido.ListoParaEntrega -> println("Estado: Listo para entrega") // Pedido listo
            is EstadoPedido.Error -> println("Estado: ERROR -> ${estado.mensaje}") // Error en pedido
        }
    }

    // 8️⃣ Generar resumen final aplicando descuentos y promoción
    val resumen = generarResumenConPromocion(seleccion, tipo)

    // 9️⃣ Mostrar resumen del pedido
    println("\n===  RESUMEN DEL PEDIDO  ===")
    resumen.items.forEach { p ->
        println("- ${p.nombre}: ${p.precioFinal().clp()}")
    }
    println("Subtotal: ${resumen.subtotal.clp()}")

    // Etiqueta descriptiva del tipo de cliente
    val etiqueta = when (tipo) {
        TipoCliente.REGULAR -> "Regular (5%)"
        TipoCliente.VIP -> "VIP (10%)"
        TipoCliente.PREMIUM -> "Premium (15%)"
    }

    println("Descuento $etiqueta: -${resumen.descuentoAplicado.clp()}")
    println("Descuento promoción: -${resumen.descuentoPromocion.clp()}")
    println("IVA (19%): ${resumen.iva.clp()}")
    println("TOTAL: ${resumen.total.clp()}")

    // 10️⃣ Reporte por categoría
    println("\nReporte por categoría:")
    println(reportePorCategoria(resumen.items))

    // 11️⃣ Estado final del pedido
    println("\nEstado final: Listo")
}
