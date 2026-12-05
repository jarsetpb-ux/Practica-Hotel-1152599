package modelo;

/**
 * Clase contenedora del sistema: implemente aqui la logica.
 * Use ArrayList para guardar los objetos. Cree en el paquete modelo las demas clases que necesite.
 * NO cambie el nombre ni los parametros de estos metodos: el controlador los usa tal cual.
 */
import java.util.ArrayList;

public class Hotel {

    private ArrayList<Habitacion> habitaciones;
    private ArrayList<Reserva> reservas;
    private int consecutivo;

    public Hotel() {
        habitaciones = new ArrayList<>();
        reservas = new ArrayList<>();
        consecutivo = 0;
    }
    private Habitacion buscarHabitacion(String numero) {
        for (Habitacion h : habitaciones) {
            if (h.getNumero().equalsIgnoreCase(numero)) {
                return h;
            }
        }
        return null;
    }

    public String registrarHabitacion(String numero, String tipo,
            int capacidad, double precioNoche) {

        numero = numero.trim();
        tipo = tipo.trim().toUpperCase();

        if (numero.isEmpty()) {
            return "ERROR: numero obligatorio";
        }

        if (!tipo.equals("SENCILLA")
                && !tipo.equals("DOBLE")
                && !tipo.equals("SUITE")) {
            return "ERROR: tipo no valido";
        }

        if (capacidad < 1 || capacidad > 6) {
            return "ERROR: capacidad entre 1 y 6";
        }

        if (precioNoche <= 0) {
            return "ERROR: precio mayor que cero";
        }

        if (buscarHabitacion(numero) != null) {
            return "ERROR: numero repetido";
        }

        Habitacion nueva = new Habitacion(
                numero, tipo, capacidad, precioNoche);

        habitaciones.add(nueva);

        return "Habitacion " + numero + " registrada";
    }

    public String verEstado() {

        if (habitaciones.isEmpty()) {
            return "No hay habitaciones";
        }

        String resultado = "";

        for (Habitacion h : habitaciones) {

            resultado += h.getNumero() + " "
                    + h.getTipo() + " "
                    + h.getEstado();

            if (h.getEstado().equals("DISPONIBLE")) {
                resultado += ", capacidad: " + h.getCapacidad()
                        + ", precio: $" + h.getPrecioNoche();
            }

            resultado += "\n";
        }

        resultado += "\nReservas:\n";

        if (reservas.isEmpty()) {
            resultado += "No hay reservas";
        } else {

            for (Reserva r : reservas) {

                resultado += "Reserva " + r.getConsecutivo()
                        + ": " + r.getNombre()
                        + ", habitacion " + r.getHabitacion().getNumero()
                        + ", total $" + r.getTotal()
                        + ", estado " + r.getEstado()
                        + "\n";
            }
        }

        return resultado;
    }
    // RF2. Reservar - boton "Reservar"
    public String reservar(String documento, String nombre, int personas, int noches, String tipo) {
        return "reservar: sin implementar";
    }
    // RF3. Reportar dano - boton "Reportar dano"
    public String reportarDano(String numero) {
        return "reportarDano: sin implementar";
    }
}
