package src;

/**
 * Esta clase es el "molde" para guardar la información de cada sismo.
 * Además de guardar los datos, limpia el texto para separar el estado del municipio.
 */
public class Sismo {
    public String fecha;
    public String hora;
    public double magnitud;
    public double latitud;
    public double longitud;
    public int profundidad;
    public String localizacion;
    public String estado;
    public String municipio;

    // Constructor: Se activa cada vez que el LectorCSV crea un nuevo sismo
    public Sismo(String fecha, String hora, double magnitud, double latitud, 
                 double longitud, int profundidad, String localizacion) {
        this.fecha = fecha;
        this.hora = hora;
        this.magnitud = magnitud;
        this.latitud = latitud;
        this.longitud = longitud;
        this.profundidad = profundidad;
        this.localizacion = localizacion;
        
        // Al crear el sismo, automáticamente extraemos el estado y municipio
        extraerLugar(localizacion);
    }

    /**
     * El archivo CSV trae la localización como un solo texto largo.
     * Este método corta ese texto para llenar las variables 'estado' y 'municipio'.
     */
    private void extraerLugar(String loc) {
        try {
            // Separamos por comas (normalmente es "Distancia km al Norte de Municipio, Estado")
            String[] partes = loc.split(",");
            if (partes.length >= 2) {
                
                // El estado casi siempre es lo último que aparece después de la última coma
                this.estado = partes[partes.length - 1].trim();
                
                // El municipio suele estar justo antes de la última coma
                String parteMunicipio = partes[partes.length - 2].trim();
                String[] palabras = parteMunicipio.split(" ");
                // Tomamos la última palabra del fragmento para obtener el nombre del municipio
                this.municipio = palabras[palabras.length - 1].trim();
            } else {
                this.estado = "DESCONOCIDO";
                this.municipio = "DESCONOCIDO";
            }
        } catch (Exception e) {
            // Si el texto viene muy raro y no se puede cortar, evitamos que el programa truene
            this.estado = "ERROR";
            this.municipio = "ERROR";
        }
    }

    // Sirve para cuando imprimimos el objeto directamente, que se vea bonito y legible
    @Override
    public String toString() {
        return String.format("Fecha: %s | Hora: %s | Mag: %.1f | Loc: %s", 
                              fecha, hora, magnitud, localizacion);
    }
}