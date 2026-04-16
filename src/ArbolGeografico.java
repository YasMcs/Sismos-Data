package src;

import java.util.*;

// Representa cada "nivel" de nuestra organización geográfica (País -> Estado -> Municipio)
class NodoArbol {
    String nombre;
    List<NodoArbol> hijos; // Los estados son hijos de México, los municipios son hijos de un estado
    List<Sismo> sismos;    // Aquí guardamos los sismos que ocurrieron específicamente en este lugar

    public NodoArbol(String nombre) {
        this.nombre = nombre;
        this.hijos = new ArrayList<>();
        this.sismos = new ArrayList<>();
    }
}

public class ArbolGeografico {
    private NodoArbol raiz;

    public ArbolGeografico() {
        // Todo empieza desde la raíz principal que es el país
        this.raiz = new NodoArbol("México");
    }

    /**
     * Acomoda un sismo en su lugar correspondiente siguiendo la ruta:
     * México -> Estado -> Municipio.
     */
    public void insertar(Sismo s) {
        // 1. Buscamos el estado; si no existe en el árbol, lo creamos
        NodoArbol nodoEstado = buscarOCrearHijo(raiz, s.estado);
        // 2. Dentro de ese estado, buscamos el municipio
        NodoArbol nodoMunicipio = buscarOCrearHijo(nodoEstado, s.municipio);
        // 3. Guardamos el sismo en el nodo final (el municipio)
        nodoMunicipio.sismos.add(s);
    }

    /**
     * Revisa si un nodo ya tiene un hijo con cierto nombre para no duplicar datos.
     */
    private NodoArbol buscarOCrearHijo(NodoArbol padre, String nombre) {
        for (NodoArbol hijo : padre.hijos) {
            if (hijo.nombre.equalsIgnoreCase(nombre)) return hijo;
        }
        // Si llegamos aquí es que el lugar no estaba registrado, así que lo añadimos
        NodoArbol nuevo = new NodoArbol(nombre);
        padre.hijos.add(nuevo);
        return nuevo;
    }

    /**
     * Muestra las zonas afectadas en orden alfabético.
     */
    public void recorridoInOrder(NodoArbol nodo) {
        if (nodo == null) return;
        
        // Ordenamos los hijos alfabéticamente antes de entrar en ellos
        nodo.hijos.sort(Comparator.comparing(n -> n.nombre));
        
        for (NodoArbol hijo : nodo.hijos) {
            System.out.println("Zona afectada: " + hijo.nombre);
            recorridoInOrder(hijo); // Seguimos bajando en el árbol
        }
    }

    /**
     * Este recorrido nos sirve para calcular estadísticas.
     * Primero va hasta lo más profundo (municipios) y luego sube.
     */
    public void recorridoPostOrder(NodoArbol nodo) {
        // Primero procesamos todos los "hijos" (niveles de abajo)
        for (NodoArbol hijo : nodo.hijos) {
            recorridoPostOrder(hijo);
        }
        
        // Al final procesamos los datos del nodo actual (promedios)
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