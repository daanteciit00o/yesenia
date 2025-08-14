package mx.edu.utch.demo1;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Inventario {

    public Inventario() {
        crearTablaSiNoExiste();
    }

    private void crearTablaSiNoExiste() {
        String sqlCrear = """
            CREATE TABLE IF NOT EXISTS productos (
                nombre TEXT PRIMARY KEY,
                cantidad INTEGER,
                precioVenta REAL,
                costoProveedor REAL,
                categoria TEXT,
                fechaCaducidad TEXT
            );
            """;

        try (Connection conn = ConexionDB.getConnection();
             Statement stmt = conn.createStatement()) {

            if (conn == null) {
                System.out.println("ERROR: No se pudo conectar a la base de datos");
                return;
            }

            stmt.execute(sqlCrear);
            System.out.println("Tabla verificada correctamente");

        } catch (SQLException e) {
            System.out.println("ERROR al crear tabla: " + e.getMessage());
        }
    }

    public void agregarProducto(Producto p) {
        //validaciones basicas
        if (p == null) {
            System.out.println("ERROR: El producto no puede ser null");
            return;
        }

        if (p.getNombre() == null || p.getNombre().trim().isEmpty()) {
            System.out.println("ERROR: El producto debe tener un nombre");
            return;
        }

        //verificar si ya existe el producto
        if (buscarProducto(p.getNombre()) != null) {
            System.out.println("ERROR: Ya existe un producto con el nombre: " + p.getNombre());
            return;
        }

        String sqlInsert = "INSERT INTO productos(nombre, cantidad, precioVenta, costoProveedor, categoria, fechaCaducidad) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlInsert)) {

            if (conn == null) {
                System.out.println("ERROR: No se pudo conectar a la base de datos");
                return;
            }

            ps.setString(1, p.getNombre());
            ps.setInt(2, p.getCantidad());
            ps.setDouble(3, p.getPrecioVenta());
            ps.setDouble(4, p.getCostoProveedor());
            ps.setString(5, p.getCategoria());
            ps.setString(6, p.getFechaCaducidad());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("Producto agregado exitosamente: " + p.getNombre());
            } else {
                System.out.println("ERROR: No se pudo agregar el producto");
            }

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) {
                System.out.println("ERROR: Ya existe un producto con ese nombre");
            } else {
                System.out.println("ERROR al agregar producto: " + e.getMessage());
            }
        }
    }

    public List<Producto> getProductos() {
        List<Producto> productos = new ArrayList<>();
        String sqlSelect = "SELECT * FROM productos";

        try (Connection conn = ConexionDB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlSelect)) {

            if (conn == null) {
                System.out.println("ERROR: No se pudo conectar a la base de datos");
                return productos;
            }

            while (rs.next()) {
                try {
                    Producto p = new Producto(
                            rs.getString("nombre"),
                            rs.getInt("cantidad"),
                            rs.getDouble("precioVenta"),
                            rs.getDouble("costoProveedor")
                    );
                    p.setCategoria(rs.getString("categoria"));
                    p.setFechaCaducidad(rs.getString("fechaCaducidad"));
                    productos.add(p);
                } catch (Exception e) {
                    System.out.println("ADVERTENCIA: Error al cargar producto, se omite");
                }
            }

        } catch (SQLException e) {
            System.out.println("ERROR al obtener productos: " + e.getMessage());
        }

        return productos;
    }

    public Producto buscarProducto(String nombre) {
        //validación basica para buscar producto
        if (nombre == null || nombre.trim().isEmpty()) {
            System.out.println("ERROR: El nombre no puede estar vacio");
            return null;
        }

        String sqlBuscar = "SELECT * FROM productos WHERE nombre = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlBuscar)) {

            if (conn == null) {
                System.out.println("ERROR: No se pudo conectar a la base de datos");
                return null;
            }

            ps.setString(1, nombre.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Producto p = new Producto(
                            rs.getString("nombre"),
                            rs.getInt("cantidad"),
                            rs.getDouble("precioVenta"),
                            rs.getDouble("costoProveedor")
                    );
                    p.setCategoria(rs.getString("categoria"));
                    p.setFechaCaducidad(rs.getString("fechaCaducidad"));
                    return p;
                }
            }
        } catch (SQLException e) {
            System.out.println("ERROR al buscar producto: " + e.getMessage());
        }
        return null;
    }

    public boolean eliminarProducto(String nombre) {
        //validacion basica para eliminar
        if (nombre == null || nombre.trim().isEmpty()) {
            System.out.println("ERROR: El nombre no puede estar vacio");
            return false;
        }

        String sqlDelete = "DELETE FROM productos WHERE nombre = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlDelete)) {

            if (conn == null) {
                System.out.println("ERROR: No se pudo conectar a la base de datos");
                return false;
            }

            ps.setString(1, nombre.trim());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                System.out.println("Producto eliminado: " + nombre);
                return true;
            } else {
                System.out.println("Producto no encontrado: " + nombre);
                return false;
            }
        } catch (SQLException e) {
            System.out.println("ERROR al eliminar producto: " + e.getMessage());
            return false;
        }
    }

    public void actualizarProducto(Producto p) {
        //validaciones basicas
        if (p == null) {
            System.out.println("ERROR: El producto no puede ser null");
            return;
        }

        if (p.getNombre() == null || p.getNombre().trim().isEmpty()) {
            System.out.println("ERROR: El producto debe tener un nombre");
            return;
        }

        String sqlUpdate = """
            UPDATE productos SET
                cantidad = ?,
                precioVenta = ?,
                costoProveedor = ?,
                categoria = ?,
                fechaCaducidad = ?
            WHERE nombre = ?;
            """;

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {

            if (conn == null) {
                System.out.println("ERROR: No se pudo conectar a la base de datos");
                return;
            }

            ps.setInt(1, p.getCantidad());
            ps.setDouble(2, p.getPrecioVenta());
            ps.setDouble(3, p.getCostoProveedor());
            ps.setString(4, p.getCategoria());
            ps.setString(5, p.getFechaCaducidad());
            ps.setString(6, p.getNombre());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                System.out.println("Producto actualizado: " + p.getNombre());
            } else {
                System.out.println("ERROR: No se encontró el producto para actualizar: " + p.getNombre());
            }
        } catch (SQLException e) {
            System.out.println("ERROR al actualizar producto: " + e.getMessage());
        }
    }

    public List<Producto> ordenarPorCategoria() {
        return ordenarPor("categoria COLLATE NOCASE");
    }

    public List<Producto> ordenarPorCantidad() {
        return ordenarPor("cantidad");
    }

    private List<Producto> ordenarPor(String campo) {
        List<Producto> lista = new ArrayList<>();
        String sqlOrder = "SELECT * FROM productos ORDER BY " + campo;

        try (Connection conn = ConexionDB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlOrder)) {

            if (conn == null) {
                System.out.println("ERROR: No se pudo conectar a la base de datos");
                return lista;
            }

            while (rs.next()) {
                try {
                    Producto p = new Producto(
                            rs.getString("nombre"),
                            rs.getInt("cantidad"),
                            rs.getDouble("precioVenta"),
                            rs.getDouble("costoProveedor")
                    );
                    p.setCategoria(rs.getString("categoria"));
                    p.setFechaCaducidad(rs.getString("fechaCaducidad"));
                    lista.add(p);
                } catch (Exception e) {
                    System.out.println("ADVERTENCIA: Error al procesar producto en ordenamiento");
                }
            }
        } catch (SQLException e) {
            System.out.println("ERROR al ordenar productos: " + e.getMessage());
        }
        return lista;
    }

    public void mostrarInventario() {
        List<Producto> productos = getProductos();
        if (productos.isEmpty()) {
            System.out.println("Inventario vacio.");
        } else {
            System.out.println("=== Inventario ===");
            for (Producto p : productos) {
                System.out.println(p.toString());
            }
        }
    }
}