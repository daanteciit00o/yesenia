package mx.edu.utch.demo1;

public class Producto {
    private String nombre;
    private int cantidad;
    private double precioVenta;
    private double costoProveedor; //solo visible para gerente
    private String categoria;
    private String fechaCaducidad;

    public Producto(String nombre, int cantidad, double precioVenta, double costoProveedor) {
        setNombre(nombre);
        setCantidad(cantidad);
        setPrecioVenta(precioVenta);
        setCostoProveedor(costoProveedor);
        this.categoria = "General";
        this.fechaCaducidad = "N/A";
    }

    public Producto(String nombre, int cantidad, double precioVenta) {
        this(nombre, cantidad, precioVenta, 0.0);
    }

    //getters y setters con validaciones basicas
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if(nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío");
        }
        this.nombre = nombre.trim();
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if(cantidad < 0) {
            System.out.println("Cantidad negativa no permitida, se asigna 0.");
            this.cantidad = 0;
        } else {
            this.cantidad = cantidad;
        }
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(double precioVenta) {
        if(precioVenta < 0) {
            System.out.println("Precio de venta negativo no permitido, se asigna 0.0.");
            this.precioVenta = 0.0;
        } else {
            this.precioVenta = precioVenta;
        }
    }

    public double getCostoProveedor() {
        return costoProveedor;
    }

    public void setCostoProveedor(double costoProveedor) {
        if(costoProveedor < 0) {
            System.out.println("Costo proveedor negativo no permitido, se asigna 0.0.");
            this.costoProveedor = 0.0;
        } else {
            this.costoProveedor = costoProveedor;
        }
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getFechaCaducidad() {
        return fechaCaducidad;
    }

    public void setFechaCaducidad(String fechaCaducidad) {
        this.fechaCaducidad = (fechaCaducidad == null) ? "" : fechaCaducidad.trim();
    }


    @Override
    public String toString() {
        return "Producto: " + nombre +
                " | Cantidad: " + cantidad +
                " | Precio Venta: $" + precioVenta +
                " | Categoría: " + categoria +
                " | Caducidad: " + fechaCaducidad;
    }

    public String toStringGerente() {
        return "Producto: " + nombre +
                " | Cantidad: " + cantidad +
                " | Precio Venta: $" + precioVenta +
                " | Costo Proveedor: $" + costoProveedor +
                " | Categoría: " + categoria +
                " | Caducidad: " + fechaCaducidad;
    }
}
