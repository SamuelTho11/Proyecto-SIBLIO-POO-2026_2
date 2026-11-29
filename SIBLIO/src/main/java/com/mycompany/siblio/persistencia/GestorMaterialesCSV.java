package com.mycompany.siblio.persistencia;

import com.mycompany.siblio.modelo.Ejemplar;
import com.mycompany.siblio.modelo.EstadoEjemplar;
import com.mycompany.siblio.modelo.Libro;
import com.mycompany.siblio.modelo.Material;
import com.mycompany.siblio.modelo.Revista;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona la lectura y escritura de materiales (Libro y Revista) y sus ejemplares en formato CSV.
 */
public class GestorMaterialesCSV {

    private static final String ENCABEZADO_MATERIALES =
            "tipo,id,titulo,autor,editorial,anioPublicacion,detalle1,detalle2";
    private static final String ENCABEZADO_EJEMPLARES =
            "idMaterial,codigoInventario,ubicacion,estado";

    public void guardarMateriales(List<Material> materiales, String rutaArchivo) throws IOException {
        Path path = Paths.get(rutaArchivo);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            bw.write(ENCABEZADO_MATERIALES);
            bw.newLine();
            for (Material m : materiales) {
                if (m instanceof Libro libro) {
                    bw.write(String.join(",",
                            "LIBRO",
                            String.valueOf(libro.getIdMaterial()),
                            escaparCSV(libro.getTitulo()),
                            escaparCSV(libro.getAutor()),
                            escaparCSV(libro.getEditorial()),
                            String.valueOf(libro.getAnioPublicacion()),
                            escaparCSV(libro.getCategoria()),
                            ""
                    ));
                    bw.newLine();
                } else if (m instanceof Revista revista) {
                    bw.write(String.join(",",
                            "REVISTA",
                            String.valueOf(revista.getIdMaterial()),
                            escaparCSV(revista.getTitulo()),
                            escaparCSV(revista.getAutor()),
                            escaparCSV(revista.getEditorial()),
                            String.valueOf(revista.getAnioPublicacion()),
                            String.valueOf(revista.getNumeroEdicion()),
                            escaparCSV(revista.getPeriodicidad())
                    ));
                    bw.newLine();
                }
            }
        }
    }

    public List<Material> cargarMateriales(String rutaArchivo) throws IOException {
        List<Material> materiales = new ArrayList<>();
        Path path = Paths.get(rutaArchivo);
        if (!Files.exists(path)) {
            return materiales;
        }

        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String linea = br.readLine(); // Saltar encabezado
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                List<String> cols = parsearLineaCSV(linea);
                if (cols.size() < 7) {
                    continue;
                }
                String tipo = cols.get(0).trim();
                int id = Integer.parseInt(cols.get(1).trim());
                String titulo = cols.get(2);
                String autor = cols.get(3);
                String editorial = cols.get(4);
                int anio = Integer.parseInt(cols.get(5).trim());
                String detalle1 = cols.get(6);
                String detalle2 = cols.size() > 7 ? cols.get(7) : "";

                if ("LIBRO".equalsIgnoreCase(tipo)) {
                    materiales.add(new Libro(id, titulo, autor, editorial, anio, detalle1));
                } else if ("REVISTA".equalsIgnoreCase(tipo)) {
                    int edicion = Integer.parseInt(detalle1.trim());
                    materiales.add(new Revista(id, titulo, autor, editorial, anio, edicion, detalle2));
                }
            }
        }
        return materiales;
    }

    public void guardarEjemplares(List<Material> materiales, String rutaArchivo) throws IOException {
        Path path = Paths.get(rutaArchivo);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            bw.write(ENCABEZADO_EJEMPLARES);
            bw.newLine();
            for (Material m : materiales) {
                for (Ejemplar e : m.getEjemplares()) {
                    bw.write(String.join(",",
                            String.valueOf(m.getIdMaterial()),
                            escaparCSV(e.getCodigoInventario()),
                            escaparCSV(e.getUbicacion()),
                            e.getEstado().name()
                    ));
                    bw.newLine();
                }
            }
        }
    }

    public void cargarEjemplares(List<Material> materiales, String rutaArchivo) throws IOException {
        Path path = Paths.get(rutaArchivo);
        if (!Files.exists(path)) {
            return;
        }

        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String linea = br.readLine(); // Saltar encabezado
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                List<String> cols = parsearLineaCSV(linea);
                if (cols.size() < 4) {
                    continue;
                }
                int idMaterial = Integer.parseInt(cols.get(0).trim());
                String codigo = cols.get(1);
                String ubicacion = cols.get(2);
                EstadoEjemplar estado = EstadoEjemplar.valueOf(cols.get(3).trim());

                for (Material m : materiales) {
                    if (m.getIdMaterial() == idMaterial) {
                        Ejemplar ej = m.agregarEjemplar(codigo, ubicacion);
                        ej.cambiarEstado(estado);
                        break;
                    }
                }
            }
        }
    }

    private String escaparCSV(String valor) {
        if (valor == null) {
            return "";
        }
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }

    private List<String> parsearLineaCSV(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean enComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (enComillas) {
                if (c == '"') {
                    if (i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                        actual.append('"');
                        i++;
                    } else {
                        enComillas = false;
                    }
                } else {
                    actual.append(c);
                }
            } else {
                if (c == '"') {
                    enComillas = true;
                } else if (c == ',') {
                    campos.add(actual.toString());
                    actual.setLength(0);
                } else {
                    actual.append(c);
                }
            }
        }
        campos.add(actual.toString());
        return campos;
    }
}
