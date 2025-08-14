package mx.edu.utch.demo1;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class InventarioAvanzado extends Inventario {

    public int contarProductos() {
        return getProductos().size();
    }

    public int contarProductosConStock() {
        int contador = 0;
        for (Producto p : getProductos()) {
            if (p.getCantidad() > 0) {
                contador++;
            }
        }
        return contador;
    }

    public void editarProducto(String nombreProducto) {
        Producto producto = buscarProducto(nombreProducto);
        if (producto == null) {
            System.out.println("Producto no encontrado. Intenta de nuevo");
            return;
        }

        Scanner sc = new Scanner(System.in);
        System.out.println("Editando producto: " + producto.getNombre());

        System.out.print("Nuevo nombre (" + producto.getNombre() + "): ");
        String nuevoNombre = sc.nextLine();
        if (!nuevoNombre.trim().isEmpty()) {
            producto.setNombre(nuevoNombre);
        }

        System.out.print("Nueva cantidad (" + producto.getCantidad() + "): ");
        String entradaCantidad = sc.nextLine();
        if (!entradaCantidad.trim().isEmpty()) {
            producto.setCantidad(Integer.parseInt(entradaCantidad));
        }

        System.out.print("Nuevo precio de venta (" + producto.getPrecioVenta() + "): ");
        String entradaPrecio = sc.nextLine();
        if (!entradaPrecio.trim().isEmpty()) {
            producto.setPrecioVenta(Double.parseDouble(entradaPrecio));
        }

        System.out.print("Nuevo costo proveedor (" + producto.getCostoProveedor() + "): ");
        String entradaCosto = sc.nextLine();
        if (!entradaCosto.trim().isEmpty()) {
            producto.setCostoProveedor(Double.parseDouble(entradaCosto));
        }

        System.out.print("Nueva categoría (" + producto.getCategoria() + "): ");
        String nuevaCategoria = sc.nextLine();
        if (!nuevaCategoria.trim().isEmpty()) {
            producto.setCategoria(nuevaCategoria);
        }

        System.out.print("Nueva fecha de caducidad (" + producto.getFechaCaducidad() + "): ");
        String nuevaCaducidad = sc.nextLine();
        if (!nuevaCaducidad.trim().isEmpty()) {
            producto.setFechaCaducidad(nuevaCaducidad);
        }

        //actualizar en la base de datos
        String sqlActualizar = "UPDATE productos SET nombre = ?, cantidad = ?, precioVenta = ?, costoProveedor = ?, categoria = ?, fechaCaducidad = ? WHERE nombre = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlActualizar)) {

            ps.setString(1, producto.getNombre());
            ps.setInt(2, producto.getCantidad());
            ps.setDouble(3, producto.getPrecioVenta());
            ps.setDouble(4, producto.getCostoProveedor());
            ps.setString(5, producto.getCategoria());
            ps.setString(6, producto.getFechaCaducidad());
            ps.setString(7, nombreProducto);

            int filas = ps.executeUpdate();
            if (filas > 0) {
                System.out.println("Producto actualizado correctamente en la base de datos.");
            } else {
                System.out.println("No se pudo actualizar el producto en la base de datos.");
            }

        } catch (SQLException e) {
            System.out.println("Error al actualizar producto. Intenta de nuevo: " + e.getMessage());
        }
    }


    public void vaciarInventario() {
        String sqlVaciar = "DELETE FROM productos";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlVaciar)) {
            ps.executeUpdate();
            System.out.println("Inventario vaciado.");
        } catch (SQLException e) {
            System.out.println("Error al vaciar inventario Intenta de nuevo: " + e.getMessage());
        }
    }

    @Override
    public void mostrarInventario() {
        System.out.println("=== Inventario Avanzado ===");
        if (getProductos().isEmpty()) {
            System.out.println("Inventario vacío.");
        } else {
            for (Producto p : getProductos()) {
                System.out.println(p.toStringGerente());
            }
        }
        System.out.println("Total productos: " + contarProductos());
        System.out.println("Productos con stock: " + contarProductosConStock());
    }
}
