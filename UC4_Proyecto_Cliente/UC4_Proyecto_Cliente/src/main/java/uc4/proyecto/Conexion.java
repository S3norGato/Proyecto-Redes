package uc4.proyecto;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

// Clase que da el profesor. Se encarga del socket para que tú
// solo te preocupes por los comandos del protocolo.
public class Conexion {

    private Socket socket;
    private BufferedReader entrada;
    private OutputStream salida;

    // Se conecta al servidor y muestra el saludo que manda al inicio
    public Conexion(String servidor, int puerto) throws Exception {
        socket = new Socket(servidor, puerto);
        entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        salida = socket.getOutputStream();
        System.out.println("S: " + entrada.readLine());
    }

    // Manda un comando y devuelve la respuesta de una línea (+OK o -ERR)
    public String enviar(String comando) throws Exception {
        System.out.println("C: " + comando);
        // Todo comando termina con \r\n, como pide el protocolo
        salida.write((comando + "\r\n").getBytes(StandardCharsets.UTF_8));
        salida.flush();
        String respuesta = entrada.readLine();
        System.out.println("S: " + respuesta);
        return respuesta;
    }

    // Para comandos cuya respuesta trae varias líneas (RETR, LIST).
    // Lee hasta la línea que solo tiene un punto y devuelve todo el texto.
    public String enviarYLeerVarias(String comando) throws Exception {
        String respuesta = enviar(comando);
        if (respuesta.startsWith("-ERR")) {
            return "";
        }
        String texto = "";
        String linea = entrada.readLine();
        while (!linea.equals(".")) {
            System.out.println("   " + linea);
            texto = texto + linea + "\n";
            linea = entrada.readLine();
        }
        return texto;
    }

    // Cierra la conexión
    public void cerrar() throws Exception {
        socket.close();
    }
}
