package src;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ProcesadorSismos {
    
    /**
     * Ordena el arreglo de sismos por Magnitud de Mayor a Menor.
     */
    public void ordenarPorMagnitud(Sismo[] arr, int izq, int der) {
        if (izq < der) {
            int mid = izq + (der - izq) / 2;

            // Dividir
            ordenarPorMagnitud(arr, izq, mid);
            ordenarPorMagnitud(arr, mid + 1, der);

            // Combinar
            merge(arr, izq, mid, der);
        }
    }

    private void merge(Sismo[] arr, int izq, int mid, int der) {
        int n1 = mid - izq + 1;
        int n2 = der - mid;

        Sismo[] L = new Sismo[n1];
        Sismo[] R = new Sismo[n2];

        for (int i = 0; i < n1; ++i) L[i] = arr[izq + i];
        for (int j = 0; j < n2; ++j) R[j] = arr[mid + 1 + j];

        int i = 0, j = 0;
        int k = izq;

        while (i < n1 && j < n2) {
            // CAMBIO AQUÍ: Usamos >= para ordenar de MAYOR a MENOR
            if (L[i].magnitud >= R[j].magnitud) {
                arr[k] = L[i];
                i++;
            } else {
                arr[k] = R[j];
                j++;
            }
            k++;
        }

        while (i < n1) {
            arr[k] = L[i];
            i++;
            k++;
        }

        while (j < n2) {
            arr[k] = R[j];
            j++;
            k++;
        }
    }

    // --- MÓDULO B: BÚSQUEDA BINARIA ---

    /**
     * Busca un sismo por fecha. 
     * NOTA: El arreglo debe estar ordenado por FECHA antes de usar este método.
     */
    public int busquedaBinariaPorFecha(Sismo[] arr, String fechaBuscada) {
        int inicio = 0;
        int fin = arr.length - 1;

        while (inicio <= fin) {
            int medio = inicio + (fin - inicio) / 2;
            int comparacion = arr[medio].fecha.compareTo(fechaBuscada);

            if (comparacion == 0) return medio; // Encontrado
            if (comparacion < 0) inicio = medio + 1;
            else fin = medio - 1;
        }
        return -1; // No encontrado
    }

    // --- MÓDULO E: DICCIONARIO (HashMaps) ---

    /**
     * Crea un mapa donde la clave es el Estado y el valor es la lista de sismos.
     * Complejidad: O(n) para construir, O(1) para consultar.
     */
    public HashMap<String, List<Sismo>> generarDiccionarioEstados(List<Sismo> listaCompleta) {
        HashMap<String, List<Sismo>> mapa = new HashMap<>();

        for (Sismo s : listaCompleta) {
            String edo = s.estado;
            if (!mapa.containsKey(edo)) {
                mapa.put(edo, new ArrayList<>());
            }
            mapa.get(edo).add(s);
        }
        return mapa;
    }
}