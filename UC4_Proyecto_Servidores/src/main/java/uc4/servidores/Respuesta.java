package uc4.servidores;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

// Los pasos para responder que escribimos en la sesión 1, guardados en un método
public class Respuesta {

    // Manda la respuesta completa: código, tipo de contenido y cuerpo
    public static void enviar(HttpExchange intercambio, int codigo, String tipo, String texto) throws IOException {
        byte[] cuerpo = texto.getBytes(StandardCharsets.UTF_8);
        intercambio.getResponseHeaders().add("Content-Type", tipo + "; charset=utf-8");
        intercambio.sendResponseHeaders(codigo, cuerpo.length);
        OutputStream salida = intercambio.getResponseBody();
        salida.write(cuerpo);
        salida.close();
    }

    // Lee el cuerpo que mandó el cliente (en un POST) como texto
    public static String leerCuerpo(HttpExchange intercambio) throws IOException {
        return new String(intercambio.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }
}
