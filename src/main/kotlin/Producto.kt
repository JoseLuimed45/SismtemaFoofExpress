// Clase base Producto: define las propiedades comunes que tendrán todos los productos.
open class Producto(
    var nombre: String,              // Nombre del producto (ej: "Hamburguesa Clásica")
    open var precioBase: Int,        // Precio base en pesos CLP
    var categoria: String,           // Categoría del producto (ej: "Comida", "Bebida")
    var tiempoPreparacionMin: Int    // Tiempo estimado de preparación en minutos
)
{
    // Metodo que devuelve el precio final del producto.
    // En la clase base, simplemente retorna el precio base,
    // pero puede ser sobrescrito en clases hijas (Comida, Bebida, etc.)
    open fun precioFinal(): Int = precioBase

    // Sobrescribimos toString() para mostrar el producto de manera legible.
    // Ejemplo: "Hamburguesa Clásica (Comida): $8.990"
    override fun toString(): String {
        return "$nombre ($categoria): ${precioFinal().clp()}"
    }
}

// ------------------ EXTENSION FUNCTION ------------------
// Función de extensión para formatear Int en pesos chilenos (CLP) con separador de miles.
// Ejemplo: 8990 -> "$8.990"
fun Int.clp(): String {
    val nf = java.text.NumberFormat.getInstance(java.util.Locale("es", "CL"))
    return "$" + nf.format(this)
}
