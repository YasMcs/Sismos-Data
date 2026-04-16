package src;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;


public class LectorCSV {
    public static List<Sismo> cargar(String ruta) {
        List<Sismo> sismos = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linea;
            
            // Leemos la primera línea (encabezados) y la ignoramos
            br.readLine(); 

            while ((linea = br.readLine()) != null) {
                // Si la línea está vacía o es solo espacio, saltar
                if (linea.trim().isEmpty()) continue;

                // Separar por comas respetando las comillas
                String[] datos = linea.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                // Validar que tengamos suficientes columnas y que NO sea el encabezado
                // datos[2] es la Magnitud. Si contiene letras, saltamos la línea.
                if (datos.length >= 7 && esNumero(datos[2].trim())) {
                    try {
                        String fecha = datos[0].trim();
                        String hora = datos[1].trim();
                        double magnitud = Double.parseDouble(datos[2].trim());
                        double latitud = Double.parseDouble(datos[3].trim());
                        double longitud = Double.parseDouble(datos[4].trim());
                        
                        // Profundidad: convertimos a double primero por si trae decimales, luego a int
                        int profundidad = (int) Double.parseDouble(datos[5].trim());
                        
                        // Limpiar comillas de la localización
                        String localizacion = datos[6].replace("\"", "").trim();

                        Sismo s = new Sismo(fecha, hora, magnitud, latitud, longitud, profundidad, localizacion);
                        sismos.add(s);
                    } catch (NumberFormatException e) {
                        // Si algo falla en una línea específica, la saltamos y seguimos con la otra
                        continue; 
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error crítico al leer CSV: " + e.getMessage());
        }
        return sismos;
    }

    // Función auxiliar para saber si una cadena es un número válido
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