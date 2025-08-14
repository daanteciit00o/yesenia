package mx.edu.utch.demo1;
import mx.edu.utch.demo1.InventarioAvanzado;
import mx.edu.utch.demo1.Producto;

/**
 * pruebas de rendimiento basicas
 */
class PruebasRendimiento {

    public static void pruebaRendimientoBasico() {
        System.out.println(">>> Prueba de Rendimiento: Operaciones Multiples");

        try {
            InventarioAvanzado inventario = new InventarioAvanzado();
            inventario.vaciarInventario();

            long tiempoInicio = System.currentTimeMillis();

            //ciiclo para agregar 50 productos
            for (int i = 1; i <= 50; i++) {
                Producto p = new Producto("Producto " + i, i, i * 10.0, i * 5.0);
                inventario.agregarProducto(p);
            }

            long tiempoFin = System.currentTimeMillis();
            long duracion = tiempoFin - tiempoInicio;

            System.out.println("Tiempo para agregar 50 productos: " + duracion + " ms");

            if (inventario.contarProductos() == 50) {
                System.out.println("Se agregaron todos los productos");
            } else {
                System.out.println("No se agregaron todos los productos");
            }

            if (duracion < 3000) {
                System.out.println("Rendimiento aceptable");
            } else {
                System.out.println("ADVERTENCIA: Rendimiento lento");
            }

            //limpiar proceso
            inventario.vaciarInventario();

        } catch (Exception e) {
            System.out.println("ERROR en prueba de rendimiento: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        pruebaRendimientoBasico();
    }
}