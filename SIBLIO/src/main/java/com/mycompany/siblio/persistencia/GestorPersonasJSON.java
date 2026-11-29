package com.mycompany.siblio.persistencia;

import com.mycompany.siblio.modelo.Bibliotecario;
import com.mycompany.siblio.modelo.EstadoPersona;
import com.mycompany.siblio.modelo.Persona;
import com.mycompany.siblio.modelo.Usuario;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Gestiona la lectura y escritura de personas (Usuario y Bibliotecario) en formato JSON.
 */
public class GestorPersonasJSON {

    public void guardarPersonas(List<Persona> personas, String rutaArchivo) throws IOException {
        Path path = Paths.get(rutaArchivo);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < personas.size(); i++) {
            Persona p = personas.get(i);
            sb.append("  {\n");
            if (p instanceof Usuario u) {
                agregarCampoTexto(sb, "rol", "USUARIO", true);
                agregarCampoNumero(sb, "id", u.getId(), true);
                agregarCampoTexto(sb, "nombre", u.getNombre(), true);
                agregarCampoTexto(sb, "documentoIdentidad", u.getDocumentoIdentidad(), true);
                agregarCampoTexto(sb, "correo", u.getCorreo(), true);
                agregarCampoTexto(sb, "telefono", u.getTelefono(), true);
                agregarCampoTexto(sb, "estado", u.getEstado().name(), true);
                agregarCampoTexto(sb, "tipoUsuario", u.getTipoUsuario(), true);
                agregarCampoNumero(sb, "limitePrestamos", u.getLimitePrestamos(), false);
            } else if (p instanceof Bibliotecario b) {
                agregarCampoTexto(sb, "rol", "BIBLIOTECARIO", true);
                agregarCampoNumero(sb, "id", b.getId(), true);
                agregarCampoTexto(sb, "nombre", b.getNombre(), true);
                agregarCampoTexto(sb, "documentoIdentidad", b.getDocumentoIdentidad(), true);
                agregarCampoTexto(sb, "correo", b.getCorreo(), true);
                agregarCampoTexto(sb, "telefono", b.getTelefono(), true);
                agregarCampoTexto(sb, "estado", b.getEstado().name(), true);
                agregarCampoTexto(sb, "codigoEmpleado", b.getCodigoEmpleado(), true);
                agregarCampoTexto(sb, "cargo", b.getCargo(), false);
            }
            sb.append("  }");
            if (i < personas.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("]\n");

        Files.writeString(path, sb.toString(), StandardCharsets.UTF_8);
    }

    public List<Persona> cargarPersonas(String rutaArchivo) throws IOException {
        List<Persona> personas = new ArrayList<>();
        Path path = Paths.get(rutaArchivo);
        if (!Files.exists(path)) {
            return personas;
        }

        String contenido = Files.readString(path, StandardCharsets.UTF_8);
        Matcher matcherObjetos = Pattern.compile("\\{([^}]*)\\}", Pattern.DOTALL).matcher(contenido);

        while (matcherObjetos.find()) {
            String bloque = matcherObjetos.group(1);
            Map<String, String> campos = parsearCamposObjeto(bloque);
            String rol = campos.getOrDefault("rol", "");

            int id = Integer.parseInt(campos.getOrDefault("id", "0"));
            String nombre = campos.getOrDefault("nombre", "");
            String doc = campos.getOrDefault("documentoIdentidad", "");
            String correo = campos.getOrDefault("correo", "");
            String telefono = campos.getOrDefault("telefono", "");
            EstadoPersona estado = EstadoPersona.valueOf(campos.getOrDefault("estado", "ACTIVO"));

            if ("USUARIO".equalsIgnoreCase(rol)) {
                String tipoUsuario = campos.getOrDefault("tipoUsuario", "estudiante");
                int limite = Integer.parseInt(campos.getOrDefault("limitePrestamos", "1"));
                Usuario u = new Usuario(id, nombre, doc, correo, telefono, tipoUsuario, limite);
                u.setEstado(estado);
                personas.add(u);
            } else if ("BIBLIOTECARIO".equalsIgnoreCase(rol)) {
                String codigoEmpleado = campos.getOrDefault("codigoEmpleado", "");
                String cargo = campos.getOrDefault("cargo", "");
                Bibliotecario b = new Bibliotecario(id, nombre, doc, correo, telefono, codigoEmpleado, cargo);
                b.setEstado(estado);
                personas.add(b);
            }
        }
        return personas;
    }

    private void agregarCampoTexto(StringBuilder sb, String clave, String valor, boolean conComa) {
        sb.append("    \"").append(clave).append("\": \"")
          .append(escaparJSON(valor)).append("\"");
        if (conComa) {
            sb.append(",");
        }
        sb.append("\n");
    }

    private void agregarCampoNumero(StringBuilder sb, String clave, int valor, boolean conComa) {
        sb.append("    \"").append(clave).append("\": ").append(valor);
        if (conComa) {
            sb.append(",");
        }
        sb.append("\n");
    }

    private String escaparJSON(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }

    private Map<String, String> parsearCamposObjeto(String bloque) {
        Map<String, String> mapa = new LinkedHashMap<>();
        Pattern p = Pattern.compile("\"([^\"]+)\"\\s*:\\s*(?:\"((?:\\\\.|[^\"\\\\])*)\"|(-?\\d+))");
        Matcher m = p.matcher(bloque);
        while (m.find()) {
            String clave = m.group(1);
            String valorTexto = m.group(2);
            String valorNum = m.group(3);
            if (valorTexto != null) {
                mapa.put(clave, desescaparJSON(valorTexto));
            } else if (valorNum != null) {
                mapa.put(clave, valorNum);
            }
        }
        return mapa;
    }

    private String desescaparJSON(String valor) {
        return valor.replace("\\n", "\n")
                    .replace("\\r", "\r")
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\");
    }
}
