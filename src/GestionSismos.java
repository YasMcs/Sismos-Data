package src;
import java.util.*;

public class GestionSismos {
    public List<Sismo> listaPrincipal = new ArrayList<>();
    public Stack<Sismo> pilaAlertas = new Stack<>();
    public ArrayDeque<String> colaReportes = new ArrayDeque<>();
    public HashMap<String, List<Sismo>> mapaEstados = new HashMap<>();

    // MÉTODO PARA CARGAR EL CSV
    public void cargarDesdeCSV(String ruta) {
        // Aquí usarán un BufferedReader para leer el archivo línea por línea
        // Por cada línea: Sismo s = new Sismo(...); listaPrincipal.add(s);
    }

    // ORDENAMIENTO MERGESORT (A implementar por un integrante)
    public void ordenarPorMagnitud() {
        // Lógica de MergeSort aquí
    }

    // GESTIÓN DE PILA (Alertas recientes)
    public void agregarAlerta(Sismo s) {
        pilaAlertas.push(s);
    }
}