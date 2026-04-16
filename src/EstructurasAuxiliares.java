package src;

import java.util.Stack;
import java.util.ArrayDeque;

public class EstructurasAuxiliares {
    private Stack<Sismo> pilaAlertas = new Stack<>();
    private ArrayDeque<String> colaReportes = new ArrayDeque<>();
    private int contadorReportes = 1; // Para que el número sea único siempre

    public void agregarAlerta(Sismo s) {
        pilaAlertas.push(s);
    }

    // Cambiamos a String para mostrarlo en la GUI
    public String obtenerAlertasReporte(int n) {
        StringBuilder sb = new StringBuilder();
        sb.append("ÚLTIMAS ").append(n).append(" ALERTAS (Pila - LIFO)\n");
        sb.append("==================================\n");
        for (int i = 0; i < Math.min(n, pilaAlertas.size()); i++) {
            Sismo s = pilaAlertas.get(pilaAlertas.size() - 1 - i);
            sb.append("Mag: ").append(s.magnitud).append(" | ").append(s.municipio).append("\n");
        }
        return sb.toString();
    }

    public void registrarReporte(String detalle) {
        colaReportes.add("Reporte #" + (contadorReportes++) + ": " + detalle);
    }

    public String procesarSiguienteReporte() {
        if (!colaReportes.isEmpty()) {
            return colaReportes.poll(); // Extrae el primero (FIFO)
        }
        return null;
    }

    public int getPendientes() {
        return colaReportes.size();
    }
}