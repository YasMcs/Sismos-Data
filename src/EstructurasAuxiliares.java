package src;

import java.util.Stack;
import java.util.ArrayDeque;

/**
 * Esta clase nos sirve para manejar las alertas y los reportes de daños
 * usando Pilas (para lo más reciente) y Colas (para atender en orden).
 */
public class EstructurasAuxiliares {
    
    // Aquí guardamos los sismos para sacarlos del más nuevo al más viejo (LIFO)
    private Stack<Sismo> pilaAlertas = new Stack<>();
    
    // Aquí guardamos los reportes de la gente para atenderlos conforme llegaron (FIFO)
    private ArrayDeque<String> colaReportes = new ArrayDeque<>();
    
    // Un contador sencillo para darle un folio a cada reporte
    private int contadorReportes = 1; 

    public void agregarAlerta(Sismo s) {
        pilaAlertas.push(s);
    }

    /**
     * Arma un texto con los últimos 'n' sismos de la pila para mostrar en la interfaz.
     */
    public String obtenerAlertasReporte(int n) {
        StringBuilder sb = new StringBuilder();
        sb.append("ÚLTIMAS ").append(n).append(" ALERTAS (Pila - LIFO)\n");
        sb.append("==================================\n");
        
        // Recorremos la pila de arriba hacia abajo para ver lo más reciente primero
        for (int i = 0; i < Math.min(n, pilaAlertas.size()); i++) {
            Sismo s = pilaAlertas.get(pilaAlertas.size() - 1 - i);
            sb.append("Mag: ").append(s.magnitud).append(" | ").append(s.municipio).append("\n");
        }
        return sb.toString();
    }

    /**
     * Guarda el reporte de un ciudadano y le asigna su número de ticket.
     */
    public void registrarReporte(String detalle) {
        colaReportes.add("Reporte #" + (contadorReportes++) + ": " + detalle);
    }

    /**
     * Saca de la cola el reporte que tiene más tiempo esperando para atenderlo.
     */
    public String procesarSiguienteReporte() {
        if (!colaReportes.isEmpty()) {
            return colaReportes.poll(); // El primero que llegó es el primero que sale
        }
        return null;
    }

    // Para saber cuántos reportes nos faltan por revisar
    public int getPendientes() {
        return colaReportes.size();
    }
}