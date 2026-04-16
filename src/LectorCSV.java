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
            br.readLine(); // 1. Saltamos el encabezado que me pasaste

            while ((linea = br.readLine()) != null) {
                // 2. Usamos una expresión regular para que no se confunda con las comas dentro de las comillas
                String[] datos = linea.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                if (datos.length >= 7) {
                    // Mapeo según tu ejemplo:
                    // [0] Fecha, [1] Hora, [2] Magnitud, [3] Latitud, [4] Longitud, [5] Profundidad, [6] Localización
                    
                    String fecha = datos[0].trim();
                    String hora = datos[1].trim();
                    double magnitud = Double.parseDouble(datos[2].trim());
                    double latitud = Double.parseDouble(datos[3].trim());
                    double longitud = Double.parseDouble(datos[4].trim());
                    int profundidad = (int) Double.parseDouble(datos[5].trim()); // A veces viene con decimal
                    
                    // Limpiamos las comillas de la localización
                    String localizacion = datos[6].replace("\"", "").trim();

                    // Creamos el objeto Sismo
                    Sismo s = new Sismo(fecha, hora, magnitud, latitud, longitud, profundidad, localizacion);
                    sismos.add(s);
                }
            }
        } catch (Exception e) {
            System.out.println("Error al leer datos: " + e.getMessage());
        }
        return sismos;
    }
}