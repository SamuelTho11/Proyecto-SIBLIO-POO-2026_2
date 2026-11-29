/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.siblio;

import com.mycompany.siblio.excepciones.EjemplarNoDisponibleException;
import com.mycompany.siblio.excepciones.EstadoOperacionException;
import com.mycompany.siblio.excepciones.UsuarioInhabilitadoException;
import com.mycompany.siblio.interfaces.Exportable;
import com.mycompany.siblio.interfaces.Prestable;
import com.mycompany.siblio.modelo.*;
import com.mycompany.siblio.persistencia.GestorMaterialesCSV;
import com.mycompany.siblio.persistencia.GestorPersonasJSON;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
/**
 *
 * @author Samuel
 */
public class SIBLIO {

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        GestorMaterialesCSV gestorCSV = new GestorMaterialesCSV();
        GestorPersonasJSON gestorJSON = new GestorPersonasJSON();
        String rutaMateriales = "datos/materiales.csv";
        String rutaEjemplares = "datos/ejemplares.csv";
        String rutaPersonas = "datos/personas.json";

        List<Material> catalogoMenu = new ArrayList<>();
        List<Persona> personasMenu = new ArrayList<>();

        try {
            boolean hayDatosGuardados = new File(rutaMateriales).exists()
                    && new File(rutaEjemplares).exists()
                    && new File(rutaPersonas).exists();

            if (!hayDatosGuardados) {
                Libro libro = new Libro(1, "Cien años de Soledad", "Gabriel Garcia Marquez", "Sudamericana", 1967, "Novela");
                libro.agregarEjemplar("LIB-997-A", "Estante 2");
                libro.agregarEjemplar("LIB-672-B", "Estante 3");

                Revista revista = new Revista(2, "Investigación y Ciencia", "Varios", "Prensa Científica", 2025, 512, "Mensual");
                revista.agregarEjemplar("REV-101-A", "Hemeroteca 1");

                catalogoMenu.add(libro);
                catalogoMenu.add(revista);

                personasMenu.add(new Usuario(1, "Carlos Mele", "1001", "carlos@gmail.com", "3256704552", "estudiante", 2));
                personasMenu.add(new Bibliotecario(2, "Jose Caicedo", "2002", "luis@gmail.com", "3159238743", "EMP-01", "Auxiliar"));

                gestorCSV.guardarMateriales(catalogoMenu, rutaMateriales);
                gestorCSV.guardarEjemplares(catalogoMenu, rutaEjemplares);
                gestorJSON.guardarPersonas(personasMenu, rutaPersonas);
            } else {
                catalogoMenu = gestorCSV.cargarMateriales(rutaMateriales);
                gestorCSV.cargarEjemplares(catalogoMenu, rutaEjemplares);
                personasMenu = gestorJSON.cargarPersonas(rutaPersonas);
            }
        } catch (IOException ex) {
            System.out.println("Error al guardar o cargar archivos: " + ex.getMessage());
        }

        iniciarMenuScanner(catalogoMenu, personasMenu, gestorCSV, gestorJSON);
        System.out.println("\n=== Ejecución de SIBLIO finalizada ===");
    }

    private static void ejecutarPruebasSistema() {
        try {
            Libro libro = new Libro(1, "Cien años de Soledad", "Gabriel Garcia Marquez", "Sudamericana", 1967, "Novela");
            libro.registrarLibro();
            Ejemplar e1 = libro.agregarEjemplar("LIB-997-A", "Estante 2");
            Ejemplar e2 = libro.agregarEjemplar("LIB-672-B", "Estante 3");

            Revista revista = new Revista(2, "Investigación y Ciencia", "Varios", "Prensa Científica", 2025, 512, "Mensual");
            Ejemplar rev1 = revista.agregarEjemplar("REV-101-A", "Hemeroteca 1");

            List<Material> catalogo = Arrays.asList(libro, revista);
            System.out.println("=== CATÁLOGO DE MATERIALES ===");
            for (Material m : catalogo) {
                System.out.println(m.mostrarFicha() + "\n");
            }

            Usuario carlos = new Usuario(1, "Carlos Mele", "1001", "carlos@gmail.com", "3256704552", "estudiante", 2);
            Bibliotecario jose = new Bibliotecario(2, "Jose Caicedo", "2002", "luis@gmail.com", "3159238743", "EMP-01", "Auxiliar");

            List<Persona> personas = Arrays.asList(carlos, jose);
            System.out.println("=== DIRECTORIO DE PERSONAS ===");
            for (Persona p : personas) {
                System.out.println(p.consultarInfo());
            }

            // Polimorfismo mediante referencias de interfaz (Exportable y Prestable)
            List<Exportable> exportables = Arrays.asList(libro, revista, e1);
            System.out.println("\n=== EXPORTACIÓN POLIMÓRFICA (Interfaz Exportable) ===");
            for (Exportable exp : exportables) {
                System.out.println(exp.toJson());
            }
            Prestable recursoPrestable = libro;
            System.out.println("¿Libro disponible vía interfaz Prestable? " + recursoPrestable.estaDisponible()
                    + " (máx. " + recursoPrestable.getDiasMaximosPrestamo() + " días)");

            Reserva reserva = carlos.reservarMaterial(revista, 5);
            System.out.println("\nReserva #" + reserva.getIdReserva() + " vigente? " + reserva.estaVigente());
            reserva.confirmarReserva();

            Prestamo prestamo = jose.registrarPrestamo(carlos.solicitarPrestamo(e1));
            System.out.println("Préstamo #" + prestamo.getIdPrestamo() + " estado: " + prestamo.getEstado());

            prestamo.setFechaPrestamo(LocalDate.now().minusDays(20));
            prestamo.setFechaDevolucionEsperada(LocalDate.now().minusDays(10));
            jose.registrarDevolucion(prestamo);
            Multa multa = prestamo.getMulta();
            System.out.println("Multa generada: $" + multa.getMonto() + " (" + multa.getEstado() + ")");

            try {
                carlos.solicitarPrestamo(e2, 14);
            } catch (UsuarioInhabilitadoException ex) {
                System.out.println("Bloqueado por multa (" + ex.getNombreUsuario() + "): " + ex.getMessage());
            }

            carlos.pagarMulta(multa);
            Prestamo segundo = jose.registrarPrestamo(carlos.solicitarPrestamo(e2, 14));
            System.out.println("Segundo préstamo (14 días) #" + segundo.getIdPrestamo() + " estado: " + segundo.getEstado());

            probarConcurrenciaPrestamos(jose, rev1);
            probarConcurrenciaDevoluciones(jose, segundo);
            probarConcurrenciaReservas(libro);
        } catch (EjemplarNoDisponibleException | UsuarioInhabilitadoException | EstadoOperacionException ex) {
            System.out.println("Error de operación en SIBLIO: " + ex.getMessage());
        }
    }

    private static void iniciarMenuScanner(List<Material> catalogo, List<Persona> personas,
                                           GestorMaterialesCSV gestorCSV, GestorPersonasJSON gestorJSON) {
        Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
        int opcion = -1;
        while (opcion != 0) {
            limpiarPantalla();
            System.out.println("=== MENÚ SIBLIO ===");
            System.out.println("Materiales cargados: " + catalogo.size() + " | Personas cargadas: " + personas.size());
            System.out.println("1. Ver catálogo de materiales");
            System.out.println("2. Ver directorio de personas");
            System.out.println("3. Registrar nuevo libro");
            System.out.println("4. Registrar nuevo usuario");
            System.out.println("5. Solicitar préstamo");
            System.out.println("6. Ejecutar pruebas de flujo y concurrencia");
            System.out.println("0. Guardar y salir");

            opcion = leerEntero(sc, "Elige una opción: ");
            limpiarPantalla();

            switch (opcion) {
                case 1:
                    for (Material m : catalogo) {
                        System.out.println(m.mostrarFicha() + "\n");
                    }
                    break;
                case 2:
                    for (Persona p : personas) {
                        System.out.println(p.consultarInfo() + "\n");
                    }
                    break;
                case 3:
                    try {
                        int idLibro = leerEntero(sc, "ID del libro: ");
                        System.out.print("Titulo: ");
                        String titulo = sc.nextLine();
                        System.out.print("Autor: ");
                        String autor = sc.nextLine();
                        System.out.print("Editorial: ");
                        String editorial = sc.nextLine();
                        int anio = leerEntero(sc, "Anio de publicacion: ");
                        System.out.print("Categoria: ");
                        String categoria = sc.nextLine();

                        Libro nuevoLibro = new Libro(idLibro, titulo, autor, editorial, anio, categoria);
                        nuevoLibro.registrarLibro();

                        System.out.print("Codigo de inventario del primer ejemplar (ej. LIB-001): ");
                        String codEj = sc.nextLine();
                        System.out.print("Ubicacion (ej. Estante 1): ");
                        String ubiEj = sc.nextLine();
                        nuevoLibro.agregarEjemplar(codEj, ubiEj);

                        catalogo.add(nuevoLibro);
                        System.out.println("Libro agregado al catalogo correctamente.");
                    } catch (EstadoOperacionException | IllegalArgumentException | IllegalStateException ex) {
                        System.out.println("No se pudo registrar el libro: " + ex.getMessage());
                    }
                    break;
                case 4:
                    try {
                        int idUser = leerEntero(sc, "ID del usuario: ");
                        System.out.print("Nombre completo: ");
                        String nombre = sc.nextLine();
                        System.out.print("Documento de identidad: ");
                        String doc = sc.nextLine();
                        System.out.print("Correo: ");
                        String correo = sc.nextLine();
                        System.out.print("Telefono: ");
                        String tel = sc.nextLine();
                        System.out.print("Tipo de usuario (estudiante/docente): ");
                        String tipo = sc.nextLine();
                        int limite = leerEntero(sc, "Limite de prestamos: ");

                        Usuario nuevoUsuario = new Usuario(idUser, nombre, doc, correo, tel, tipo, limite);
                        personas.add(nuevoUsuario);
                        System.out.println("Usuario registrado correctamente.");
                    } catch (IllegalArgumentException ex) {
                        System.out.println("No se pudo registrar el usuario: " + ex.getMessage());
                    }
                    break;
                case 5:
                    try {
                        int idUsuario = leerEntero(sc, "ID del usuario: ");
                        int idMaterial = leerEntero(sc, "ID del libro o revista: ");

                        Usuario usuario = null;
                        Bibliotecario biblio = null;
                        for (Persona p : personas) {
                            if (p instanceof Usuario && p.getId() == idUsuario) {
                                usuario = (Usuario) p;
                            }
                            if (p instanceof Bibliotecario && biblio == null) {
                                biblio = (Bibliotecario) p;
                            }
                        }

                        if (usuario == null) {
                            System.out.println("No se encontro un usuario con ese ID.");
                            break;
                        }
                        if (biblio == null) {
                            System.out.println("No hay un bibliotecario registrado para aprobar el prestamo.");
                            break;
                        }

                        Material materialBuscado = null;
                        for (Material m : catalogo) {
                            if (m.getIdMaterial() == idMaterial) {
                                materialBuscado = m;
                            }
                        }
                        if (materialBuscado == null) {
                            System.out.println("No se encontro un material con ese ID.");
                            break;
                        }

                        Ejemplar ejemplar = null;
                        for (Ejemplar e : materialBuscado.getEjemplares()) {
                            if (ejemplar == null && e.consultarDisponibilidad()) {
                                ejemplar = e;
                            }
                        }
                        if (ejemplar == null) {
                            System.out.println("No hay ejemplares disponibles de ese material.");
                            break;
                        }

                        Prestamo prestamo = biblio.registrarPrestamo(usuario.solicitarPrestamo(ejemplar));
                        System.out.println("Prestamo #" + prestamo.getIdPrestamo() + " registrado para "
                                + usuario.getNombre() + " sobre " + ejemplar.getCodigoInventario() + ".");
                    } catch (EjemplarNoDisponibleException | UsuarioInhabilitadoException
                            | EstadoOperacionException | IllegalArgumentException ex) {
                        System.out.println("No se pudo registrar el prestamo: " + ex.getMessage());
                    }
                    break;

                case 6:
                    ejecutarPruebasSistema();
                    break;
                case 0:
                    try {
                        gestorCSV.guardarMateriales(catalogo, "datos/materiales.csv");
                        gestorCSV.guardarEjemplares(catalogo, "datos/ejemplares.csv");
                        gestorJSON.guardarPersonas(personas, "datos/personas.json");
                        System.out.println("Datos guardados correctamente.");
                    } catch (IOException ex) {
                        System.out.println("Error al guardar: " + ex.getMessage());
                    }
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
            if (opcion != 0) {
                System.out.print("\nPresiona Enter para volver al menú...");
                if (sc.hasNextLine()) {
                    sc.nextLine();
                }
            }
        }
    }

    private static void limpiarPantalla() {
        try {
            if (System.getProperty("os.name").toLowerCase().contains("windows") && System.console() != null) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
                return;
            }
        } catch (Exception ignored) {
        }
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
    
    private static int leerEntero(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException ex) {
                System.out.println("Entrada invalida. Por favor ingresa un numero entero.");
            }
        }
    }
    private static void probarConcurrenciaPrestamos(Bibliotecario bibliotecario, Ejemplar ejemplarCompartido) {
        System.out.println("\n=== PRUEBA DE CONCURRENCIA (ExecutorService) ===");
        Usuario u1 = new Usuario(3, "Ana Perez", "1003", "ana@gmail.com", "3001112233", "estudiante", 2);
        Usuario u2 = new Usuario(4, "Luis Gomez", "1004", "luisg@gmail.com", "3004445566", "docente", 2);
        Usuario u3 = new Usuario(5, "Maria Diaz", "1005", "maria@gmail.com", "3007778899", "estudiante", 2);

        List<Usuario> solicitantes = Arrays.asList(u1, u2, u3);
        ExecutorService executor = Executors.newFixedThreadPool(3);

        for (Usuario u : solicitantes) {
            executor.execute(() -> {
                String hilo = Thread.currentThread().getName();
                try {
                    Prestamo p = bibliotecario.registrarPrestamo(u.solicitarPrestamo(ejemplarCompartido));
                    System.out.println("[" + hilo + "] Préstamo #" + p.getIdPrestamo() + " aprobado para " + u.getNombre()
                            + " sobre " + ejemplarCompartido.getCodigoInventario());
                } catch (EjemplarNoDisponibleException ex) {
                    System.out.println("[" + hilo + "] Ejemplar ocupado (" + ex.getCodigoInventario() + ") para " + u.getNombre());
                } catch(UsuarioInhabilitadoException | EstadoOperacionException | IllegalArgumentException ex) {
                    System.out.println("[" + hilo + "] Solicitud rechazada para "+ u.getNombre() + ": " + ex.getMessage());
                }
            });
        }

        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException ex) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    private static void probarConcurrenciaDevoluciones(Bibliotecario bibliotecario,Prestamo prestamo){
        System.out.println("\n=== PRUEBA DE CONCURRENCIA: DEVOLUCIONES ===");
        ExecutorService executor = Executors.newFixedThreadPool(3);
        for (int i = 1; i <= 3; i++){
            final int intento = i;
            executor.execute(()-> {
                String hilo = Thread.currentThread().getName();
                try{
                    bibliotecario.registrarDevolucion(prestamo);
                    System.out.println("[" + hilo + "] Intento #" + intento + ": Devolución registrada. Estado: " + prestamo.getEstado());
                } catch(EstadoOperacionException | IllegalArgumentException ex){
                    System.out.println("[" + hilo + "] Intento #" + intento+ " rechazado: " + ex.getMessage());
                }
            });
        }
        executor.shutdown();
        try{
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)){
                executor.shutdownNow();
            }
        }catch(InterruptedException ex){
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    
    private static void probarConcurrenciaReservas(Material material) {
        System.out.println("\n=== PRUEBA DE CONCURRENCIA: RESERVAS ===");
        Usuario u1 = new Usuario(6, "Sofia Ruiz", "1006", "sofia@gmail.com", "3011112233", "estudiante", 2);
        Usuario u2 = new Usuario(7, "Mateo Lara", "1007", "mateo@gmail.com","3014445566", "docente", 2);
        Usuario u3 = new Usuario(8, "Laura Vega", "1008", "laura@gmail.com", "3017778899", "estudiante", 2);
        List<Usuario> usuarios = Arrays.asList(u1, u2, u3);
        ExecutorService executor = Executors.newFixedThreadPool(3);
        
        for (Usuario u : usuarios) {
            executor.execute(()-> {
                String hilo = Thread.currentThread().getName();
                try {
                    Reserva r = u.reservarMaterial(material, 4);
                    System.out.println("[" + hilo + "] Reserva #" + r.getIdReserva() + " creada para " + u.getNombre()+ " sobre " + material.getTitulo());
                } catch(UsuarioInhabilitadoException | IllegalArgumentException ex){
                    System.out.println("[" + hilo + "] Reserva rechazada para "+ u.getNombre() + ": " + ex.getMessage());
                }
            });
        }
        executor.shutdown();
        try{
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        }catch( InterruptedException ex){
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
