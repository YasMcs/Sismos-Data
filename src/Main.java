package src;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        GestionSismos sistema = new GestionSismos();
        Scanner sc = new Scanner(System.in);
        int opcion;

        System.out.println("--- SISMO-DATA MX: Sistema de Análisis ---");

        do {
            System.out.println("\n1. Cargar Datos (CSV)");
            System.out.println("2. Ordenar por Magnitud (MergeSort)");
            System.out.println("3. Ver Alertas Recientes (Pila)");
            System.out.println("4. Reportar Daño (Cola)");
            System.out.println("5. Salir");
            System.out.print("Seleccione una opción: ");
            opcion = sc.nextInt();

            switch (opcion) {
                case 1:
                    sistema.cargarDesdeCSV("sismos.csv");
                    System.out.println("Datos cargados correctamente.");
                    break;
                case 2:
                    sistema.ordenarPorMagnitud();
                    System.out.println("Datos ordenados de mayor a menor.");
                    break;
                case 3:
                    System.out.println("Última Alerta: " + sistema.pilaAlertas.peek());
                    break;
                // ... más casos
            }
        } while (opcion != 5);
    }
}