package src;

public class Sismo {
    // Atributos requeridos por el profesor
    public String fecha;
    public String hora;
    public double magnitud;
    public double latitud;
    public double longitud;
    public int profundidad;
    public String localizacion;

    // Atributos extra para facilitar el Árbol y el HashMap
    public String estado;
    public String municipio;

    // Constructor
    public Sismo(String fecha, String hora, double magnitud, double latitud, 
                 double longitud, int profundidad, String localizacion) {
        this.fecha = fecha;
        this.hora = hora;
        this.magnitud = magnitud;
        this.latitud = latitud;
        this.longitud = longitud;
        this.profundidad = profundidad;
        this.localizacion = localizacion;
        
        // Al crear el sismo, extraemos automáticamente el estado y municipio
        extraerLugar(localizacion);
    }

    /**
     * Procesa la cadena de localización para obtener el Estado y Municipio.
     * Ejemplo: "150 km al SUROESTE de MAPASTEPEC, CHIS"
     */
    private void extraerLugar(String loc) {
        try {
            String[] partes = loc.split(",");
            if (partes.length >= 2) {
                // El estado suele ser la última parte (ej. CHIS)
                this.estado = partes[partes.length - 1].trim();
                
                // El municipio suele estar antes de la última coma
                String parteMunicipio = partes[partes.length - 2].trim();
                String[] palabras = parteMunicipio.split(" ");
                // Tomamos la última palabra de esa sección como el municipio
                this.municipio = palabras[palabras.length - 1].trim();
            } else {
                this.estado = "DESCONOCIDO";
                this.municipio = "DESCONOCIDO";
            }
        } catch (Exception e) {
            this.estado = "ERROR";
            this.municipio = "ERROR";
        }
    }

    // Para que al imprimir el sismo se vea ordenado en la consola
    @Override
    public String toString() {
        return String.format("Fecha: %s | Hora: %s | Mag: %.1f | Loc: %s", 
                              fecha, hora, magnitud, localizacion);
    }
}