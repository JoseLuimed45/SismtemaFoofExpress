import kotlin.math.roundToInt

// ------------------ ENUM ------------------
// Enum que define los tamaños posibles de una bebida y su factor de multiplicación en el precio.
// - PEQUEÑO: precio base normal
// - MEDIANO: 1.5 veces el precio base
// - GRANDE: 2 veces el precio base
enum class TamanoBebida(val factor: Double) {
    PEQUENO(1.0),
    MEDIANO(1.5),
    GRANDE(2.0)
}

// ------------------ SUBCLASE ------------------
// Clase Bebida: hereda de Producto
class Bebida(
    marca: String,               // Nombre de la bebida (ej: "Coca Cola")
    precioBase: Int,             // Precio base en CLP (ej: 1.990)
    tiempoPreparacionMin: Int,   // Tiempo de preparación (ej: 1 min)
    var tamano: TamanoBebida     // Tamaño elegido (PEQUEÑO, MEDIANO, GRANDE)
) : Producto(                    // Llamada al constructor de la clase base (Producto)
    nombre = marca,
    precioBase = precioBase,
    categoria = "Bebida",        // Todas las instancias de esta clase pertenecen a "Bebida"
    tiempoPreparacionMin = tiempoPreparacionMin
)
// Sobrescribe precioFinal() para calcular el precio según e
