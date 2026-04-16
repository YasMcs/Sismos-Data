package src;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ProcesadorSismos {
    
    /**
     * Algoritmo MergeSort: Divide la lista en mitades hasta que quedan sismos sueltos
     * y luego los junta (Merge) comparando sus magnitudes.
     */
    public void ordenarPorMagnitud(Sismo[] arr, int izq, int der) {
        if (izq < der) {
            // Buscamos el punto medio para partir el arreglo a la mitad
            int mid = izq + (der - izq) / 2;

            // Dividir: Mandamos a ordenar la mitad izquierda y la derecha por separado
            ordenarPorMagnitud(arr, izq, mid);
            ordenarPorMagnitud(arr, mid + 1, der);

            // Combinar: Una vez ordenadas las dos mitades, las unimos
            merge(arr, izq, mid, der);
        }
    }

    /**
     * Este método es el que hace el "trabajo pesado": compara los sismos de dos grupos
     * y los acomoda de mayor a menor en el arreglo original.
     */
    private void merge(Sismo[] arr, int izq, int mid, int der) {
        int n1 = mid - izq + 1;
        int n2 = der - mid;

        // Creamos arreglos temporales para no perder los datos mientras comparamos
        Sismo[] L = new Sismo[n1];
        Sismo[] R = new Sismo[n2];

        for (int i = 0; i < n1; ++i) L[i] = arr[izq + i];
        for (int j = 0; j < n2; ++j) R[j] = arr[mid + 1 + j];

        int i = 0, j = 0;
        int k = izq;

        // Vamos eligiendo el sismo con mayor magnitud entre el grupo L y el R
        while (i < n1 && j < n2) {
            if (L[i].magnitud >= R[j].magnitud) {
                arr[k] = L[i];
                i++;
            } else {
                arr[k] = R[j];
                j++;
            }
            k++;
        }

        // Si sobraron sismos en la izquierda, los ponemos al final
        while (i < n1) {
            arr[k] = L[i];
            i++;
            k++;
        }

        // Si sobraron sismos en la derecha, los ponemos al final
        while (j < n2) {
            arr[k] = R[j];
            j++;
            k++;
        }
    }

    // --- BÚSQUEDA BINARIA ---

    /**
     * En lugar de revisar uno por uno, partimos la lista a la mitad repetidamente
     * para encontrar una fecha. Es mucho más rápido que buscar de forma normal.
     */
    public int busquedaBinariaPorFecha(Sismo[] arr, String fechaBuscada) {
        int inicio = 0;
        int fin = arr.length - 1;

        while (inicio <= fin) {
            int medio = inicio + (fin - inicio) / 2;
            int comparacion = arr[medio].fecha.compareTo(fechaBuscada);

            if (comparacion == 0) return medio; // ¡Lo encontramos!
            
            // Si la fecha buscada es mayor, ignoramos la mitad izquierda
            if (comparacion < 0) inicio = medio + 1;
            // Si es menor, ignoramos la mitad derecha
            else fin = medio - 1;
        }
        return -1; // No se encontró nada
    }

    // --- DICCIONARIO (HashMaps) ---

    /**
     * Agrupamos los sismos por estado. Es como tener cajones etiquetados:
     * en el cajón "OAX" guardamos todos los sismos de Oaxaca.
     */
    public HashMap<String, List<Sismo>> generarDiccionarioEstados(List<Sismo> listaCompleta) {
        HashMap<String, List<Sismo>> mapa = new HashMap<>();

        for (Sismo s : listaCompleta) {
            String edo = s.estado;
            // Si el cajón del estado no existe, lo creamos
            if (!mapa.containsKey(edo)) {
                mapa.put(edo, new ArrayList<>());
            }
            // Metemos el sismo en su cajón correspondiente
            mapa.get(edo).add(s);
        }
        return mapa; // Ahora podemos buscar un estado casi instantáneamente
    }
}