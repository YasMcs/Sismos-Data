package src;

import java.util.Stack;
import java.util.ArrayDeque;

public class EstructurasAuxiliares {
    // B. Pila para Alertas (LIFO)
    private Stack<Sismo> pilaAlertas = new Stack<>();
    
    // C. Cola para Reportes (FIFO)
    private ArrayDeque<String> colaReportes = new ArrayDeque<>();

    public void agregarAlerta(Sismo s) {
        pilaAlertas.push(s);
    }

    public void mostrarAlertas(int n) {
        System.out.println("--- ÚLTIMAS " + n + " ALERTAS (LIFO) ---");
        for (int i = 0; i < Math.min(n, pilaAlertas.size()); i++) {
            // El último en entrar es el primero en salir
            System.out.println(pilaAlertas.get(pilaAlertas.size() - 1 - i));
        }
    }

    public void registrarReporte(String detalle) {
        int numReporte = colaReportes.size() + 1;
        colaReportes.add("Reporte #" + numReporte + ": " + detalle);
        System.out.println("Reporte registrado en la cola.");
    }

    public void procesarReporte() {
        if (!colaReportes.isEmpty()) {
            System.out.println("Procesando: " + colaReportes.poll()); // FIFO
        } else {
            System.out.println("No hay reportes pendientes.");
        }
    }
}
