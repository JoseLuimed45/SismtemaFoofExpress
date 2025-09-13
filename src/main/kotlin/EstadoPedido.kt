// Sealed class (clase sellada) que representa todos los posibles estados de un pedido.
// La ventaja de sealed es que el compilador sabe todos los estados posibles en tiempo de compilación,
// por lo que es ideal para usar en expresiones "when".
sealed class EstadoPedido {

    // Estado inicial del pedido: todavía no se ha comenzado a preparar.
    object Pendiente : EstadoPedido()

    // Estado cuando el pedido está en proceso de preparación.
    object EnPreparacion : EstadoPedido()

    // Estado cuando el pedido está terminado y listo para ser entregado al cliente.
    object ListoParaEntrega : EstadoPedido()

    // Estado especial que representa un error durante el proceso del pedido.
    // Ejemplo: "No hay stock" o "Error en el pago".
    data class Error(val mensaje: String) : EstadoPedido()
}
