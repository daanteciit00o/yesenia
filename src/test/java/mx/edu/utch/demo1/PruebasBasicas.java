package mx.edu.utch.demo1;


public class PruebasBasicas {

    public static void main(String[] args) {
        System.out.println("=== INICIANDO PRUEBAS BASICAS ===\n");

        PruebasBasicas pruebas = new PruebasBasicas();

        //apartado para ejecutar todas las pruebas
        pruebas.pruebaCrearProducto();
        pruebas.pruebaValidacionProducto();
        pruebas.pruebaAgregarProducto();
        pruebas.pruebaEliminarProducto();
        pruebas.pruebaActualizarProducto();
        pruebas.pruebaInventarioAvanzado();

        System.out.println("\n=== PRUEBAS COMPLETADAS ===");
    }

    public void pruebaCrearProducto() {
        System.out.println(">>> Prueba: Crear Producto");

        try {
            //caso exitoso
            Producto producto = new Producto("Laptop Dell", 5, 15000.0, 12000.0);
            producto.setCategoria("Electronicos");
            producto.setFechaCaducidad("2025-12-31");

            //para verificaciones
            if (producto.getNombre().equals("Laptop Dell") &&
                    producto.getCantidad() == 5 &&
                    producto.getPrecioVenta() == 15000.0) {
                System.out.println("Producto creado correctamente");
            } else {
                System.out.println("Datos del producto incorrectos");
            }

            //caso de error para nombre vacio
            try {
                Producto productoMalo = new Producto("", 5, 100.0, 50.0);
                System.out.println("Deberia rechazar nombre vacio");
            } catch (IllegalArgumentException e) {
                System.out.println("Rechaza nombre vacio correctamente");
            }

        } catch (Exception e) {
            System.out.println("ERROR en prueba: " + e.getMessage());
        }
        System.out.println();
    }

    public void pruebaValidacionProducto() {
        System.out.println(">>> Prueba: Validaciones de Producto");

        try {
            //probar valores negativos
            Producto producto = new Producto("Test", -5, -100.0, -50.0);

            if (producto.getCantidad() == 0 &&
                    producto.getPrecioVenta() == 0.0 &&
                    producto.getCostoProveedor() == 0.0) {
                System.out.println("Convierte valores negativos a 0");
            } else {
                System.out.println("No maneja valores negativos correctamente");
            }

        } catch (Exception e) {
            System.out.println("ERROR en prueba: " + e.getMessage());
        }
        System.out.println();
    }

    public void pruebaAgregarProducto() {
        System.out.println(">>> Prueba: Agregar Producto al Inventario");

        try {
            Inventario inventario = new Inventario();
            Producto producto = new Producto("Producto Test", 10, 25.99, 15.50);

            //limpiar si existe el producto
            inventario.eliminarProducto("Producto Test");

            //agregar si existe el producto
            inventario.agregarProducto(producto);

            //verificar que se agrego el prodcuto
            Producto encontrado = inventario.buscarProducto("Producto Test");
            if (encontrado != null && encontrado.getNombre().equals("Producto Test")) {
                System.out.println("Producto agregado y encontrado");
            } else {
                System.out.println("Producto no se agrego correctamente");
            }

            //probar si se puede agregar un duplicado
            System.out.print("Intentando agregar duplicado: ");
            inventario.agregarProducto(producto); //deberia mostrar error

            //limpiar ese error
            inventario.eliminarProducto("Producto Test");

        } catch (Exception e) {
            System.out.println(" ERROR en prueba: " + e.getMessage());
        }
        System.out.println();
    }

    public void pruebaEliminarProducto() {
        System.out.println(">>> Prueba: Eliminar Producto");

        try {
            Inventario inventario = new Inventario();
            Producto producto = new Producto("Producto Eliminar", 5, 10.0, 5.0);

            //agregar primero el producto
            inventario.eliminarProducto("Producto Eliminar"); // Limpiar si existe
            inventario.agregarProducto(producto);

            //verificar que existe ese producto
            if (inventario.buscarProducto("Producto Eliminar") != null) {
                System.out.println("Producto agregado para prueba de eliminacion");

                //eliminar el producto
                boolean eliminado = inventario.eliminarProducto("Producto Eliminar");
                if (eliminado) {
                    System.out.println("Producto eliminado correctamente");

                    //verificar que ya no existe
                    if (inventario.buscarProducto("Producto Eliminar") == null) {
                        System.out.println("Producto ya no existe en la base");
                    } else {
                        System.out.println("Producto aun existe despues de eliminar");
                    }
                } else {
                    System.out.println("No se pudo eliminar el producto");
                }
            } else {
                System.out.println("No se pudo agregar producto para la prueba");
            }

        } catch (Exception e) {
            System.out.println("ERROR en prueba: " + e.getMessage());
        }
        System.out.println();
    }

    public void pruebaActualizarProducto() {
        System.out.println(">>> Prueba: Actualizar Producto");

        try {
            Inventario inventario = new Inventario();
            Producto producto = new Producto("Producto Actualizar", 5, 10.0, 5.0);

            //limpiar y agregar el producto
            inventario.eliminarProducto("Producto Actualizar");
            inventario.agregarProducto(producto);

            //modificar el producto
            producto.setCantidad(15);
            producto.setPrecioVenta(20.0);

            //actualizar el producto
            inventario.actualizarProducto(producto);

            //verificar cambios
            Producto actualizado = inventario.buscarProducto("Producto Actualizar");
            if (actualizado != null &&
                    actualizado.getCantidad() == 15 &&
                    actualizado.getPrecioVenta() == 20.0) {
                System.out.println("Producto actualizado correctamente");
            } else {
                System.out.println("Producto no se actualizo correctamente");
            }

            //limpiar eso
            inventario.eliminarProducto("Producto Actualizar");

        } catch (Exception e) {
            System.out.println("ERROR en prueba: " + e.getMessage());
        }
        System.out.println();
    }

    public void pruebaInventarioAvanzado() {
        System.out.println(">>> Prueba: Inventario Avanzado");

        try {
            InventarioAvanzado inventarioAdv = new InventarioAvanzado();

            //limpiar inventario
            inventarioAdv.vaciarInventario();

            //agregar algunos productos para pruebas
            inventarioAdv.agregarProducto(new Producto("Producto 1", 10, 100.0, 50.0));
            inventarioAdv.agregarProducto(new Producto("Producto 2", 0, 200.0, 100.0)); // Sin stock
            inventarioAdv.agregarProducto(new Producto("Producto 3", 5, 150.0, 75.0));

            //probar contadores
            int totalProductos = inventarioAdv.contarProductos();
            int conStock = inventarioAdv.contarProductosConStock();

            if (totalProductos == 3) {
                System.out.println("Cuenta total de productos correcta (" + totalProductos + ")");
            } else {
                System.out.println("Cuenta total incorrecta. Esperado: 3, Obtenido: " + totalProductos);
            }

            if (conStock == 2) {
                System.out.println("Cuenta productos con stock correcta (" + conStock + ")");
            } else {
                System.out.println("Cuenta con stock incorrecta. Esperado: 2, Obtenido: " + conStock);
            }

            //probar vaciar el inventario
            inventarioAdv.vaciarInventario();
            if (inventarioAdv.contarProductos() == 0) {
                System.out.println("Inventario vaciado correctamente");
            } else {
                System.out.println("Inventario no se vacio completamente");
            }

        } catch (Exception e) {
            System.out.println("ERROR en prueba: " + e.getMessage());
        }
        System.out.println();
    }
}
