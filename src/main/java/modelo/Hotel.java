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
    private Habitacion buscarHabitacionDisponible(
            String tipo, int personas) {
        Habitacion mejor = null;
        for (Habitacion h : habitaciones) {
            if (h.getTipo().equals(tipo)
                    && h.getEstado().equals("DISPONIBLE")
                    && h.getCapacidad() >= personas) {
                if (mejor == null
                        || h.getPrecioNoche() < mejor.getPrecioNoche()) {
                    mejor = h;
                }
            }
        }
        return mejor;
    }
    private Reserva buscarReservaVigente(String documento) {
        for (Reserva r : reservas) {
            if (r.getDocumento().equals(documento)
                    && (r.getEstado().equals("ACTIVA")
                    || r.getEstado().equals("REASIGNADA"))) {
                return r;
            }
        }
        return null;
    }
    private Reserva buscarReservaPorHabitacion(Habitacion habitacion) {

        for (Reserva r : reservas) {

            if (r.getHabitacion() == habitacion
                    && (r.getEstado().equals("ACTIVA")
                    || r.getEstado().equals("REASIGNADA"))) {

                return r;
            }
        }
        return null;
    }
    private ArrayList<String> obtenerTiposSuperiores(String tipo) {
        ArrayList<String> tipos = new ArrayList<>();

        if (tipo.equals("SENCILLA")) {
            tipos.add("SENCILLA");
            tipos.add("DOBLE");
            tipos.add("SUITE");
        }

        if (tipo.equals("DOBLE")) {
            tipos.add("DOBLE");
            tipos.add("SUITE");
        }

        if (tipo.equals("SUITE")) {
            tipos.add("SUITE");
        }

        return tipos;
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
    public String reservar(String documento, String nombre,
            int personas, int noches, String tipo) {

        documento = documento.trim();
        nombre = nombre.trim();
        tipo = tipo.trim().toUpperCase();

        if (documento.isEmpty() || nombre.isEmpty()) {
            return "ERROR: documento y nombre obligatorios";
        }

        if (personas <= 0) {
            return "ERROR: personas mayor que cero";
        }

        if (noches < 1 || noches > 30) {
            return "ERROR: noches entre 1 y 30";
        }

        if (!tipo.equals("SENCILLA")
                && !tipo.equals("DOBLE")
                && !tipo.equals("SUITE")) {
            return "ERROR: tipo no valido";
        }

        Reserva existente = buscarReservaVigente(documento);

        if (existente != null) {
            return "ERROR: ya tiene la reserva "
                    + existente.getConsecutivo() + " vigente";
        }

        boolean existeTipo = false;

        for (Habitacion h : habitaciones) {

            if (h.getTipo().equals(tipo)
                    && h.getCapacidad() >= personas) {
                existeTipo = true;
                break;
            }
        }

        if (!existeTipo) {
            return "ERROR: no hay " + tipo.toLowerCase()
                    + " para " + personas + " personas";
        }

        Habitacion mejor = buscarHabitacionDisponible(tipo, personas);

        if (mejor == null) {
            return "ERROR: no hay " + tipo.toLowerCase()
                    + " disponible";
        }

        double total = mejor.getPrecioNoche() * noches;

        consecutivo++;

        Reserva nueva = new Reserva(
                consecutivo,
                documento,
                nombre,
                personas,
                noches,
                mejor,
                total
        );

        reservas.add(nueva);
        mejor.setEstado("OCUPADA");

        return "Reserva " + consecutivo + " en la "
                + mejor.getNumero() + ", total $" + total;
    }
    // RF3. Reportar dano - boton "Reportar dano"
     public String reportarDano(String numero) {

        numero = numero.trim();

        Habitacion afectada = buscarHabitacion(numero);

        if (afectada == null) {
            return "ERROR: no existe";
        }

        if (afectada.getEstado().equals("MANTENIMIENTO")) {
            return "ERROR: ya esta en mantenimiento";
        }

        if (afectada.getEstado().equals("DISPONIBLE")) {

            afectada.setEstado("MANTENIMIENTO");

            return "Habitacion " + numero
                    + " pasa a mantenimiento. Estaba disponible";
        }

        Reserva reserva = buscarReservaPorHabitacion(afectada);

        afectada.setEstado("MANTENIMIENTO");

        if (reserva == null) {
            return "ERROR: no se encontro la reserva de la habitacion";
        }

        ArrayList<String> tipos = obtenerTiposSuperiores(
                afectada.getTipo());

        Habitacion nueva = null;

        for (String tipo : tipos) {

            nueva = buscarHabitacionDisponible(tipo, reserva.getPersonas());

            if (nueva != null) {
                break;
            }
        }

        if (nueva != null) {

            nueva.setEstado("OCUPADA");

            reserva.setHabitacion(nueva);
            reserva.setEstado("REASIGNADA");

            return reserva.getNombre()
                    + ": REASIGNADA a la " + nueva.getNumero()
                    + " (" + nueva.getTipo() + "), total sigue en $"
                    + reserva.getTotal();
        }

        reserva.setEstado("CANCELADA");

        return reserva.getNombre()
                + ": CANCELADA, devolver $" + reserva.getTotal();
    }
}
