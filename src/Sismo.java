package src;
public class Sismo {
    String fecha, hora, localizacion, estado, municipio;
    double magnitud, latitud, longitud;
    int profundidad;

    public Sismo(String fecha, String hora, double magnitud, double latitud, 
                 double longitud, int profundidad, String localizacion) {
        this.fecha = fecha;
        this.hora = hora;
        this.magnitud = magnitud;
        this.latitud = latitud;
        this.longitud = longitud;
        this.profundidad = profundidad;
        this.localizacion = localizacion;
        parsearLugar(localizacion);
    }

    private void parsearLugar(String loc) {
        // Ejemplo: "150 km al SUROESTE de MAPASTEPEC, CHIS"
        String[] partes = loc.split(",");
        if (partes.length >= 2) {
            this.estado = partes[partes.length - 1].trim();
            // Intentar extraer el municipio (palabra antes de la coma)
            String[] subPartes = partes[partes.length - 2].split(" ");
            this.municipio = subPartes[subPartes.length - 1].trim();
        }
    }

    @Override
    public String toString() {
        return String.format("%s %s | Mag: %.1f | %s", fecha, hora, magnitud, localizacion);
    }
}