package services;

import exceptions.VueloLlenoException;
import models.Aeropuerto;
import models.EstadoVuelo;
import models.Pasajero;
import models.Persona;
import models.Piloto;
import models.Vuelo;
import repositories.Repositorio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SistemaVuelos {

    private Repositorio<Aeropuerto> aeropuertos = new Repositorio<>();
    private Repositorio<Pasajero> pasajeros = new Repositorio<>();
    private Repositorio<Vuelo> vuelos = new Repositorio<>();
    private List<Piloto> pilotos = new ArrayList<>();
    private List<Persona> personas = new ArrayList<>();

    private int totalReservasRealizadas = 0;

    // ---------------------------------------------------------
    // AEROPUERTOS
    // ---------------------------------------------------------

    public boolean registrarAeropuerto(String codigo, String nombre, String ciudad, String pais) {
        if (buscarAeropuertoPorCodigo(codigo) != null) {
            return false;
        }
        aeropuertos.agregar(new Aeropuerto(codigo, nombre, ciudad, pais));
        return true;
    }

    public Aeropuerto buscarAeropuertoPorCodigo(String codigo) {
        for (Aeropuerto a : aeropuertos.obtenerTodos()) {
            if (a.getCodigo().equalsIgnoreCase(codigo)) {
                return a;
            }
        }
        return null;
    }

    public List<Aeropuerto> listarAeropuertos() {
        return aeropuertos.obtenerTodos();
    }

    // ---------------------------------------------------------
    // PASAJEROS
    // ---------------------------------------------------------

    public String registrarPasajero(String documento, String nombre, int edad) {
        if (buscarPasajeroPorDocumento(documento) != null) {
            return "Ya existe un pasajero registrado con ese documento.";
        }
        if (edad <= 0) {
            return "La edad debe ser mayor que 0.";
        }
        Pasajero nuevo = new Pasajero(documento, nombre, edad);
        pasajeros.agregar(nuevo);
        personas.add(nuevo);
        return null;
    }

    public Pasajero buscarPasajeroPorDocumento(String documento) {
        for (Pasajero p : pasajeros.obtenerTodos()) {
            if (p.getDocumento().equalsIgnoreCase(documento)) {
                return p;
            }
        }
        return null;
    }

    // ---------------------------------------------------------
    // PILOTOS (soporte para polimorfismo)
    // ---------------------------------------------------------

    public void registrarPiloto(String documento, String nombre, String licencia, int horasVuelo) {
        Piloto nuevo = new Piloto(documento, nombre, licencia, horasVuelo);
        pilotos.add(nuevo);
        personas.add(nuevo);
    }

    public List<Persona> getPersonas() {
        return personas;
    }

    // ---------------------------------------------------------
    // VUELOS
    // ---------------------------------------------------------

    public String registrarVuelo(String codigo, String codOrigen, String codDestino, int capacidad) {
        Aeropuerto origen = buscarAeropuertoPorCodigo(codOrigen);
        Aeropuerto destino = buscarAeropuertoPorCodigo(codDestino);

        if (origen == null) {
            return "El aeropuerto de origen no existe.";
        }
        if (destino == null) {
            return "El aeropuerto de destino no existe.";
        }
        if (codOrigen.equalsIgnoreCase(codDestino)) {
            return "El origen y el destino deben ser diferentes.";
        }
        if (buscarVueloPorCodigo(codigo) != null) {
            return "Ya existe un vuelo con ese código.";
        }

        vuelos.agregar(new Vuelo(codigo, origen, destino, capacidad));
        return null;
    }

    public Vuelo buscarVueloPorCodigo(String codigo) {
        for (Vuelo v : vuelos.obtenerTodos()) {
            if (v.getCodigo().equalsIgnoreCase(codigo)) {
                return v;
            }
        }
        return null;
    }

    public List<Vuelo> listarVuelos() {
        return vuelos.obtenerTodos();
    }

    public List<Vuelo> buscarVuelosPorDestino(String ciudad) {
        List<Vuelo> resultado = new ArrayList<>();
        String busqueda = ciudad.toLowerCase().trim();

        for (Vuelo v : vuelos.obtenerTodos()) {
            String ciudadDestino = v.getDestino().getCiudad().toLowerCase().trim();
            if (ciudadDestino.contains(busqueda)) {
                resultado.add(v);
            }
        }
        return resultado;
    }

    public List<Vuelo> consultarRutas(String ciudadOrigen, String ciudadDestino) {
        List<Vuelo> resultado = new ArrayList<>();
        String origenBusqueda = ciudadOrigen.toLowerCase().trim();
        String destinoBusqueda = ciudadDestino.toLowerCase().trim();

        for (Vuelo v : vuelos.obtenerTodos()) {
            String origenVuelo = v.getOrigen().getCiudad().toLowerCase().trim();
            String destinoVuelo = v.getDestino().getCiudad().toLowerCase().trim();
            if (origenVuelo.contains(origenBusqueda) && destinoVuelo.contains(destinoBusqueda)) {
                resultado.add(v);
            }
        }
        return resultado;
    }

    // ---------------------------------------------------------
    // RESERVAS
    // ---------------------------------------------------------

    public void reservarVuelo(String documento, String codigoVuelo) throws VueloLlenoException {
        Pasajero pasajero = buscarPasajeroPorDocumento(documento);
        if (pasajero == null) {
            throw new IllegalArgumentException("El pasajero no existe.");
        }

        Vuelo vuelo = buscarVueloPorCodigo(codigoVuelo);
        if (vuelo == null) {
            throw new IllegalArgumentException("El vuelo no existe.");
        }

        if (vuelo.getEstado() != EstadoVuelo.PROGRAMADO) {
            throw new IllegalArgumentException("El vuelo no está en estado PROGRAMADO.");
        }

        if (vuelo.pasajeroYaRegistrado(documento)) {
            throw new IllegalArgumentException("El pasajero ya está registrado en este vuelo.");
        }

        if (!vuelo.tieneCupoDisponible()) {
            throw new VueloLlenoException("No existen asientos disponibles.");
        }

        vuelo.getPasajeros().add(pasajero);
        totalReservasRealizadas++;
    }

    public List<Pasajero> verPasajerosDeVuelo(String codigoVuelo) {
        Vuelo vuelo = buscarVueloPorCodigo(codigoVuelo);
        if (vuelo == null) {
            return null;
        }
        return vuelo.getPasajeros();
    }

    // ---------------------------------------------------------
    // ESTADO DE VUELO
    // ---------------------------------------------------------

    public boolean cambiarEstadoVuelo(String codigoVuelo, EstadoVuelo nuevoEstado) {
        Vuelo vuelo = buscarVueloPorCodigo(codigoVuelo);
        if (vuelo == null) {
            return false;
        }
        vuelo.setEstado(nuevoEstado);
        return true;
    }

    // ---------------------------------------------------------
    // SET Y MAP
    // ---------------------------------------------------------

    public Set<String> obtenerDestinosDisponibles() {
        Set<String> ciudadesDestino = new HashSet<>();
        for (Vuelo v : vuelos.obtenerTodos()) {
            ciudadesDestino.add(v.getDestino().getCiudad());
        }
        return ciudadesDestino;
    }

    public Map<String, Integer> obtenerVuelosPorDestino() {
        Map<String, Integer> vuelosPorDestino = new HashMap<>();
        for (Vuelo v : vuelos.obtenerTodos()) {
            String ciudad = v.getDestino().getCiudad();
            vuelosPorDestino.put(ciudad, vuelosPorDestino.getOrDefault(ciudad, 0) + 1);
        }
        return vuelosPorDestino;
    }

    // ---------------------------------------------------------
    // ESTADÍSTICAS
    // ---------------------------------------------------------

    public int contarVuelosPorEstado(EstadoVuelo estado) {
        int contador = 0;
        for (Vuelo v : vuelos.obtenerTodos()) {
            if (v.getEstado() == estado) {
                contador++;
            }
        }
        return contador;
    }

    public int getTotalReservasRealizadas() {
        return totalReservasRealizadas;
    }

    public Vuelo obtenerVueloMayorOcupacion() {
        Vuelo mayor = null;
        for (Vuelo v : vuelos.obtenerTodos()) {
            if (mayor == null || v.getPasajeros().size() > mayor.getPasajeros().size()) {
                mayor = v;
            }
        }
        return mayor;
    }

    // ---------------------------------------------------------
    // DATOS INICIALES
    // ---------------------------------------------------------

    public void cargarDatosIniciales() {
        registrarAeropuerto("BOG", "El Dorado", "Bogotá", "Colombia");
        registrarAeropuerto("MDE", "José María Córdova", "Medellín", "Colombia");
        registrarAeropuerto("CLO", "Alfonso Bonilla Aragón", "Cali", "Colombia");
        registrarAeropuerto("CTG", "Rafael Núñez", "Cartagena", "Colombia");
        registrarAeropuerto("PSO", "Antonio Nariño", "Pasto", "Colombia");

        registrarVuelo("AV101", "BOG", "MDE", 180);
        registrarVuelo("AV202", "BOG", "CTG", 150);
        registrarVuelo("AV303", "MDE", "CLO", 160);
        registrarVuelo("AV404", "CLO", "BOG", 140);
        registrarVuelo("AV505", "BOG", "PSO", 90);

        registrarPasajero("1001", "Laura Gómez", 25);
        registrarPasajero("1002", "Andrés Martínez", 32);
        registrarPasajero("1003", "Carolina Díaz", 28);
        registrarPasajero("1004", "Daniel Torres", 41);

        registrarPiloto("2001", "Carlos Rodríguez", "LIC-3321", 2500);
        registrarPiloto("2002", "María Fernanda Ruiz", "LIC-4410", 1800);
    }
}
