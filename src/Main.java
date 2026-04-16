package src;

import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 1. Instanciar todas las herramientas del sistema
        ProcesadorSismos procesador = new ProcesadorSismos();
        EstructurasAuxiliares auxiliares = new EstructurasAuxiliares();
        ArbolGeografico arbol = new ArbolGeografico();
        Scanner sc = new Scanner(System.in);
        
        List<Sismo> listaSismos = new ArrayList<>();
        int opcion = 0;

        System.out.println("========================================");
        System.out.println("   SISMO-DATA MX: SISTEMA NACIONAL");
        System.out.println("========================================");

        do {
            System.out.println("\n--- MENÚ PRINCIPAL ---");
            System.out.println("1. Cargar Datos desde CSV");
            System.out.println("2. Ordenar por Magnitud (MergeSort)");
            System.out.println("3. Buscar Sismo por Fecha (Búsqueda Binaria)");
            System.out.println("4. Consultar Sismos por Estado (HashMap)");
            System.out.println("5. Ver Alertas Recientes (Pila)");
            System.out.println("6. Registrar y Procesar Daños (Cola)");
            System.out.println("7. Ver Jerarquía y Promedios (Árbol)");
            System.out.println("8. Salir");
            System.out.print("Seleccione una opción: ");
            
            try {
                opcion = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Por favor, ingrese un número válido.");
                continue;
            }

            switch (opcion) {
                case 1:
                    System.out.println("Cargando sismos desde sismos.csv...");
                    listaSismos = LectorCSV.cargar("sismos.csv");
                    
                    if (!listaSismos.isEmpty()) {
                        System.out.println("¡Éxito! Se cargaron " + listaSismos.size() + " registros.");
                        // Alimentar Pila y Árbol automáticamente al cargar
                        for (Sismo s : listaSismos) {
                            auxiliares.agregarAlerta(s);
                            arbol.insertar(s);
                        }
                    } else {
                        System.out.println("Error: No se encontraron datos o el archivo está vacío.");
                    }
                    break;

                case 2:
                    if (listaSismos.isEmpty()) {
                        System.out.println("Error: Primero cargue los datos (Opción 1).");
                    } else {
                        Sismo[] arreglo = listaSismos.toArray(new Sismo[0]);
                        procesador.ordenarPorMagnitud(arreglo, 0, arreglo.length - 1);
                        
                        System.out.println("\n--- TOP 10 SISMOS MÁS FUERTES ---");
                        for (int i = 0; i < Math.min(10, arreglo.length); i++) {
                            System.out.println(arreglo[i]);
                        }
                    }
                    break;

                case 3:
                    if (listaSismos.isEmpty()) {
                        System.out.println("Cargue datos primero.");
                    } else {
                        System.out.print("Ingrese fecha exacta a buscar (AAAA-MM-DD): ");
                        String fecha = sc.nextLine();
                        // Nota: Para búsqueda binaria, el arreglo debería estar ordenado por fecha.
                        Sismo[] arregloFecha = listaSismos.toArray(new Sismo[0]);
                        int resultado = procesador.busquedaBinariaPorFecha(arregloFecha, fecha);
                        
                        if (resultado != -1) {
                            System.out.println("Sismo encontrado: " + arregloFecha[resultado]);
                        } else {
                            System.out.println("No se encontró ningún sismo en esa fecha.");
                        }
                    }
                    break;

                case 4:
                    if (listaSismos.isEmpty()) {
                        System.out.println("Cargue datos primero.");
                    } else {
                        var mapa = procesador.generarDiccionarioEstados(listaSismos);
                        System.out.print("Ingrese siglas del estado (ej: CHIS, OAX): ");
                        String edo = sc.nextLine().toUpperCase();
                        if (mapa.containsKey(edo)) {
                            System.out.println("Historial en " + edo + ":");
                            mapa.get(edo).forEach(System.out::println);
                        } else {
                            System.out.println("Estado no encontrado en el diccionario.");
                        }
                    }
                    break;

                case 5:
                    System.out.print("¿Cuántas alertas recientes desea ver?: ");
                    int n = Integer.parseInt(sc.nextLine());
                    auxiliares.mostrarAlertas(n);
                    break;

                case 6:
                    System.out.println("1. Registrar nuevo reporte");
                    System.out.println("2. Procesar siguiente reporte en fila");
                    int subOp = Integer.parseInt(sc.nextLine());
                    if (subOp == 1) {
                        System.out.print("Detalle del daño: ");
                        String detalle = sc.nextLine();
                        auxiliares.registrarReporte(detalle);
                    } else {
                        auxiliares.procesarReporte();
                    }
                    break;

                case 7:
                    if (listaSismos.isEmpty()) {
                        System.out.println("Cargue datos primero.");
                    } else {
                        System.out.println("\n--- JERARQUÍA GEOGRÁFICA Y PROMEDIOS ---");
                        arbol.recorridoPostOrder(arbol.getRaiz());
                    }
                    break;

                case 8:
                    System.out.println("Cerrando Sismo-Data MX. ¡Hasta luego!");
                    break;

                default:
                    System.out.println("Opción no válida.");
            }
        } while (opcion != 8);

        sc.close();
    }
}