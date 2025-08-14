package mx.edu.utch.demo1;

import java.util.Scanner;

public class Login {
    private static final String USER_TRABAJADOR = "Trabajador";
    private static final String PASS_TRABAJADOR = "trabajador";
    private static final String USER_GERENTE = "Gerente";
    private static final String PASS_GERENTE = "gerente";

    private String usuario;
    private boolean esGerente;

    public Login() {
        this.usuario = null;
        this.esGerente = false;
    }

    public boolean autenticar() {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Sistema de Inventario - Login ===");
        System.out.print("Usuario: ");
        String user = sc.nextLine();

        System.out.print("Contraseña: ");
        String pass = sc.nextLine();

        if (user.equals(USER_TRABAJADOR) && pass.equals(PASS_TRABAJADOR)) {
            this.usuario = USER_TRABAJADOR;
            this.esGerente = false;
            System.out.println("Bienvenido Trabajador.");
            return true;
        } else if (user.equals(USER_GERENTE) && pass.equals(PASS_GERENTE)) {
            this.usuario = USER_GERENTE;
            this.esGerente = true;
            System.out.println("Bienvenido Gerente.");
            return true;
        } else {
            System.out.println("Usuario o contraseña incorrectos.");
            return false;
        }
    }

    public boolean esGerente() {
        return esGerente;
    }

    public String getUsuario() {
        return usuario;
    }
}
