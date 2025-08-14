package mx.edu.utch.demo1;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.Optional;

public class Main extends Application {

    private Stage primaryStage;
    private Login loginSystem;
    private Inventario inventario;
    private InventarioAvanzado inventarioAvanzado;
    private boolean esGerente = false;

    //componentes del ui
    private TableView<Producto> tablaProductos;
    private Label lblUsuario;
    private Label lblEstadisticas;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.loginSystem = new Login();

        primaryStage.setTitle("Sistema de Inventario - almacenFXp");
        mostrarPantallaLogin();
        primaryStage.show();
    }

    private void mostrarPantallaLogin() {
        VBox loginBox = new VBox(15);
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setPadding(new Insets(30));
        loginBox.setStyle("-fx-background-color: #2c3e50;");

        Label titulo = new Label(" Sistema de Inventario");
        titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label subtitulo = new Label("almacenFXp - Inicio de Sesion");
        subtitulo.setStyle("-fx-font-size: 14px; -fx-text-fill: #bdc3c7;");

        TextField txtUsuario = new TextField();
        txtUsuario.setPromptText("Usuario (Trabajador/Gerente)");
        txtUsuario.setMaxWidth(300);
        txtUsuario.setStyle("-fx-font-size: 14px;");

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Contraseña");
        txtPassword.setMaxWidth(300);
        txtPassword.setStyle("-fx-font-size: 14px;");

        Button btnLogin = new Button("Iniciar Sesion");
        btnLogin.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 20;");
        btnLogin.setMaxWidth(300);

        btnLogin.setOnAction(e -> {
            String usuario = txtUsuario.getText().trim();
            String password = txtPassword.getText();

            if (autenticarUsuario(usuario, password)) {
                inicializarInventario();
                mostrarMenuPrincipal();
            } else {
                mostrarAlerta("Error en el Login", "Usuario o contraseña son incorrectos. Intente de Nuevo", Alert.AlertType.ERROR);
                txtPassword.clear();
            }
        });
        //enter para logear
        txtPassword.setOnAction(e -> btnLogin.fire());
        loginBox.getChildren().addAll(titulo, subtitulo, txtUsuario, txtPassword, btnLogin);

        Scene scene = new Scene(loginBox, 500, 400);
        primaryStage.setScene(scene);
    }

    private boolean autenticarUsuario(String usuario, String password) {
        if (usuario.equals("Trabajador") && password.equals("trabajador")) {
            esGerente = false;
            return true;
        } else if (usuario.equals("Gerente") && password.equals("gerente")) {
            esGerente = true;
            return true;
        }
        return false;
    }

    private void inicializarInventario() {
        if (esGerente) {
            inventarioAvanzado = new InventarioAvanzado();
        } else {
            inventario = new Inventario();
        }
    }

    private void mostrarMenuPrincipal() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #ecf0f1;");

        //header
        HBox header = crearHeader();
        root.setTop(header);

        //apartado para el menu lateral
        VBox menuLateral = crearMenuLateral();
        root.setLeft(menuLateral);

        //objeto para el contenido principal
        VBox contenidoPrincipal = crearContenidoPrincipal();
        root.setCenter(contenidoPrincipal);
        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setScene(scene);

        actualizarTabla();
        actualizarEstadisticas();
    }

    private HBox crearHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(10, 20, 10, 20));
        header.setStyle("-fx-background-color: #34495e; -fx-spacing: 20;");
        Label titulo = new Label(" almacenFXp");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        lblUsuario = new Label("Usuario: " + (esGerente ? "Gerente" : "Trabajador"));
        lblUsuario.setStyle("-fx-font-size: 14px; -fx-text-fill: #bdc3c7;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button btnLogout = new Button("Cerrar Sesion");
        btnLogout.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnLogout.setOnAction(e -> mostrarPantallaLogin());

        header.getChildren().addAll(titulo, lblUsuario, spacer, btnLogout);
        return header;
    }

    private VBox crearMenuLateral() {
        VBox menu = new VBox(10);
        menu.setPadding(new Insets(20));
        menu.setStyle("-fx-background-color: #2c3e50; -fx-min-width: 200;");

        Label lblMenu = new Label("Menu de opciones principales ");
        lblMenu.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        Button btnAgregar = crearBotonMenu(" Agregar Producto");
        Button btnEliminar = crearBotonMenu(" Eliminar Producto");
        Button btnMostrar = crearBotonMenu(" Mostrar Inventario");
        Button btnOrdenarNombre = crearBotonMenu(" Ordenar por Categoria");
        Button btnOrdenarCantidad = crearBotonMenu(" Ordenar por Cantidad");

        //son buttons para mandar a llamar a todos los eventos o bueno uno por uno
        btnAgregar.setOnAction(e -> mostrarDialogoAgregarProducto());
        btnEliminar.setOnAction(e -> mostrarDialogoEliminarProducto());
        btnMostrar.setOnAction(e -> { actualizarTabla(); actualizarEstadisticas(); });
        btnOrdenarNombre.setOnAction(e -> ordenarPorCategoria());
        btnOrdenarCantidad.setOnAction(e -> ordenarPorCantidad());

        menu.getChildren().addAll(lblMenu, new Separator(), btnAgregar, btnEliminar, btnMostrar,
                btnOrdenarNombre, btnOrdenarCantidad);

        //un if para que el gerente pueda acceder a la accion de vaciar el iventario
        if (esGerente) {
            Button btnVaciar = crearBotonMenu("Vaciar Inventario");
            btnVaciar.setOnAction(e -> vaciarInventario());
            menu.getChildren().add(btnVaciar);
        }
        if (esGerente) {
            Button btnEditar = crearBotonMenu("Editar Producto");
            btnEditar.setOnAction(e -> mostrarDialogoEditarProducto());
            menu.getChildren().add(btnEditar);
        }
        return menu;
    }

    private Button crearBotonMenu(String texto) {
        Button btn = new Button(texto);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; " +
                "-fx-padding: 10; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> btn.setStyle(btn.getStyle() + "-fx-background-color: #2980b9;"));
        btn.setOnMouseExited(e -> btn.setStyle(btn.getStyle().replace("-fx-background-color: #2980b9;", "")));
        return btn;
    }
    //tabla para mostrar los productos comos tal
    private VBox crearContenidoPrincipal() {
        VBox contenido = new VBox(15);
        contenido.setPadding(new Insets(20));

        Label lblTitulo = new Label(" Inventario de los Productos ");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        lblEstadisticas = new Label();
        lblEstadisticas.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

        crearTablaProductos();

        contenido.getChildren().addAll(lblTitulo, lblEstadisticas, tablaProductos);
        return contenido;
    }

    private void crearTablaProductos() {
        tablaProductos = new TableView<>();
        tablaProductos.setStyle("-fx-font-size: 12px;");

        TableColumn<Producto, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setMinWidth(150);

        TableColumn<Producto, Integer> colCantidad = new TableColumn<>("Cantidad");
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colCantidad.setMinWidth(80);

        TableColumn<Producto, Double> colPrecio = new TableColumn<>("Precio Venta");
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        colPrecio.setMinWidth(100);

        TableColumn<Producto, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colCategoria.setMinWidth(120);

        TableColumn<Producto, String> colCaducidad = new TableColumn<>("Caducidad");
        colCaducidad.setCellValueFactory(new PropertyValueFactory<>("fechaCaducidad"));
        colCaducidad.setMinWidth(100);

        tablaProductos.getColumns().addAll(colNombre, colCantidad, colPrecio, colCategoria, colCaducidad);

        //
        if (esGerente) {
            TableColumn<Producto, Double> colCosto = new TableColumn<>("Costo Proveedor");
            colCosto.setCellValueFactory(new PropertyValueFactory<>("costoProveedor"));
            colCosto.setMinWidth(120);
            tablaProductos.getColumns().add(2, colCosto);
        }
    }

    private void mostrarDialogoAgregarProducto() {
        Dialog<Producto> dialog = new Dialog<>();
        dialog.setTitle("Agregar Producto");
        dialog.setHeaderText("Ingresa los datos del nuevo producto");

        ButtonType btnAgregar = new ButtonType("Agregar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnAgregar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField txtNombre = new TextField();
        TextField txtCantidad = new TextField();
        TextField txtPrecio = new TextField();
        TextField txtCosto = new TextField();
        TextField txtCategoria = new TextField("General");
        TextField txtCaducidad = new TextField("N/A");

        grid.add(new Label("Nombre: "), 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(new Label("Cantidad: "), 0, 1);
        grid.add(txtCantidad, 1, 1);
        grid.add(new Label("Precio Venta: "), 0, 2);
        grid.add(txtPrecio, 1, 2);

        int fila = 3;
        if (esGerente) {
            grid.add(new Label("Costo Proveedor: "), 0, fila);
            grid.add(txtCosto, 1, fila);
            fila++;
        }

        grid.add(new Label("Categoría: "), 0, fila);
        grid.add(txtCategoria, 1, fila);
        grid.add(new Label("Caducidad: "), 0, fila + 1);
        grid.add(txtCaducidad, 1, fila + 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnAgregar) {
                try {
                    String nombre = txtNombre.getText().trim();
                    int cantidad = Integer.parseInt(txtCantidad.getText());
                    double precio = Double.parseDouble(txtPrecio.getText());

                    Producto producto;
                    if (esGerente && !txtCosto.getText().isEmpty()) {
                        double costo = Double.parseDouble(txtCosto.getText());
                        producto = new Producto(nombre, cantidad, precio, costo);
                    } else {
                        producto = new Producto(nombre, cantidad, precio);
                    }

                    producto.setCategoria(txtCategoria.getText());
                    producto.setFechaCaducidad(txtCaducidad.getText());
                    return producto;
                } catch (Exception e) {
                    mostrarAlerta("Error", "Datos invalidos: " + e.getMessage(), Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        Optional<Producto> resultado = dialog.showAndWait();
        resultado.ifPresent(producto -> {
            if (esGerente) {
                inventarioAvanzado.agregarProducto(producto);
            } else {
                inventario.agregarProducto(producto);
            }
            actualizarTabla();
            actualizarEstadisticas();
            mostrarAlerta("Agregado con exito", "Producto agregado correctamente", Alert.AlertType.INFORMATION);
        });
    }

    private void mostrarDialogoEliminarProducto() {
        if (!esGerente) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Autorizacion Requerida");
            dialog.setHeaderText("Para eliminar productos, ingresa la contraseña del gerente:");
            dialog.setContentText("Contraseña: ");

            Optional<String> resultado = dialog.showAndWait();
            if (resultado.isPresent() && !resultado.get().equals("gerente")) {
                mostrarAlerta("Error", "Contraseña incorrecta", Alert.AlertType.ERROR);
                return;
            }
            if (!resultado.isPresent()) return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Eliminar Producto");
        dialog.setHeaderText("Ingrese el nombre del producto a eliminar:");
        dialog.setContentText("Nombre:");

        Optional<String> resultado = dialog.showAndWait();
        resultado.ifPresent(nombre -> {
            boolean eliminado;
            if (esGerente) {
                eliminado = inventarioAvanzado.eliminarProducto(nombre);
            } else {
                eliminado = inventario.eliminarProducto(nombre);
            }

            if (eliminado) {
                actualizarTabla();
                actualizarEstadisticas();
                mostrarAlerta("Correcto", "Producto eliminado correctamente", Alert.AlertType.INFORMATION);
            } else {
                mostrarAlerta("Error", "Producto no encontrado", Alert.AlertType.WARNING);
            }
        });
    }

    private void ordenarPorCategoria() {
        if (esGerente) {
            tablaProductos.getItems().setAll(inventarioAvanzado.ordenarPorCategoria());
        } else {
            tablaProductos.getItems().setAll(inventario.ordenarPorCategoria());
        }

        //actualizarTabla();
        mostrarAlerta("Informaciion actualizada", "Inventario ordenado por categoria", Alert.AlertType.INFORMATION);
    }

    private void ordenarPorCantidad() {
        if (esGerente) {
            tablaProductos.getItems().setAll(inventarioAvanzado.ordenarPorCantidad());
        } else {
            tablaProductos.getItems().setAll(inventario.ordenarPorCantidad());
        }

        //actualizarTabla();
        mostrarAlerta("Informacion actualizada ", "Inventario ordenado por cantidad", Alert.AlertType.INFORMATION);
    }

    private void vaciarInventario() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar");
        confirmacion.setHeaderText("¿Estas seguro de vaciar todo el inventario?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            inventarioAvanzado.vaciarInventario();
            actualizarTabla();
            actualizarEstadisticas();
            mostrarAlerta("Inventario vaciado con exito", "Inventario vaciado", Alert.AlertType.INFORMATION);
        }
    }
    private void mostrarDialogoEditarProducto() {
        TextInputDialog inputDialog = new TextInputDialog();
        inputDialog.setTitle("Editar Producto");
        inputDialog.setHeaderText("Ingresa el nombre del producto a editar: ");
        inputDialog.setContentText("Nombre: ");

        Optional<String> resultadoNombre = inputDialog.showAndWait();
        if (resultadoNombre.isEmpty()) return;

        String nombre = resultadoNombre.get().trim();
        Producto producto = inventarioAvanzado.buscarProducto(nombre);

        if (producto == null) {
            mostrarAlerta("Error", "Producto no encontrado.", Alert.AlertType.ERROR);
            return;
        }

        Dialog<Producto> dialog = new Dialog<>();
        dialog.setTitle("Editar Producto");
        dialog.setHeaderText("Editar los datos del producto");

        ButtonType btnActualizar = new ButtonType("Actualizar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnActualizar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField txtNombre = new TextField(producto.getNombre());
        TextField txtCantidad = new TextField(String.valueOf(producto.getCantidad()));
        TextField txtPrecio = new TextField(String.valueOf(producto.getPrecioVenta()));
        TextField txtCosto = new TextField(String.valueOf(producto.getCostoProveedor()));
        TextField txtCategoria = new TextField(producto.getCategoria());
        TextField txtCaducidad = new TextField(producto.getFechaCaducidad());

        grid.add(new Label("Nombre: "), 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(new Label("Cantidad: "), 0, 1);
        grid.add(txtCantidad, 1, 1);
        grid.add(new Label("Precio Venta: "), 0, 2);
        grid.add(txtPrecio, 1, 2);
        grid.add(new Label("Costo Proveedor: "), 0, 3);
        grid.add(txtCosto, 1, 3);
        grid.add(new Label("Categoría: "), 0, 4);
        grid.add(txtCategoria, 1, 4);
        grid.add(new Label("Caducidad: "), 0, 5);
        grid.add(txtCaducidad, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnActualizar) {
                try {
                    producto.setNombre(txtNombre.getText().trim());
                    producto.setCantidad(Integer.parseInt(txtCantidad.getText()));
                    producto.setPrecioVenta(Double.parseDouble(txtPrecio.getText()));
                    producto.setCostoProveedor(Double.parseDouble(txtCosto.getText()));
                    producto.setCategoria(txtCategoria.getText());
                    producto.setFechaCaducidad(txtCaducidad.getText());
                    return producto;
                } catch (Exception e) {
                    mostrarAlerta("Ocurrio un error", "Datos invalidos: " + e.getMessage(), Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        Optional<Producto> resultado = dialog.showAndWait();
        resultado.ifPresent(p -> {
            inventarioAvanzado.actualizarProducto(p);
            actualizarTabla();
            actualizarEstadisticas();
            mostrarAlerta("Producto actualizado con exito", "Producto actualizado correctamente.", Alert.AlertType.INFORMATION);
        });
    }


    private void actualizarTabla() {
        tablaProductos.getItems().clear();
        if (esGerente) {
            tablaProductos.getItems().addAll(inventarioAvanzado.getProductos());
        } else {
            tablaProductos.getItems().addAll(inventario.getProductos());
        }
    }

    private void actualizarEstadisticas() {
        if (esGerente) {
            int total = inventarioAvanzado.contarProductos();
            int conStock = inventarioAvanzado.contarProductosConStock();
            lblEstadisticas.setText(String.format(" Total productos: %d | Con stock: %d | Sin stock: %d",
                    total, conStock, total - conStock));
        } else {
            int total = inventario.getProductos().size();
            int conStock = (int) inventario.getProductos().stream().filter(p -> p.getCantidad() > 0).count();
            lblEstadisticas.setText(String.format(" Total productos: %d | Con stock: %d", total, conStock));
        }
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}