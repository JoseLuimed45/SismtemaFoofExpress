import kotlin.math.roundToInt

// Clase Comida: hereda de Producto
class Comida(
    nombre: String,             // Nombre de la comida (ej: "Salmón Grillado")
    precioBase: Int,            // Precio base en CLP
    tiempoPreparacionMin: Int,  // Tiempo de preparación en minutos
    var esPremium: Boolean      // Si es Premium (ej: ingredientes especiales, gourmet)
) : Producto(                   // Llamada al constructor de la clase padre (Producto)
    nombre = nombre,
    categoria = "Comida",       // Todas las instancias de Comida pertenecen a la categoría "Comida"
    precioBase = precioBase,
    tiempoPreparacionMin = tiempoPreparacionMin
) {
    // Sobrescribimos el metodo precioFinal() para aplicar lógica especial.
    override fun precioFinal(): Int {
        return if (esPremium) {
            // Si es Premium, se aplica un recargo del 15%
            (precioBase * 1.15).roundToInt()
        } else {
            // Si no es Premium, se cobra el precio base
            precioBase
        }
    }
}
