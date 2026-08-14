import exceptions.VueloLlenoException;
import models.EstadoVuelo;
import models.Pasajero;
import models.Persona;
import models.Vuelo;
import services.SistemaVuelos;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static Scanner scanner = new Scanner(System.in);
    private static SistemaVuelos sistema = new SistemaVuelos();

    public static void main(String[] args) {
        sistema.cargarDatosIniciales();
        mostrarPolimorfismo();

        boolean salir = false;

        while (!salir) {
            mostrarMenu();
            int opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {
                case 1:
                    registrarAeropuerto();
                    break;
                case 2:
                    registrarPasajero();
                    break;
                case 3:
                    registrarVuelo();
                    break;
                case 4:
                    listarVuelos();
                    break;
                case 5:
                    buscarVuelosPorDestino();
                    break;
                case 6:
                    reservarVuelo();
                    break;
                case 7:
                    verPasajerosDeVuelo();
                    break;
                case 8:
                    cambiarEstadoVuelo();
                    break;
                case 9:
                    verEstadisticas();
                    break;
                case 10:
                    salir = true;
                    System.out.println("Saliendo del sistema. ¡Hasta pronto!");
                    break;
                case 11:
                    consultarRutasDisponibles();
                    break;
                default:
                    System.out.println("Opción inválida. Intente nuevamente.");
            }
        }

        scanner.close();
    }

    // ---------------------------------------------------------
    // MENÚ
    // ---------------------------------------------------------

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("==================================");
        System.out.println("SISTEMA AEROPUERTO JAVA");
        System.out.println("==================================");
        System.out.println("1. Registrar aeropuerto");
        System.out.println("2. Registrar pasajero");
        System.out.println("3. Registrar vuelo");
        System.out.println("4. Listar vuelos");
        System.out.println("5. Buscar vuelos por destino");
        System.out.println("6. Reservar vuelo");
        System.out.println("7. Ver pasajeros de un vuelo");
        System.out.println("8. Cambiar estado de vuelo");
        System.out.println("9. Ver estadísticas");
        System.out.println("10. Salir");
        System.out.println("11.Consultar rutas disponibles");
        System.out.println();
    }

    // ---------------------------------------------------------
    // OPCIÓN 1
    // ---------------------------------------------------------

    private static void registrarAeropuerto() {
        System.out.println("\n--- Registrar aeropuerto ---");
        System.out.print("Código: ");
        String codigo = scanner.nextLine().trim();
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Ciudad: ");
        String ciudad = scanner.nextLine().trim();
        System.out.print("País: ");
        String pais = scanner.nextLine().trim();

        boolean registrado = sistema.registrarAeropuerto(codigo, nombre, ciudad, pais);

        if (registrado) {
            System.out.println("Aeropuerto registrado correctamente.");
        } else {
            System.out.println("Ya existe un aeropuerto con ese código.");
        }
    }

    // ---------------------------------------------------------
    // OPCIÓN 2
    // ---------------------------------------------------------

    private static void registrarPasajero() {
        System.out.println("\n--- Registrar pasajero ---");
        System.out.print("Documento: ");
        String documento = scanner.nextLine().trim();
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine().trim();
        int edad = leerEntero("Edad: ");

        String error = sistema.registrarPasajero(documento, nombre, edad);

        if (error == null) {
            System.out.println("Pasajero registrado correctamente.");
        } else {
            System.out.println(error);
        }
    }

    // ---------------------------------------------------------
    // OPCIÓN 3
    // ---------------------------------------------------------

    private static void registrarVuelo() {
        System.out.println("\n--- Registrar vuelo ---");
        System.out.print("Código del vuelo: ");
        String codigo = scanner.nextLine().trim();
        System.out.print("Código aeropuerto origen: ");
        String origen = scanner.nextLine().trim();
        System.out.print("Código aeropuerto destino: ");
        String destino = scanner.nextLine().trim();
        int capacidad = leerEntero("Capacidad máxima: ");

        String error = sistema.registrarVuelo(codigo, origen, destino, capacidad);

        if (error == null) {
            System.out.println("Vuelo registrado correctamente.");
        } else {
            System.out.println(error);
        }
    }

    // ---------------------------------------------------------
    // OPCIÓN 4
    // ---------------------------------------------------------

    private static void listarVuelos() {
        System.out.println("\n=== VUELOS REGISTRADOS ===");
        List<Vuelo> vuelos = sistema.listarVuelos();

        if (vuelos.isEmpty()) {
            System.out.println("No hay vuelos registrados.");
            return;
        }

        for (Vuelo v : vuelos) {
            System.out.println(v);
        }
        System.out.println("--------------------------------");
    }

    // ---------------------------------------------------------
    // OPCIÓN 5
    // ---------------------------------------------------------

    private static void buscarVuelosPorDestino() {
        System.out.print("\nIngrese destino: ");
        String ciudad = scanner.nextLine();

        List<Vuelo> resultados = sistema.buscarVuelosPorDestino(ciudad);

        System.out.println("\nResultados encontrados:");

        if (resultados.isEmpty()) {
            System.out.println("No se encontraron vuelos hacia ese destino.");
            return;
        }

        for (Vuelo v : resultados) {
            System.out.println();
            System.out.println(v.getCodigo());
            System.out.println(v.getOrigen().getCiudad() + " -> " + v.getDestino().getCiudad());
            System.out.println("Estado: " + v.getEstado());
        }
    }

    // ---------------------------------------------------------
    // OPCIÓN 6
    // ---------------------------------------------------------

    private static void reservarVuelo() {
        System.out.println("\n--- Reservar vuelo ---");
        System.out.print("Documento del pasajero: ");
        String documento = scanner.nextLine().trim();
        System.out.print("Código del vuelo: ");
        String codigoVuelo = scanner.nextLine().trim();

        try {
            sistema.reservarVuelo(documento, codigoVuelo);
            System.out.println("Reserva realizada correctamente.");
        } catch (VueloLlenoException e) {
            System.out.println(e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    // ---------------------------------------------------------
    // OPCIÓN 7
    // ---------------------------------------------------------

    private static void verPasajerosDeVuelo() {
        System.out.print("\nCódigo del vuelo: ");
        String codigoVuelo = scanner.nextLine().trim();

        List<Pasajero> pasajeros = sistema.verPasajerosDeVuelo(codigoVuelo);

        if (pasajeros == null) {
            System.out.println("El vuelo no existe.");
            return;
        }

        System.out.println("\n=== PASAJEROS DEL VUELO " + codigoVuelo + " ===");

        if (pasajeros.isEmpty()) {
            System.out.println("Este vuelo aún no tiene pasajeros registrados.");
            return;
        }

        for (Pasajero p : pasajeros) {
            System.out.println(p);
        }
    }

    // ---------------------------------------------------------
    // OPCIÓN 8
    // ---------------------------------------------------------

    private static void cambiarEstadoVuelo() {
        System.out.println("\n--- Cambiar estado de vuelo ---");
        System.out.print("Código del vuelo: ");
        String codigoVuelo = scanner.nextLine().trim();

        if (sistema.buscarVueloPorCodigo(codigoVuelo) == null) {
            System.out.println("El vuelo no existe.");
            return;
        }

        System.out.println("Nuevo estado:");
        System.out.println("1. PROGRAMADO");
        System.out.println("2. ABORDANDO");
        System.out.println("3. EN_VUELO");
        System.out.println("4. FINALIZADO");
        System.out.println("5. CANCELADO");

        int opcion = leerEntero("Opción: ");
        EstadoVuelo nuevoEstado;

        switch (opcion) {
            case 1:
                nuevoEstado = EstadoVuelo.PROGRAMADO;
                break;
            case 2:
                nuevoEstado = EstadoVuelo.ABORDANDO;
                break;
            case 3:
                nuevoEstado = EstadoVuelo.EN_VUELO;
                break;
            case 4:
                nuevoEstado = EstadoVuelo.FINALIZADO;
                break;
            case 5:
                nuevoEstado = EstadoVuelo.CANCELADO;
                break;
            default:
                System.out.println("Opción inválida.");
                return;
        }

        sistema.cambiarEstadoVuelo(codigoVuelo, nuevoEstado);
        System.out.println("Estado actualizado correctamente.");
    }

    // ---------------------------------------------------------
    // OPCIÓN 9
    // ---------------------------------------------------------

    private static void verEstadisticas() {
        System.out.println("\n========= ESTADÍSTICAS =========");
        System.out.println("Aeropuertos registrados: " + sistema.listarAeropuertos().size());
        System.out.println("Vuelos registrados: " + sistema.listarVuelos().size());
        System.out.println("Pasajeros registrados: " + contarPasajerosRegistrados());
        System.out.println("Vuelos programados: " + sistema.contarVuelosPorEstado(EstadoVuelo.PROGRAMADO));
        System.out.println("Vuelos abordando: " + sistema.contarVuelosPorEstado(EstadoVuelo.ABORDANDO));
        System.out.println("Vuelos en vuelo: " + sistema.contarVuelosPorEstado(EstadoVuelo.EN_VUELO));
        System.out.println("Vuelos finalizados: " + sistema.contarVuelosPorEstado(EstadoVuelo.FINALIZADO));
        System.out.println("Vuelos cancelados: " + sistema.contarVuelosPorEstado(EstadoVuelo.CANCELADO));

        System.out.println();
        System.out.println("Total reservas realizadas: " + sistema.getTotalReservasRealizadas());

        Vuelo mayorOcupacion = sistema.obtenerVueloMayorOcupacion();
        if (mayorOcupacion != null) {
            System.out.println();
            System.out.println("Vuelo con mayor ocupación:");
            System.out.println(mayorOcupacion.getCodigo() + " - "
                    + mayorOcupacion.getOrigen().getCiudad() + " -> "
                    + mayorOcupacion.getDestino().getCiudad());
            System.out.println(mayorOcupacion.getPasajeros().size() + " / "
                    + mayorOcupacion.getCapacidad() + " pasajeros");
        }

        System.out.println();
        System.out.println("Destinos disponibles:");
        for (String ciudad : sistema.obtenerDestinosDisponibles()) {
            System.out.println(ciudad);
        }

        System.out.println();
        System.out.println("=== VUELOS POR DESTINO ===");
        Map<String, Integer> vuelosPorDestino = sistema.obtenerVuelosPorDestino();
        for (Map.Entry<String, Integer> entrada : vuelosPorDestino.entrySet()) {
            System.out.println(entrada.getKey() + ": " + entrada.getValue());
        }
    }

    private static int contarPasajerosRegistrados() {
        int contador = 0;
        for (Persona p : sistema.getPersonas()) {
            if (p instanceof Pasajero) {
                contador++;
            }
        }
        return contador;
    }

    // ---------------------------------------------------------
    // RETO ADICIONAL: rutas y ocupación
    // ---------------------------------------------------------

    private static void consultarRutasDisponibles() {
        System.out.println("\n--- Consultar rutas disponibles ---");
        System.out.print("Ciudad origen: ");
        String origen = scanner.nextLine();
        System.out.print("Ciudad destino: ");
        String destino = scanner.nextLine();

        List<Vuelo> resultados = sistema.consultarRutas(origen, destino);

        System.out.println();
        System.out.println("Vuelos " + origen + " -> " + destino);

        if (resultados.isEmpty()) {
            System.out.println("No se encontraron vuelos para esa ruta.");
            return;
        }

        for (Vuelo v : resultados) {
            int disponibles = v.getCapacidad() - v.getPasajeros().size();
            System.out.println();
            System.out.println(v.getCodigo());
            System.out.println("Estado: " + v.getEstado());
            System.out.println("Disponibles: " + disponibles + " asientos");
            System.out.printf("Ocupación: %d / %d%n", v.getPasajeros().size(), v.getCapacidad());
            System.out.printf("Porcentaje: %.1f%%%n", v.porcentajeOcupacion());
        }
    }

    // ---------------------------------------------------------
    // POLIMORFISMO (demostración con datos precargados)
    // ---------------------------------------------------------

    private static void mostrarPolimorfismo() {
        System.out.println("=== DEMOSTRACIÓN DE POLIMORFISMO (Persona) ===");
        for (Persona persona : sistema.getPersonas()) {
            System.out.println(persona.obtenerDescripcion());
        }
    }

    // ---------------------------------------------------------
    // UTILIDAD
    // ---------------------------------------------------------

    private static int leerEntero(String mensaje) {
        System.out.print(mensaje);
        while (!scanner.hasNextInt()) {
            System.out.println("Por favor ingrese un número válido.");
            System.out.print(mensaje);
            scanner.next();
        }
        int valor = scanner.nextInt();
        scanner.nextLine();
        return valor;
    }
}
