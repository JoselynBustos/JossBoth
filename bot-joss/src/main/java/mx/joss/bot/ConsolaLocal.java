package mx.joss.bot;

import java.util.Scanner;

public class ConsolaLocal {
    public static void main(String[] args) {
        ProcesadorMensajes procesador = new ProcesadorMensajes();
        Scanner lector = new Scanner(System.in);

        System.out.println("Consola de prueba de Biblioteca Joss. Escribe 'menu' o 'salir'.");
        while (true) {
            System.out.print("> ");
            String linea = lector.nextLine();
            if (linea.equalsIgnoreCase("salir")) {
                break;
            }
            System.out.println(procesador.procesar(linea) + "\n");
        }
        lector.close();
    }
}
