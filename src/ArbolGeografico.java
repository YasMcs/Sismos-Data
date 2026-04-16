package src;

import java.util.*;

// Clase para los nodos del árbol
class NodoArbol {
    String nombre;
    List<NodoArbol> hijos;
    List<Sismo> sismos; // Solo los nodos "Municipio" tendrán sismos

    public NodoArbol(String nombre) {
        this.nombre = nombre;
        this.hijos = new ArrayList<>();
        this.sismos = new ArrayList<>();
    }
}

public class ArbolGeografico {
    private NodoArbol raiz;

    public ArbolGeografico() {
        this.raiz = new NodoArbol("México");
    }

    // Método para insertar sismos en la jerarquía Estado -> Municipio
    public void insertar(Sismo s) {
        // 1. Buscar o crear el nodo del Estado
        NodoArbol nodoEstado = buscarOCrearHijo(raiz, s.estado);
        // 2. Buscar o crear el nodo del Municipio dentro de ese Estado
        NodoArbol nodoMunicipio = buscarOCrearHijo(nodoEstado, s.municipio);
        // 3. Agregar el sismo al municipio
        nodoMunicipio.sismos.add(s);
    }

    private NodoArbol buscarOCrearHijo(NodoArbol padre, String nombre) {
        for (NodoArbol hijo : padre.hijos) {
            if (hijo.nombre.equalsIgnoreCase(nombre)) return hijo;
        }
        NodoArbol nuevo = new NodoArbol(nombre);
        padre.hijos.add(nuevo);
        return nuevo;
    }

    // RECORRIDO IN-ORDER (Simulado para Árbol General: Alfabético)
    public void recorridoInOrder(NodoArbol nodo) {
        if (nodo == null) return;
        // En árboles generales, ordenamos hijos alfabéticamente para simular In-Order
        nodo.hijos.sort(Comparator.comparing(n -> n.nombre));
        
        for (NodoArbol hijo : nodo.hijos) {
            System.out.println("Zona afectada: " + hijo.nombre);
            recorridoInOrder(hijo);
        }
    }

    // RECORRIDO POST-ORDER (Para promedios de magnitud)
    public void recorridoPostOrder(NodoArbol nodo) {
        for (NodoArbol hijo : nodo.hijos) {
            recorridoPostOrder(hijo);
        }
        
        if (!nodo.sismos.isEmpty()) {
            double suma = 0;
            for (Sismo s : nodo.sismos) suma += s.magnitud;
            double promedio = suma / nodo.sismos.size();
            System.out.println("Promedio en " + nodo.nombre + ": " + String.format("%.2f", promedio));
        }
    }

    public NodoArbol getRaiz() {
        return raiz;
    }
}
