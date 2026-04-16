package src;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Esta clase se encarga de abrir el archivo .csv y convertir
 * cada renglón en un objeto de tipo Sismo.
 */
public class LectorCSV {
    
    public static List<Sismo> cargar(String ruta) {
        List<Sismo> sismos = new ArrayList<>();
        
        // Usamos BufferedReader porque es más rápido para leer archivos grandes
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linea;
            
            // Saltamos la primera línea porque son los títulos de las columnas
            br.readLine(); 

            while ((linea = br.readLine()) != null) {
                // Si la línea está vacía, la ignoramos para que no marque error
                if (linea.trim().isEmpty()) continue;

                /* * Este split es especial: corta por comas, pero ignora las comas
                 * que estén dentro de comillas (como en la columna de Localización).
                 */
                String[] datos = linea.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                // Validamos que la línea tenga datos completos y que la magnitud sea un número
                if (datos.length >= 7 && esNumero(datos[2].trim())) {
                    try {
                        String fecha = datos[0].trim();
                        String hora = datos[1].trim();
                        double magnitud = Double.parseDouble(datos[2].trim());
                        double latitud = Double.parseDouble(datos[3].trim());
                        double longitud = Double.parseDouble(datos[4].trim());
                        
                        /* * La profundidad a veces trae decimales, así que primero 
                         * la leemos como double y luego la convertimos a entero.
                         */
                        int profundidad = (int) Double.parseDouble(datos[5].trim());
                        
                        // Quitamos las comillas extras que el SSN le pone al texto
                        String localizacion = datos[6].replace("\"", "").trim();

                        // Creamos el objeto y lo guardamos en nuestra lista
                        Sismo s = new Sismo(fecha, hora, magnitud, latitud, longitud, profundidad, localizacion);
                        sismos.add(s);
                        
                    } catch (NumberFormatException e) {
                        // Si una línea sale mal, la saltamos y seguimos con la que sigue
                        continue; 
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error crítico al leer el archivo: " + e.getMessage());
        }
        return sismos;
    }

    /**
     * Un pequeño "escudo" para revisar si un texto se puede convertir a número
     * antes de intentar hacerlo y que el programa truene.
     */
    private static boolean esNumero(String str) {
        if (str == null) return false;
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}