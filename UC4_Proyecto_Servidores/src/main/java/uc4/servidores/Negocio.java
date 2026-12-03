package uc4.servidores;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONParserConfiguration;

// Los datos del negocio. Se leen de la carpeta "datos" que llena cada equipo:
//   datos/negocio.txt      nombre=... y usuario=...
//   datos/catalogo.json    lista JSON con los elementos del catálogo
//   datos/correos/*.txt    un correo por archivo: De:, Asunto:, línea vacía y el texto
//   datos/archivos/*.txt   los archivos que entrega el servidor FTP
public class Negocio {

    public static String nombre;
    public static String usuario;
    public static final String CONTRASENA = "redes2026";
    public static JSONArray catalogo;
    public static JSONArray pedidos = new JSONArray();
    public static List<String[]> correos = new ArrayList<String[]>();   // de, asunto, texto
    public static File carpetaArchivos;
    public static List<String> nombresArchivos = new ArrayList<String>();

    // Lee la carpeta datos. Si algo está mal, dice qué y en qué archivo, y devuelve false.
    public static boolean cargar() throws Exception {
        File datos = new File("datos");
        if (!datos.isDirectory()) {
            return error("No encuentro la carpeta datos. Debe estar dentro de la carpeta del proyecto UC4_Proyecto_Servidores.");
        }
        return cargarNegocio(new File(datos, "negocio.txt"))
                && cargarCatalogo(new File(datos, "catalogo.json"))
                && cargarCorreos(new File(datos, "correos"))
                && cargarArchivos(new File(datos, "archivos"));
    }

    private static boolean cargarNegocio(File archivo) throws Exception {
        if (!archivo.isFile()) {
            return error("Falta el archivo datos/negocio.txt.");
        }
        List<String> lineas = leerLineas(archivo);
        for (String linea : lineas) {
            linea = linea.trim();
            if (linea.startsWith("nombre=")) {
                nombre = linea.substring(7).trim();
            } else if (linea.startsWith("usuario=")) {
                usuario = linea.substring(8).trim();
            }
        }
        if (nombre == null || nombre.isEmpty()) {
            return error("En datos/negocio.txt falta la linea nombre=... con el nombre del negocio.");
        }
        if (usuario == null || !usuario.matches("[a-z]{3,15}")) {
            return error("En datos/negocio.txt la linea usuario=... debe tener de 3 a 15 letras minusculas, sin espacios, acentos ni numeros.");
        }
        return true;
    }

    private static boolean cargarCatalogo(File archivo) throws Exception {
        if (!archivo.isFile()) {
            return error("Falta el archivo datos/catalogo.json.");
        }
        String texto = Files.readString(archivo.toPath(), StandardCharsets.UTF_8).replace("﻿", "");
        try {
            // Modo estricto: no acepta comas de más, comillas curvas ni comillas simples
            catalogo = new JSONArray(texto, new JSONParserConfiguration().withStrictMode(true));
        } catch (JSONException e) {
            return error("datos/catalogo.json no es una lista JSON valida.\n  Java dice: " + e.getMessage()
                    + "\n  Ve a la linea que dice Java (line) y a la de arriba, y revisa corchetes, llaves, comillas rectas (\")"
                    + "\n  y que no sobre ni falte una coma. Despues del ultimo elemento no va coma.");
        }
        if (catalogo.length() < 5) {
            return error("datos/catalogo.json debe tener al menos 5 elementos y tiene " + catalogo.length() + ".");
        }
        List<Integer> ids = new ArrayList<Integer>();
        for (int i = 0; i < catalogo.length(); i++) {
            int posicion = i + 1;
            if (catalogo.optJSONObject(i) == null) {
                return error("En datos/catalogo.json el elemento " + posicion + " no es un objeto entre llaves { }.");
            }
            JSONObject elemento = catalogo.getJSONObject(i);
            if (!(elemento.opt("id") instanceof Integer)) {
                return error("En datos/catalogo.json el elemento " + posicion + " necesita un \"id\" que sea un numero entero, sin comillas.");
            }
            int id = elemento.getInt("id");
            if (ids.contains(id)) {
                return error("En datos/catalogo.json el id " + id + " esta repetido. Cada elemento lleva un id distinto.");
            }
            ids.add(id);
            if (elemento.length() < 3) {
                return error("En datos/catalogo.json el elemento " + posicion + " necesita el id y al menos otros dos datos.");
            }
        }
        return true;
    }

    private static boolean cargarCorreos(File carpeta) throws Exception {
        File[] lista = archivosTxt(carpeta);
        if (lista == null || lista.length < 3) {
            return error("La carpeta datos/correos debe tener al menos 3 archivos .txt, uno por correo.");
        }
        for (File f : lista) {
            List<String> lineas = leerLineas(f);
            String de = null;
            String asunto = null;
            int i = 0;
            while (i < lineas.size() && !lineas.get(i).trim().isEmpty()) {
                String linea = lineas.get(i).trim();
                if (linea.startsWith("De:")) {
                    de = linea.substring(3).trim();
                } else if (linea.startsWith("Asunto:")) {
                    asunto = linea.substring(7).trim();
                }
                i++;
            }
            String texto = "";
            for (int j = i + 1; j < lineas.size(); j++) {
                texto = texto + lineas.get(j) + "\r\n";
            }
            if (de == null || !de.contains("@")) {
                return error("En datos/correos/" + f.getName() + " falta la linea De: con un correo, por ejemplo De: cliente@correo.mx");
            }
            if (asunto == null || asunto.isEmpty()) {
                return error("En datos/correos/" + f.getName() + " falta la linea Asunto: con el asunto del correo.");
            }
            if (texto.trim().isEmpty()) {
                return error("En datos/correos/" + f.getName() + " falta el texto del correo, despues de una linea vacia.");
            }
            correos.add(new String[] { de, asunto, texto });
        }
        return true;
    }

    private static boolean cargarArchivos(File carpeta) throws Exception {
        File[] lista = archivosTxt(carpeta);
        if (lista == null || lista.length < 2) {
            return error("La carpeta datos/archivos debe tener al menos 2 archivos .txt.");
        }
        for (File f : lista) {
            if (f.getName().contains(" ")) {
                return error("El archivo datos/archivos/" + f.getName() + " tiene espacios en el nombre. Usa guion bajo, por ejemplo lista_precios.txt");
            }
            nombresArchivos.add(f.getName());
        }
        carpetaArchivos = carpeta.getAbsoluteFile();
        return true;
    }

    private static File[] archivosTxt(File carpeta) {
        if (!carpeta.isDirectory()) {
            return null;
        }
        File[] todos = carpeta.listFiles();
        List<File> txt = new ArrayList<File>();
        for (File f : todos) {
            if (f.isFile() && f.getName().endsWith(".txt")) {
                txt.add(f);
            }
        }
        File[] resultado = txt.toArray(new File[0]);
        Arrays.sort(resultado);
        return resultado;
    }

    // Lee las líneas de un archivo de texto y quita la marca que agrega el Bloc de notas al inicio
    private static List<String> leerLineas(File archivo) throws Exception {
        List<String> lineas = Files.readAllLines(archivo.toPath(), StandardCharsets.UTF_8);
        if (!lineas.isEmpty()) {
            lineas.set(0, lineas.get(0).replace("﻿", ""));
        }
        return lineas;
    }

    private static boolean error(String mensaje) {
        System.out.println("ERROR EN LOS DATOS: " + mensaje);
        System.out.println("Corrige el archivo y vuelve a ejecutar ServidoresProyecto.");
        return false;
    }
}
